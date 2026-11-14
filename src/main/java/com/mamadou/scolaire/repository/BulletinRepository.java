package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Bulletin;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Bulletin entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BulletinRepository extends JpaRepository<Bulletin, Long> {
    @EntityGraph(attributePaths = { "eleve" })
    @Query("select bulletin from Bulletin bulletin")
    List<Bulletin> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "eleve" })
    @Query("select bulletin from Bulletin bulletin where bulletin.id = :id")
    Optional<Bulletin> findOneWithEagerRelationships(@Param("id") Long id);

    Optional<Bulletin> findFirstByEleveIdAndSemestreOrderByIdAsc(Long eleveId, Integer semestre);

    @Modifying
    @Query("delete from Bulletin bulletin where bulletin.eleve.id = :eleveId")
    int deleteByEleveId(@Param("eleveId") Long eleveId);
}
