package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Absence;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    @Query("select absence from Absence absence")
    Page<Absence> findAllPaged(Pageable pageable);

    @EntityGraph(attributePaths = { "eleve" })
    @Query("select absence from Absence absence where absence.id = :id")
    Optional<Absence> findOneWithEagerRelationships(@Param("id") Long id);

    @EntityGraph(attributePaths = { "eleve" })
    List<Absence> findByEleveIdInOrderByDateabsenceDesc(Collection<Long> eleveIds);

    long countByDateabsenceBetween(LocalDate debut, LocalDate fin);

    @Query(
        "select classe.id, classe.nomclasse, count(absence) from Absence absence join absence.eleve eleve join eleve.inscriptions inscription join inscription.classe classe where inscription.archive = false group by classe.id, classe.nomclasse order by classe.nomclasse"
    )
    List<Object[]> countAbsencesParClasse();
}
