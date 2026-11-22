package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Enseignant;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Enseignant entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    Optional<Enseignant> findFirstByUserLogin(String userLogin);

    long countByArchiveFalse();
}
