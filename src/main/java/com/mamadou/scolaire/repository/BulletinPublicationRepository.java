package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.BulletinPublication;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the BulletinPublication entity.
 */
@Repository
public interface BulletinPublicationRepository extends JpaRepository<BulletinPublication, Long> {
    Optional<BulletinPublication> findBySemestre(Integer semestre);

    List<BulletinPublication> findAllByOrderBySemestreAsc();
}
