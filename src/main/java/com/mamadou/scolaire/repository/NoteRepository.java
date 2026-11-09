package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Note;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Note entity.
 */
@SuppressWarnings("unused")
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByEleveIdOrderByDatenoteDesc(Long eleveId);

    List<Note> findByEleveIdInOrderByDatenoteDesc(Collection<Long> eleveIds);
}
