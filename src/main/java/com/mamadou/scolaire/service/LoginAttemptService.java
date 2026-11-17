package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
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
 * <p>Apres 5 echecs consecutifs, le compte est desactive. Seul un administrateur
 * peut le reactiver. Les 3, 2 et 1 dernieres tentatives sont signalees a l'utilisateur.</p>
 */
@Service
public class LoginAttemptService {

    private static final Logger LOG = LoggerFactory.getLogger(LoginAttemptService.class);

    public static final int MAX_ATTEMPTS = 5;
    public static final long RETRY_AFTER_SECONDS = 600;

    private final UserRepository userRepository;
    private final CacheManager cacheManager;

    public LoginAttemptService(UserRepository userRepository, CacheManager cacheManager) {
        this.userRepository = userRepository;
        this.cacheManager = cacheManager;
    }

    /**
     * Enregistre un echec de connexion pour le compte indique.
     * Les comptes administrateur ne sont jamais desactives.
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
        if (!user.isActivated()) {
            return new LoginAttemptResult(true, true, 0, RETRY_AFTER_SECONDS);
        }

        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        boolean deactivated = attempts >= MAX_ATTEMPTS;
        if (deactivated) {
            user.setActivated(false);
            LOG.warn("Compte {} desactive apres {} tentatives de connexion echouees", user.getLogin(), attempts);
        }

        userRepository.save(user);
        clearUserCaches(user);

        if (deactivated) {
            return new LoginAttemptResult(true, true, 0, RETRY_AFTER_SECONDS);
        }

        int remaining = Math.max(0, MAX_ATTEMPTS - attempts);
        LOG.debug("Echec de connexion pour {} : {} tentative(s) restante(s)", user.getLogin(), remaining);
        return new LoginAttemptResult(true, false, remaining, 0);
    }

    /**
     * Remet le compteur a zero apres une connexion reussie.
     */
    @Transactional
    public void resetAttempts(String login) {
        findUser(login)
            .filter(user -> user.getFailedLoginAttempts() != 0)
            .ifPresent(user -> {
                user.setFailedLoginAttempts(0);
                userRepository.save(user);
                clearUserCaches(user);
            });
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

    public record LoginAttemptResult(boolean tracked, boolean deactivated, Integer remainingAttempts, long retryAfterSeconds) {
        public static LoginAttemptResult untracked() {
            return new LoginAttemptResult(false, false, null, 0);
        }
    }
}
