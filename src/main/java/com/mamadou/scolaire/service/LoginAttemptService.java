package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion des tentatives de connexion echouees.
 *
 * <p>Apres {@value #MAX_ATTEMPTS} echecs consecutifs, le compte est bloque
 * temporairement pendant {@value #LOCK_DURATION_SECONDS} secondes. Le blocage
 * se leve automatiquement a l'expiration : aucune intervention de
 * l'administrateur n'est necessaire et un utilisateur ne peut donc pas etre
 * bloque durablement par un tiers. Les 3, 2 et 1 dernieres tentatives sont
 * signalees a l'utilisateur.</p>
 */
@Service
public class LoginAttemptService {

    private static final Logger LOG = LoggerFactory.getLogger(LoginAttemptService.class);

    public static final int MAX_ATTEMPTS = 5;

    /** Duree du blocage temporaire : 15 minutes. */
    public static final long LOCK_DURATION_SECONDS = 900;

    /** Ancien nom conserve pour la compatibilite des appels existants. */
    public static final long RETRY_AFTER_SECONDS = LOCK_DURATION_SECONDS;

    private final UserRepository userRepository;
    private final CacheManager cacheManager;

    public LoginAttemptService(UserRepository userRepository, CacheManager cacheManager) {
        this.userRepository = userRepository;
        this.cacheManager = cacheManager;
    }

    /**
     * Enregistre un echec de connexion pour le compte indique.
     * Les comptes administrateur ne sont jamais bloques.
     */
    @Transactional
    public LoginAttemptResult registerFailure(String login) {
        Optional<User> userOptional = findUser(login);
        if (userOptional.isEmpty()) {
            return LoginAttemptResult.untracked();
        }

        User user = userOptional.orElseThrow();
        if (isAdmin(user)) {
            return LoginAttemptResult.untracked();
        }

        Instant now = Instant.now();

        // Blocage encore actif : on refuse sans incrementer le compteur.
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            long remaining = secondsUntil(user.getLockedUntil(), now);
            return LoginAttemptResult.locked(remaining);
        }

        // Blocage expire : on repart d'un compteur vierge.
        if (user.getLockedUntil() != null) {
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
        }

        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= MAX_ATTEMPTS) {
            user.setLockedUntil(now.plusSeconds(LOCK_DURATION_SECONDS));
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
            clearUserCaches(user);
            LOG.warn("Compte {} bloque temporairement apres {} tentatives de connexion echouees", user.getLogin(), attempts);
            return LoginAttemptResult.locked(LOCK_DURATION_SECONDS);
        }

        userRepository.save(user);
        clearUserCaches(user);

        int remaining = Math.max(0, MAX_ATTEMPTS - attempts);
        LOG.debug("Echec de connexion pour {} : {} tentative(s) restante(s)", user.getLogin(), remaining);
        return new LoginAttemptResult(true, false, remaining, 0);
    }

    /**
     * Indique le nombre de secondes restantes si le compte est actuellement bloque.
     * Un blocage expire est ignore (le prochain echec reinitialisera le compteur).
     */
    @Transactional(readOnly = true)
    public Optional<Long> lockRemainingSeconds(String login) {
        return findUser(login)
            .filter(user -> !isAdmin(user))
            .filter(user -> user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now()))
            .map(user -> secondsUntil(user.getLockedUntil(), Instant.now()));
    }

    /**
     * Leve immediatement un blocage temporaire (utilise par l'administration).
     */
    @Transactional
    public void unlock(String login) {
        findUser(login).ifPresent(user -> {
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
            clearUserCaches(user);
        });
    }

    /**
     * Remet le compteur a zero apres une connexion reussie.
     */
    @Transactional
    public void resetAttempts(String login) {
        findUser(login)
            .filter(user -> user.getFailedLoginAttempts() != 0 || user.getLockedUntil() != null)
            .ifPresent(user -> {
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(null);
                userRepository.save(user);
                clearUserCaches(user);
            });
    }

    private long secondsUntil(Instant deadline, Instant now) {
        long seconds = deadline.getEpochSecond() - now.getEpochSecond();
        return Math.max(1, seconds);
    }

    private Optional<User> findUser(String login) {
        if (login == null || login.isBlank()) {
            return Optional.empty();
        }
        String normalized = login.trim().toLowerCase(Locale.ENGLISH);
        Optional<User> user = userRepository.findOneWithAuthoritiesByLogin(normalized);
        if (user.isEmpty()) {
            user = userRepository.findOneWithAuthoritiesByEmailIgnoreCase(normalized);
        }
        return user;
    }

    private boolean isAdmin(User user) {
        return user
            .getAuthorities()
            .stream()
            .anyMatch(authority -> AuthoritiesConstants.ADMIN.equals(authority.getName()));
    }

    private void clearUserCaches(User user) {
        var loginCache = cacheManager.getCache(UserRepository.USERS_BY_LOGIN_CACHE);
        if (loginCache != null) {
            loginCache.evictIfPresent(user.getLogin());
        }
        if (user.getEmail() != null) {
            var emailCache = cacheManager.getCache(UserRepository.USERS_BY_EMAIL_CACHE);
            if (emailCache != null) {
                emailCache.evictIfPresent(user.getEmail());
            }
        }
    }

    public record LoginAttemptResult(boolean tracked, boolean locked, Integer remainingAttempts, long retryAfterSeconds) {
        public static LoginAttemptResult untracked() {
            return new LoginAttemptResult(false, false, null, 0);
        }

        public static LoginAttemptResult locked(long retryAfterSeconds) {
            return new LoginAttemptResult(true, true, 0, retryAfterSeconds);
        }
    }
}
