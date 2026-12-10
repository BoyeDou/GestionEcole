package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Etablissement;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository des etablissements.
 */
@Repository
public interface EtablissementRepository extends JpaRepository<Etablissement, Long> {
    Optional<Etablissement> findByCodeIgnoreCase(String code);

    List<Etablissement> findByActifTrueOrderByNomAsc();

    List<Etablissement> findAllByOrderByNomAsc();
}
