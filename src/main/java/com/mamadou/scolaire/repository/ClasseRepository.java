package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Classe;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Classe entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ClasseRepository extends JpaRepository<Classe, Long> {
    @EntityGraph(attributePaths = { "matieres", "matieres.matiere", "matieres.enseignant", "inscriptions", "inscriptions.eleve" })
    @Query("select distinct classe from Classe classe")
    List<Classe> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "matieres", "matieres.matiere", "matieres.enseignant", "inscriptions", "inscriptions.eleve" })
    @Query("select classe from Classe classe where classe.id = :id")
    Optional<Classe> findOneWithEagerRelationships(@Param("id") Long id);

    long countByArchiveFalse();

    @Query("select classe from Classe classe where classe.archive = false and lower(classe.nomclasse) like lower(concat('%', :q, '%'))")
    List<Classe> search(@Param("q") String q, Pageable pageable);
}
