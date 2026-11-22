package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Enseignant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Enseignant entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    Optional<Enseignant> findFirstByUserLogin(String userLogin);

    long countByArchiveFalse();

    @Query(
        "select enseignant from Enseignant enseignant where enseignant.archive = false and (lower(enseignant.nom) like lower(concat('%', :q, '%')) or lower(enseignant.prenom) like lower(concat('%', :q, '%')) or lower(enseignant.matricule) like lower(concat('%', :q, '%')))"
    )
    List<Enseignant> search(@Param("q") String q, Pageable pageable);
}
