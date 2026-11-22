package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Eleve;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Eleve entity.
 */
@SuppressWarnings("unused")
@Repository
public interface EleveRepository extends JpaRepository<Eleve, Long> {
    Optional<Eleve> findFirstByUserLogin(String userLogin);

    Optional<Eleve> findFirstByMatriculeIgnoreCase(String matricule);

    List<Eleve> findByParentLogin(String parentLogin);

    List<Eleve> findByParentTelephone(String telephone);

    List<Eleve> findByParentId(Long parentId);

    Page<Eleve> findByArchiveFalse(Pageable pageable);

    @Query(
        "select eleve from Eleve eleve where eleve.id in (select inscription.eleve.id from Inscription inscription where inscription.classe.id = :classeId and inscription.archive = false) and (:inclureArchives = true or eleve.archive = false)"
    )
    Page<Eleve> findByClasseId(@Param("classeId") Long classeId, @Param("inclureArchives") boolean inclureArchives, Pageable pageable);

    long countByArchiveFalse();

    @Query(
        "select eleve from Eleve eleve where eleve.archive = false and (lower(eleve.nom) like lower(concat('%', :q, '%')) or lower(eleve.prenom) like lower(concat('%', :q, '%')) or lower(eleve.matricule) like lower(concat('%', :q, '%')))"
    )
    List<Eleve> search(@Param("q") String q, Pageable pageable);
}
