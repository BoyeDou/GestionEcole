package com.mamadou.scolaire.service;

import com.mamadou.scolaire.config.Constants;
import com.mamadou.scolaire.domain.Authority;
import com.mamadou.scolaire.domain.PasswordHistory;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.AuthorityRepository;
import com.mamadou.scolaire.repository.PasswordHistoryRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.security.TenantContext;
import com.mamadou.scolaire.service.dto.AdminUserDTO;
import com.mamadou.scolaire.service.dto.UserDTO;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.security.RandomUtil;

/**
 * Service class for managing users.
 */
@Service
@Transactional
public class UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    public static final String DEFAULT_ACCOUNT_PASSWORD = "Passer123";

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthorityRepository authorityRepository;

    private final CacheManager cacheManager;

    private final PasswordPolicyService passwordPolicyService;

    private final PasswordHistoryRepository passwordHistoryRepository;

    public UserService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthorityRepository authorityRepository,
        CacheManager cacheManager,
        PasswordPolicyService passwordPolicyService,
        PasswordHistoryRepository passwordHistoryRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authorityRepository = authorityRepository;
        this.cacheManager = cacheManager;
        this.passwordPolicyService = passwordPolicyService;
        this.passwordHistoryRepository = passwordHistoryRepository;
    }

    public Optional<User> activateRegistration(String key) {
        LOG.debug("Activating user for activation key {}", key);
        return userRepository.findOneByActivationKeySansTenant(key).map(user ->
            avecEtablissementDe(user, () -> {
                // activate given user for the registration key.
                user.setActivated(true);
                user.setFailedLoginAttempts(0);
                user.setActivationKey(null);
                this.clearUserCaches(user);
                LOG.debug("Activated user: {}", user);
                return user;
            })
        );
    }

    public Optional<User> completePasswordReset(String newPassword, String key) {
        LOG.debug("Reset user password for reset key {}", key);
        return userRepository
            .findOneByResetKeySansTenant(key)
            .filter(user -> user.getResetDate() != null && user.getResetDate().isAfter(Instant.now().minus(1, ChronoUnit.DAYS)))
            .map(user ->
                avecEtablissementDe(user, () -> {
                    passwordPolicyService.validate(newPassword, user);
                    verifierHistorique(user, newPassword);
                    String encryptedPassword = passwordEncoder.encode(newPassword);
                    user.setPassword(encryptedPassword);
                    user.setFailedLoginAttempts(0);
                    user.setLockedUntil(null);
                    user.setMustChangePassword(false);
                    user.setResetKey(null);
                    user.setResetDate(null);
                    enregistrerHistorique(user, encryptedPassword);
                    this.clearUserCaches(user);
                    return user;
                })
            );
    }

    public Optional<User> requestPasswordReset(String mail) {
        return requestPasswordReset(mail, null);
    }

    /**
     * Prepare la reinitialisation du mot de passe.
     *
     * <p>Sans code d'etablissement, le compte est recherche toutes ecoles
     * confondues (compatibilite). Avec un code, la recherche est limitee a
     * l'ecole demandee, ce qui leve l'ambiguite des e-mails identiques.</p>
     */
    public Optional<User> requestPasswordReset(String mail, Long etablissementId) {
        // Le tenant doit etre positionne avant l'ouverture de la transaction
        // (le controleur s'en charge) : le filtre Hibernate le lit a la creation
        // de la session, pas apres.
        Optional<User> compte = etablissementId == null ? trouverCompteSansTenant(mail) : findUserForPasswordReset(mail);
        return compte.filter(User::isActivated).map(user ->
            avecEtablissementDe(user, () -> {
                user.setResetKey(RandomUtil.generateResetKey());
                user.setResetDate(Instant.now());
                this.clearUserCaches(user);
                return user;
            })
        );
    }

    /**
     * Recherche un compte sans filtre d'etablissement : les liens publics
     * (activation, reinitialisation) ne portent pas de tenant.
     */
    private Optional<User> trouverCompteSansTenant(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String value = identifier.trim();
        return premier(userRepository.findAllByRecoveryEmailSansTenant(value))
            .or(() -> premier(userRepository.findAllByEmailSansTenant(value)))
            .or(() -> premier(userRepository.findAllByLoginSansTenant(value)));
    }

    private Optional<User> premier(List<User> comptes) {
        return comptes.stream().findFirst();
    }

    /**
     * Execute une action avec l'etablissement du compte, puis restaure le
     * contexte precedent. Indispensable pour les flux publics sans JWT.
     */
    private <T> T avecEtablissement(Long etablissementId, Supplier<T> action) {
        Optional<Long> precedent = TenantContext.get();
        TenantContext.set(etablissementId);
        try {
            return action.get();
        } finally {
            precedent.ifPresentOrElse(TenantContext::set, TenantContext::clear);
        }
    }

    private <T> T avecEtablissementDe(User user, Supplier<T> action) {
        return avecEtablissement(user.getEtablissementId(), action);
    }

    /**
     * Retrouve le compte a reinitialiser a partir de son adresse de recuperation,
     * puis de son e-mail de compte et enfin de son login.
     */
    private Optional<User> findUserForPasswordReset(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String value = identifier.trim();
        Optional<User> byRecoveryEmail = userRepository.findFirstByRecoveryEmailIgnoreCase(value);
        if (byRecoveryEmail.isPresent()) {
            return byRecoveryEmail;
        }
        Optional<User> byEmail = userRepository.findOneByEmailIgnoreCase(value);
        if (byEmail.isPresent()) {
            return byEmail;
        }
        return userRepository.findOneByLogin(value.toLowerCase(Locale.ROOT));
    }

    public User registerUser(AdminUserDTO userDTO, String password) {
        userRepository.findOneByLogin(userDTO.getLogin().toLowerCase()).ifPresent(existingUser -> {
            boolean removed = removeNonActivatedUser(existingUser);
            if (!removed) {
                throw new UsernameAlreadyUsedException();
            }
        });
        userRepository.findOneByEmailIgnoreCase(userDTO.getEmail()).ifPresent(existingUser -> {
            boolean removed = removeNonActivatedUser(existingUser);
            if (!removed) {
                throw new EmailAlreadyUsedException();
            }
        });
        User newUser = new User();
        String encryptedPassword = passwordEncoder.encode(password);
        newUser.setLogin(userDTO.getLogin().toLowerCase());
        // new user gets initially a generated password
        newUser.setPassword(encryptedPassword);
        newUser.setFirstName(userDTO.getFirstName());
        newUser.setLastName(userDTO.getLastName());
        if (userDTO.getEmail() != null) {
            newUser.setEmail(userDTO.getEmail().toLowerCase());
        }
        newUser.setImageUrl(userDTO.getImageUrl());
        newUser.setLangKey(userDTO.getLangKey());
        // new user is not active
        newUser.setActivated(false);
        // new user gets registration key
        newUser.setActivationKey(RandomUtil.generateActivationKey());
        Set<Authority> authorities = new HashSet<>();
        authorityRepository.findById(AuthoritiesConstants.USER).ifPresent(authorities::add);
        newUser.setAuthorities(authorities);
        passwordPolicyService.validate(password, newUser);
        userRepository.save(newUser);
        enregistrerHistorique(newUser, encryptedPassword);
        this.clearUserCaches(newUser);
        LOG.debug("Created Information for User: {}", newUser);
        return newUser;
    }

    private boolean removeNonActivatedUser(User existingUser) {
        if (existingUser.isActivated()) {
            return false;
        }
        userRepository.delete(existingUser);
        userRepository.flush();
        this.clearUserCaches(existingUser);
        return true;
    }

    public User createUser(AdminUserDTO userDTO) {
        User user = new User();
        user.setLogin(userDTO.getLogin().toLowerCase());
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail().toLowerCase());
        }
        user.setImageUrl(userDTO.getImageUrl());
        if (userDTO.getLangKey() == null) {
            user.setLangKey(Constants.DEFAULT_LANGUAGE); // default language
        } else {
            user.setLangKey(userDTO.getLangKey());
        }
        // Comptes crees par l'administrateur ou la direction : le login est le matricule
        // et le mot de passe par defaut est Passer123. Le changement de ce mot de passe
        // est rendu obligatoire a la premiere connexion.
        String encryptedPassword = passwordEncoder.encode(DEFAULT_ACCOUNT_PASSWORD);
        user.setPassword(encryptedPassword);
        user.setActivated(true);
        user.setMustChangePassword(true);
        if (userDTO.getAuthorities() != null) {
            Set<Authority> authorities = userDTO
                .getAuthorities()
                .stream()
                .map(authorityRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
            user.setAuthorities(authorities);
        }
        userRepository.save(user);
        enregistrerHistorique(user, user.getPassword());
        this.clearUserCaches(user);
        LOG.debug("Created Information for User: {}", user);
        return user;
    }

    /**
     * Creates an activated account for a newly added student or teacher.
     * If an account already exists with the given login, it is returned unchanged.
     *
     * @param login     login of the account (usually the matricule).
     * @param password  clear text password to encode for the new account.
     * @param firstName first name of the user.
     * @param lastName  last name of the user.
     * @param email     email of the user.
     * @param authority authority to grant to the new account.
     * @return the existing or newly created user.
     */
    public User createAccount(String login, String password, String firstName, String lastName, String email, String authority) {
        String normalisedLogin = login.toLowerCase(Locale.ROOT);
        return userRepository.findOneByLogin(normalisedLogin).orElseGet(() -> {
            User user = new User();
            user.setLogin(normalisedLogin);
            user.setPassword(passwordEncoder.encode(password));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            if (email != null) {
                user.setEmail(email.toLowerCase(Locale.ROOT));
            }
            user.setLangKey(Constants.DEFAULT_LANGUAGE);
            user.setActivated(true);
            user.setMustChangePassword(true);
            Set<Authority> authorities = new HashSet<>();
            authorityRepository
                .findById(authority)
                .ifPresentOrElse(authorities::add, () ->
                    LOG.warn("Authority {} not found, account {} created without role", authority, normalisedLogin)
                );
            user.setAuthorities(authorities);
            userRepository.save(user);
            enregistrerHistorique(user, user.getPassword());
            this.clearUserCaches(user);
            LOG.debug("Created account for {} with authority {}", normalisedLogin, authority);
            return user;
        });
    }

    /**
     * Renames the login of an existing account (used when a parent changes phone number).
     *
     * @param currentLogin current login of the account.
     * @param newLogin     new login, usually the new phone number.
     * @param firstName    updated first name.
     * @param lastName     updated last name.
     * @return the updated user when found.
     */
    public Optional<User> renameAccount(String currentLogin, String newLogin, String firstName, String lastName) {
        String normalisedCurrent = currentLogin.toLowerCase(Locale.ROOT);
        String normalisedNew = newLogin.toLowerCase(Locale.ROOT);
        return userRepository.findOneByLogin(normalisedCurrent).map(user -> {
            this.clearUserCaches(user);
            user.setLogin(normalisedNew);
            user.setEmail(normalisedNew + "@douschool.local");
            user.setFirstName(firstName);
            user.setLastName(lastName);
            this.clearUserCaches(user);
            LOG.debug("Renamed account {} to {}", normalisedCurrent, normalisedNew);
            return user;
        });
    }

    /**
     * Update all information for a specific user, and return the modified user.
     *
     * @param userDTO user to update.
     * @return updated user.
     */
    public Optional<AdminUserDTO> updateUser(AdminUserDTO userDTO) {
        return Optional.of(userRepository.findById(userDTO.getId()))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(user -> {
                this.clearUserCaches(user);
                user.setLogin(userDTO.getLogin().toLowerCase());
                user.setFirstName(userDTO.getFirstName());
                user.setLastName(userDTO.getLastName());
                if (userDTO.getEmail() != null) {
                    user.setEmail(userDTO.getEmail().toLowerCase());
                }
                user.setImageUrl(userDTO.getImageUrl());
                user.setActivated(userDTO.isActivated());
                if (userDTO.isActivated()) {
                    // La reactivation par l'administrateur leve le blocage temporaire
                    // et remet le compteur d'echecs a zero.
                    user.setFailedLoginAttempts(0);
                    user.setLockedUntil(null);
                }
                user.setLangKey(userDTO.getLangKey());
                Set<Authority> managedAuthorities = user.getAuthorities();
                managedAuthorities.clear();
                userDTO
                    .getAuthorities()
                    .stream()
                    .map(authorityRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .forEach(managedAuthorities::add);
                userRepository.save(user);
                this.clearUserCaches(user);
                LOG.debug("Changed Information for User: {}", user);
                return user;
            })
            .map(AdminUserDTO::new);
    }

    public void deleteUser(String login) {
        userRepository.findOneByLogin(login).ifPresent(user -> {
            userRepository.delete(user);
            this.clearUserCaches(user);
            LOG.debug("Deleted User: {}", user);
        });
    }

    /**
     * Desactive le compte de connexion sans le supprimer (archivage d'un eleve).
     */
    @Transactional
    public void deactivateAccount(String login) {
        userRepository.findOneByLogin(login).ifPresent(user -> {
            user.setActivated(false);
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
            this.clearUserCaches(user);
            LOG.debug("Deactivated account: {}", login);
        });
    }

    /**
     * Reactive le compte de connexion (restauration d'un eleve archive).
     */
    @Transactional
    public void reactivateAccount(String login) {
        userRepository.findOneByLogin(login).ifPresent(user -> {
            user.setActivated(true);
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
            this.clearUserCaches(user);
            LOG.debug("Reactivated account: {}", login);
        });
    }

    /**
     * Update basic information (first name, last name, email, language) for the current user.
     *
     * @param firstName first name of user.
     * @param lastName  last name of user.
     * @param email     email id of user.
     * @param langKey   language key.
     * @param imageUrl  image URL of user.
     */
    public void updateUser(String firstName, String lastName, String email, String langKey, String imageUrl) {
        SecurityUtils.getCurrentUserLogin()
            .flatMap(userRepository::findOneByLogin)
            .ifPresent(user -> {
                user.setFirstName(firstName);
                user.setLastName(lastName);
                if (email != null) {
                    user.setEmail(email.toLowerCase());
                }
                user.setLangKey(langKey);
                user.setImageUrl(imageUrl);
                userRepository.save(user);
                this.clearUserCaches(user);
                LOG.debug("Changed Information for User: {}", user);
            });
    }

    @Transactional
    public void changePassword(String currentClearTextPassword, String newPassword, String recoveryEmail) {
        SecurityUtils.getCurrentUserLogin()
            .flatMap(userRepository::findOneByLogin)
            .ifPresent(user -> {
                String currentEncryptedPassword = user.getPassword();
                if (!passwordEncoder.matches(currentClearTextPassword, currentEncryptedPassword)) {
                    throw new InvalidPasswordException();
                }
                passwordPolicyService.validate(newPassword, user);
                verifierHistorique(user, newPassword);
                String encryptedPassword = passwordEncoder.encode(newPassword);
                user.setPassword(encryptedPassword);
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(null);
                user.setMustChangePassword(false);
                if (recoveryEmail != null && !recoveryEmail.isBlank()) {
                    user.setRecoveryEmail(recoveryEmail.trim().toLowerCase(Locale.ROOT));
                }
                enregistrerHistorique(user, encryptedPassword);
                this.clearUserCaches(user);
                LOG.debug("Changed password for User: {}", user);
            });
    }

    @Transactional(readOnly = true)
    public Page<AdminUserDTO> getAllManagedUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(AdminUserDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<UserDTO> getAllPublicUsers(Pageable pageable) {
        return userRepository.findAllByIdNotNullAndActivatedIsTrue(pageable).map(UserDTO::new);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserWithAuthoritiesByLogin(String login) {
        return userRepository.findOneWithAuthoritiesByLogin(login);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserWithAuthorities() {
        return SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneWithAuthoritiesByLogin);
    }

    /**
     * Not activated users should be automatically deleted after 3 days.
     * <p>
     * This is scheduled to get fired every day, at 01:00 (am).
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void removeNotActivatedUsers() {
        userRepository
            .findAllByActivatedIsFalseAndActivationKeyIsNotNullAndCreatedDateBefore(Instant.now().minus(3, ChronoUnit.DAYS))
            .forEach(user -> {
                LOG.debug("Deleting not activated user {}", user.getLogin());
                userRepository.delete(user);
                this.clearUserCaches(user);
            });
    }

    /**
     * Gets a list of all the authorities.
     * @return a list of all the authorities.
     */
    @Transactional(readOnly = true)
    public List<String> getAuthorities() {
        return authorityRepository.findAll().stream().map(Authority::getName).toList();
    }

    private void verifierHistorique(User user, String newPassword) {
        if (user.getId() == null) {
            return;
        }
        boolean dejaUtilise = passwordHistoryRepository
            .findTop3ByUserIdOrderByCreatedDateDesc(user.getId())
            .stream()
            .anyMatch(history -> passwordEncoder.matches(newPassword, history.getPasswordHash()));
        if (dejaUtilise) {
            throw new PasswordAlreadyUsedException();
        }
    }

    private void enregistrerHistorique(User user, String passwordHash) {
        if (user.getId() == null || passwordHash == null) {
            return;
        }
        PasswordHistory history = new PasswordHistory();
        history.setUserId(user.getId());
        history.setPasswordHash(passwordHash);
        history.setCreatedDate(Instant.now());
        passwordHistoryRepository.save(history);
    }

    private void clearUserCaches(User user) {
        Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_LOGIN_CACHE)).evictIfPresent(user.getLogin());
        if (user.getEmail() != null) {
            Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_EMAIL_CACHE)).evictIfPresent(user.getEmail());
        }
    }
}
