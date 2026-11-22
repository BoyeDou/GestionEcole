package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Note;
import com.mamadou.scolaire.repository.NoteRepository;
import com.mamadou.scolaire.service.AuditService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import com.mamadou.scolaire.web.rest.support.PageRequestFactory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.Note}.
 */
@RestController
@RequestMapping("/api/notes")
@Transactional
public class NoteResource {

    private static final Logger LOG = LoggerFactory.getLogger(NoteResource.class);

    private static final String ENTITY_NAME = "note";

    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "valeur", "typenote", "datenote", "semestre");

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final NoteRepository noteRepository;

    private final AuditService auditService;

    public NoteResource(NoteRepository noteRepository, AuditService auditService) {
        this.noteRepository = noteRepository;
        this.auditService = auditService;
    }

    /**
     * {@code POST  /notes} : Create a new note.
     *
     * @param note the note to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new note, or with status {@code 400 (Bad Request)} if the note has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Note> createNote(@Valid @RequestBody Note note) throws URISyntaxException {
        LOG.debug("REST request to save Note : {}", note);
        if (note.getId() != null) {
            throw new BadRequestAlertException("A new note cannot already have an ID", ENTITY_NAME, "idexists");
        }
        note.setTypenote(normaliserTypeNote(note.getTypenote()));
        note = noteRepository.save(note);
        auditService.record("CREATE", "NOTE", note.getId(), detailsNote("Creation", note));
        return ResponseEntity.created(new URI("/api/notes/" + note.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, note.getId().toString()))
            .body(note);
    }

    /**
     * {@code PUT  /notes/:id} : Updates an existing note.
     *
     * @param id the id of the note to save.
     * @param note the note to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated note,
     * or with status {@code 400 (Bad Request)} if the note is not valid,
     * or with status {@code 500 (Internal Server Error)} if the note couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable(value = "id", required = false) final Long id, @Valid @RequestBody Note note)
        throws URISyntaxException {
        LOG.debug("REST request to update Note : {}, {}", id, note);
        if (note.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, note.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!noteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        note.setTypenote(normaliserTypeNote(note.getTypenote()));
        note = noteRepository.save(note);
        auditService.record("UPDATE", "NOTE", note.getId(), detailsNote("Modification", note));
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, note.getId().toString()))
            .body(note);
    }

    /**
     * {@code PATCH  /notes/:id} : Partial updates given fields of an existing note, field will ignore if it is null
     *
     * @param id the id of the note to save.
     * @param note the note to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated note,
     * or with status {@code 400 (Bad Request)} if the note is not valid,
     * or with status {@code 404 (Not Found)} if the note is not found,
     * or with status {@code 500 (Internal Server Error)} if the note couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Note> partialUpdateNote(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Note note
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Note partially : {}, {}", id, note);
        if (note.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, note.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!noteRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        if (note.getValeur() != null && (note.getValeur() < 0 || note.getValeur() > 20)) {
            throw new BadRequestAlertException("La note doit etre comprise entre 0 et 20", ENTITY_NAME, "valeurInvalide");
        }

        Optional<Note> result = noteRepository
            .findById(note.getId())
            .map(existingNote -> {
                updateIfPresent(existingNote::setValeur, note.getValeur());
                updateIfPresent(existingNote::setTypenote, note.getTypenote());
                updateIfPresent(existingNote::setDatenote, note.getDatenote());
                updateIfPresent(existingNote::setSemestre, note.getSemestre());
                updateIfPresent(existingNote::setMatiere, note.getMatiere());
                if (note.getTypenote() != null) {
                    existingNote.setTypenote(normaliserTypeNote(note.getTypenote()));
                }

                return existingNote;
            })
            .map(noteRepository::save);
        result.ifPresent(saved -> auditService.record("UPDATE", "NOTE", saved.getId(), detailsNote("Modification", saved)));

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, note.getId().toString())
        );
    }

    /**
     * {@code GET  /notes} : get all the Notes.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Notes in body.
     */
    @GetMapping("")
    public ResponseEntity<List<Note>> getAllNotes(
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size,
        @RequestParam(name = "sort", required = false) List<String> sort
    ) {
        LOG.debug("REST request to get all Notes (page={}, size={})", page, size);
        if (!PageRequestFactory.isPaginationRequested(page, size)) {
            return ResponseEntity.ok(noteRepository.findAllWithEagerRelationships());
        }
        var pageable = PageRequestFactory.build(page, size, sort, SORTABLE_PROPERTIES, Sort.by("id").ascending());
        Page<Note> result = noteRepository.findAllPaged(pageable);
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(result.getTotalElements())).body(result.getContent());
    }

    /**
     * {@code GET  /notes/:id} : get the "id" note.
     *
     * @param id the id of the note to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the note, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Note> getNote(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Note : {}", id);
        Optional<Note> note = noteRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(note);
    }

    /**
     * {@code DELETE  /notes/:id} : delete the "id" note.
     *
     * @param id the id of the note to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable("id") Long id) {
        LOG.debug("REST request to archive Note : {}", id);
        Note entity = noteRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        entity.setArchive(true);
        noteRepository.save(entity);
        auditService.record("ARCHIVE", "NOTE", id, detailsNote("Archivage", entity));
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }

    /**
     * Deux types de notes seulement : Devoir et Composition.
     */
    private String normaliserTypeNote(String typenote) {
        return typenote != null && "Composition".equalsIgnoreCase(typenote.trim()) ? "Composition" : "Devoir";
    }

    private String detailsNote(String prefixe, Note note) {
        String matricule = note.getEleve() == null ? null : note.getEleve().getMatricule();
        String matiere = note.getMatiere() == null ? null : note.getMatiere().getNommatiere();
        return prefixe + " - eleve " + matricule + " - matiere " + matiere + " - valeur " + note.getValeur();
    }
}
