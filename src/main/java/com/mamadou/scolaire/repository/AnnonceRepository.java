package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Annonce;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Annonce entity.
 */
@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {
    @Query(
        "select distinct annonce from Annonce annonce where annonce.archive = false and (annonce.dateExpiration is null or annonce.dateExpiration > :maintenant) order by annonce.epinglee desc, annonce.dateCreation desc"
    )
    List<Annonce> findActives(@Param("maintenant") Instant maintenant);

    List<Annonce> findAllByOrderByEpingleeDescDateCreationDesc();
}
