package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Absence;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Absence entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {
    @EntityGraph(attributePaths = { "eleve" })
    @Query("select absence from Absence absence")
    List<Absence> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "eleve" })
    @Query("select absence from Absence absence where absence.id = :id")
    Optional<Absence> findOneWithEagerRelationships(@Param("id") Long id);

    @EntityGraph(attributePaths = { "eleve" })
    List<Absence> findByEleveIdInOrderByDateabsenceDesc(Collection<Long> eleveIds);

    @Modifying
    @Query("delete from Absence absence where absence.eleve.id = :eleveId")
    int deleteByEleveId(@Param("eleveId") Long eleveId);
}
