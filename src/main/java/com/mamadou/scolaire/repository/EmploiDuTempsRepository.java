package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.EmploiDuTemps;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the EmploiDuTemps entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EmploiDuTempsRepository extends JpaRepository<EmploiDuTemps, Long> {
    List<EmploiDuTemps> findAllByOrderByJourAscHeureDebutAsc();

    List<EmploiDuTemps> findByClasseIdInOrderByJourAscHeureDebutAsc(Collection<Long> classeIds);

    List<EmploiDuTemps> findByEnseignantIdOrderByJourAscHeureDebutAsc(Long enseignantId);

    @Modifying
    @Query("delete from EmploiDuTemps emploi where emploi.matiere.id = :matiereId")
    int deleteByMatiereId(@Param("matiereId") Long matiereId);

    @Modifying
    @Query("delete from EmploiDuTemps emploi where emploi.classe.id = :classeId")
    int deleteByClasseId(@Param("classeId") Long classeId);
}
