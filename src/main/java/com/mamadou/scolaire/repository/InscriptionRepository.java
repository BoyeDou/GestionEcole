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

    @Modifying
    @Query("delete from Inscription inscription where inscription.eleve.id = :eleveId")
    int deleteByEleveId(@Param("eleveId") Long eleveId);

    @Modifying
    @Query("delete from Inscription inscription where inscription.classe.id = :classeId")
    int deleteByClasseId(@Param("classeId") Long classeId);
}
