package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Note;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Note entity.
 */
@SuppressWarnings("unused")
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByEleveIdOrderByDatenoteDesc(Long eleveId);

    List<Note> findByEleveIdInOrderByDatenoteDesc(Collection<Long> eleveIds);

    List<Note> findByMatiereId(Long matiereId);

    @Query("select avg(note.valeur) from Note note")
    Double averageValeur();

    @EntityGraph(attributePaths = { "eleve", "matiere" })
    @Query("select note from Note note")
    List<Note> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "eleve", "matiere" })
    @Query("select note from Note note")
    Page<Note> findAllPaged(Pageable pageable);

    @EntityGraph(attributePaths = { "eleve", "matiere" })
    @Query("select note from Note note where note.id = :id")
    Optional<Note> findOneWithEagerRelationships(@Param("id") Long id);
}
