package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Absence;
import com.mamadou.scolaire.repository.AbsenceRepository;
import com.mamadou.scolaire.service.AuditService;
import com.mamadou.scolaire.service.NotificationService;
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
 * REST controller for managing {@link com.mamadou.scolaire.domain.Absence}.
 */
@RestController
@RequestMapping("/api/absences")
@Transactional
public class AbsenceResource {

    private static final Logger LOG = LoggerFactory.getLogger(AbsenceResource.class);

    private static final String ENTITY_NAME = "absence";

    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "dateabsence", "motif", "nbrheures");

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final AbsenceRepository absenceRepository;

    private final AuditService auditService;

    private final NotificationService notificationService;

    public AbsenceResource(AbsenceRepository absenceRepository, AuditService auditService, NotificationService notificationService) {
        this.absenceRepository = absenceRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * {@code POST  /absences} : Create a new absence.
     *
     * @param absence the absence to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new absence, or with status {@code 400 (Bad Request)} if the absence has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Absence> createAbsence(@Valid @RequestBody Absence absence) throws URISyntaxException {
        LOG.debug("REST request to save Absence : {}", absence);
        if (absence.getId() != null) {
            throw new BadRequestAlertException("A new absence cannot already have an ID", ENTITY_NAME, "idexists");
        }
        absence = absenceRepository.save(absence);
        notifierAbsence(absence);
        return ResponseEntity.created(new URI("/api/absences/" + absence.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, absence.getId().toString()))
            .body(absence);
    }

    /**
     * {@code PUT  /absences/:id} : Updates an existing absence.
     *
     * @param id the id of the absence to save.
     * @param absence the absence to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated absence,
     * or with status {@code 400 (Bad Request)} if the absence is not valid,
     * or with status {@code 500 (Internal Server Error)} if the absence couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Absence> updateAbsence(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Absence absence
    ) throws URISyntaxException {
        LOG.debug("REST request to update Absence : {}, {}", id, absence);
        if (absence.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, absence.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!absenceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        absence = absenceRepository.save(absence);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, absence.getId().toString()))
            .body(absence);
    }

    /**
     * {@code PATCH  /absences/:id} : Partial updates given fields of an existing absence, field will ignore if it is null
     *
     * @param id the id of the absence to save.
     * @param absence the absence to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated absence,
     * or with status {@code 400 (Bad Request)} if the absence is not valid,
     * or with status {@code 404 (Not Found)} if the absence is not found,
     * or with status {@code 500 (Internal Server Error)} if the absence couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Absence> partialUpdateAbsence(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Absence absence
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Absence partially : {}, {}", id, absence);
        if (absence.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, absence.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!absenceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Absence> result = absenceRepository
            .findById(absence.getId())
            .map(existingAbsence -> {
                updateIfPresent(existingAbsence::setDateabsence, absence.getDateabsence());
                updateIfPresent(existingAbsence::setMotif, absence.getMotif());
                updateIfPresent(existingAbsence::setNbrheures, absence.getNbrheures());

                return existingAbsence;
            })
            .map(absenceRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, absence.getId().toString())
        );
    }

    /**
     * {@code GET  /absences} : get all the Absences.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Absences in body.
     */
    @GetMapping("")
    public ResponseEntity<List<Absence>> getAllAbsences(
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size,
        @RequestParam(name = "sort", required = false) List<String> sort
    ) {
        LOG.debug("REST request to get all Absences (page={}, size={})", page, size);
        if (!PageRequestFactory.isPaginationRequested(page, size)) {
            return ResponseEntity.ok(absenceRepository.findAllWithEagerRelationships());
        }
        var pageable = PageRequestFactory.build(page, size, sort, SORTABLE_PROPERTIES, Sort.by("id").ascending());
        Page<Absence> result = absenceRepository.findAllPaged(pageable);
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(result.getTotalElements())).body(result.getContent());
    }

    /**
     * {@code GET  /absences/:id} : get the "id" absence.
     *
     * @param id the id of the absence to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the absence, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Absence> getAbsence(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Absence : {}", id);
        Optional<Absence> absence = absenceRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(absence);
    }

    /**
     * {@code DELETE  /absences/:id} : delete the "id" absence.
     *
     * @param id the id of the absence to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAbsence(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Absence : {}", id);
        Absence entity = absenceRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        entity.setArchive(true);
        absenceRepository.save(entity);
        auditService.record("ARCHIVE", "ABSENCE", id, "Archivage de l'absence " + id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private void notifierAbsence(Absence absence) {
        if (absence.getEleve() == null) {
            return;
        }
        String message =
            "Une absence a ete enregistree le " +
            (absence.getDateabsence() == null ? "" : absence.getDateabsence()) +
            (absence.getMotif() == null || absence.getMotif().isBlank() ? "." : " (" + absence.getMotif() + ").");
        notificationService.notifierEleveEtParent(absence.getEleve(), "Absence enregistree", message, "ABSENCE", "/mon-espace");
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
