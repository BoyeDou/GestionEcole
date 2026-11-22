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

    List<EmploiDuTemps> findByMatiereId(Long matiereId);

    List<EmploiDuTemps> findByJour(String jour);
}
