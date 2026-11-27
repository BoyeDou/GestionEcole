package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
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
    Optional<User> findOneByEmailIgnoreCase(String email);
    Optional<User> findFirstByRecoveryEmailIgnoreCase(String recoveryEmail);
    Optional<User> findOneByLogin(String login);

    /** Indique si le compte possede le role donne, sans charger la collection d'autorites. */
    boolean existsByIdAndAuthorities_Name(Long id, String name);

    /** Indique si le compte possede le role donne, sans charger la collection d'autorites. */
    boolean existsByLoginAndAuthorities_Name(String login, String name);

    @EntityGraph(attributePaths = "authorities")
    @Cacheable(cacheNames = USERS_BY_LOGIN_CACHE, unless = "#result == null")
    Optional<User> findOneWithAuthoritiesByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    @Cacheable(cacheNames = USERS_BY_EMAIL_CACHE, unless = "#result == null")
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
