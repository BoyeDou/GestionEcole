package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link User} entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    String USERS_BY_LOGIN_CACHE = "usersByLogin";

    String USERS_BY_EMAIL_CACHE = "usersByEmail";
    Optional<User> findOneByActivationKey(String activationKey);
    List<User> findAllByActivatedIsFalseAndActivationKeyIsNotNullAndCreatedDateBefore(Instant dateTime);
    Optional<User> findOneByResetKey(String resetKey);

    /**
     * Recherche une cle d'activation sans filtre d'etablissement.
     * Le lien d'activation est public et la cle est globalement unique ; le
     * tenant est ensuite positionne sur celui du compte trouve.
     */
    @Query(value = "select * from jhi_user where activation_key = :key", nativeQuery = true)
    Optional<User> findOneByActivationKeySansTenant(@Param("key") String key);

    /** Recherche une cle de reinitialisation sans filtre d'etablissement. */
    @Query(value = "select * from jhi_user where reset_key = :key", nativeQuery = true)
    Optional<User> findOneByResetKeySansTenant(@Param("key") String key);

    /** Recherche un compte par e-mail toutes ecoles confondues. */
    @Query(value = "select * from jhi_user where lower(email) = lower(:email) order by id", nativeQuery = true)
    List<User> findAllByEmailSansTenant(@Param("email") String email);

    /** Recherche un compte par e-mail de recuperation toutes ecoles confondues. */
    @Query(value = "select * from jhi_user where lower(recovery_email) = lower(:email) order by id", nativeQuery = true)
    List<User> findAllByRecoveryEmailSansTenant(@Param("email") String email);

    /** Recherche un compte par login toutes ecoles confondues. */
    @Query(value = "select * from jhi_user where lower(login) = lower(:login) order by id", nativeQuery = true)
    List<User> findAllByLoginSansTenant(@Param("login") String login);

    Optional<User> findOneByEmailIgnoreCase(String email);
    Optional<User> findFirstByRecoveryEmailIgnoreCase(String recoveryEmail);
    Optional<User> findOneByLogin(String login);

    /** Indique si le compte possede le role donne, sans charger la collection d'autorites. */
    boolean existsByIdAndAuthorities_Name(Long id, String name);

    /** Indique si le compte possede le role donne, sans charger la collection d'autorites. */
    boolean existsByLoginAndAuthorities_Name(String login, String name);

    @EntityGraph(attributePaths = "authorities")
    Optional<User> findOneWithAuthoritiesByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    Optional<User> findOneWithAuthoritiesByEmailIgnoreCase(String email);

    Page<User> findAllByIdNotNullAndActivatedIsTrue(Pageable pageable);

    /**
     * Recherche les destinataires actifs par nom ou identifiant, cote base.
     */
    @Query(
        "select user from User user where user.activated = true and user.login <> :login and (" +
            ":q = '' or lower(user.login) like lower(concat('%', :q, '%')) or " +
            "lower(coalesce(user.firstName, '')) like lower(concat('%', :q, '%')) or " +
            "lower(coalesce(user.lastName, '')) like lower(concat('%', :q, '%')) or " +
            "lower(concat(coalesce(user.firstName, ''), ' ', coalesce(user.lastName, ''))) like lower(concat('%', :q, '%'))) " +
            "order by user.lastName asc, user.firstName asc, user.login asc"
    )
    List<User> searchRecipients(@Param("login") String login, @Param("q") String q, Pageable pageable);
}
