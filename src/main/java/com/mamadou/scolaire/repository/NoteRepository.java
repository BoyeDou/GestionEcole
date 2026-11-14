package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Note;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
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

    @Modifying
    @Query("delete from Note note where note.matiere.id = :matiereId")
    int deleteByMatiereId(@Param("matiereId") Long matiereId);

    @Modifying
    @Query("delete from Note note where note.eleve.id = :eleveId")
    int deleteByEleveId(@Param("eleveId") Long eleveId);

    @EntityGraph(attributePaths = { "eleve", "matiere" })
    @Query("select note from Note note")
    List<Note> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "eleve", "matiere" })
    @Query("select note from Note note where note.id = :id")
    Optional<Note> findOneWithEagerRelationships(@Param("id") Long id);
}
