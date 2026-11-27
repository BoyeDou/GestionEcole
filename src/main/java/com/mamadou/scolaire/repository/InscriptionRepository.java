package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Inscription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Inscription entity.
 */
@SuppressWarnings("unused")
@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    @EntityGraph(attributePaths = { "classe", "eleve" })
    @Query("select inscription from Inscription inscription")
    List<Inscription> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "classe", "eleve" })
    @Query("select inscription from Inscription inscription where inscription.id = :id")
    Optional<Inscription> findOneWithEagerRelationships(@Param("id") Long id);

    List<Inscription> findByClasseId(Long classeId);

    long countByClasseIdAndArchiveFalse(Long classeId);

    @Query(
        "select inscription.classe.id from Inscription inscription where inscription.archive = false and inscription.eleve.userLogin = :login and inscription.id = (select max(autre.id) from Inscription autre where autre.eleve = inscription.eleve and autre.archive = false)"
    )
    List<Long> findCurrentClasseIdsByEleveLogin(@Param("login") String login);

    @Query(
        "select inscription.classe.id from Inscription inscription where inscription.archive = false and inscription.eleve.parentLogin = :login and inscription.id = (select max(autre.id) from Inscription autre where autre.eleve = inscription.eleve and autre.archive = false)"
    )
    List<Long> findCurrentClasseIdsByParentLogin(@Param("login") String login);
}
