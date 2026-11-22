package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Bulletin;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Note;
import com.mamadou.scolaire.repository.BulletinRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.NoteRepository;
import com.mamadou.scolaire.service.PdfService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.Bulletin}.
 */
@RestController
@RequestMapping("/api/bulletins")
@Transactional
public class BulletinResource {

    private static final Logger LOG = LoggerFactory.getLogger(BulletinResource.class);

    private static final String ENTITY_NAME = "bulletin";

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final BulletinRepository bulletinRepository;
    private final EleveRepository eleveRepository;
    private final NoteRepository noteRepository;
    private final PdfService pdfService;

    public BulletinResource(
        BulletinRepository bulletinRepository,
        EleveRepository eleveRepository,
        NoteRepository noteRepository,
        PdfService pdfService
    ) {
        this.bulletinRepository = bulletinRepository;
        this.eleveRepository = eleveRepository;
        this.noteRepository = noteRepository;
        this.pdfService = pdfService;
    }

    /**
     * Genere le bulletin d'un eleve au format PDF, avec en-tete, logo, signature et QR code.
     */
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> getBulletinPdf(@RequestParam("eleveId") Long eleveId, @RequestParam("semestre") Integer semestre) {
        Eleve eleve = eleveRepository
            .findById(eleveId)
            .orElseThrow(() -> new BadRequestAlertException("Eleve introuvable", ENTITY_NAME, "elevenotfound"));
        List<Note> notes = noteRepository
            .findByEleveIdOrderByDatenoteDesc(eleveId)
            .stream()
            .filter(note -> Objects.equals(note.getSemestre(), semestre))
            .toList();
        Bulletin bulletin = bulletinRepository.findFirstByEleveIdAndSemestreOrderByIdAsc(eleveId, semestre).orElse(null);
        byte[] pdf = pdfService.bulletin(eleve, semestre, notes, bulletin);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bulletin-" + eleveId + "-S" + semestre + ".pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    /**
     * Enregistre l'appreciation personnalisee d'un bulletin.
     *
     * <p>Les moyennes ne sont jamais saisies a la main : elles sont recalculees a partir des notes.
     * L'administrateur peut uniquement ajuster l'appreciation du bulletin existant.</p>
     */
    @PostMapping("/appreciation")
    public ResponseEntity<Bulletin> saveAppreciation(@RequestBody BulletinAppreciationRequest request) {
        LOG.debug("REST request to save bulletin appreciation : {}", request);
        if (request.eleveId() == null || request.semestre() == null) {
            throw new BadRequestAlertException("L'eleve et le semestre sont obligatoires", ENTITY_NAME, "invalidappreciation");
        }
        Eleve eleve = eleveRepository
            .findById(request.eleveId())
            .orElseThrow(() -> new BadRequestAlertException("Eleve introuvable", ENTITY_NAME, "elevenotfound"));
        Bulletin bulletin = bulletinRepository
            .findFirstByEleveIdAndSemestreOrderByIdAsc(request.eleveId(), request.semestre())
            .orElseGet(Bulletin::new);
        bulletin.setEleve(eleve);
        bulletin.setSemestre(request.semestre());
        bulletin.setMoyenne(request.moyenne());
        bulletin.setAppreciation(request.appreciation());
        bulletin = bulletinRepository.save(bulletin);
        return ResponseEntity.ok().body(bulletin);
    }

    /**
     * {@code POST  /bulletins} : Create a new bulletin.
     *
     * @param bulletin the bulletin to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new bulletin, or with status {@code 400 (Bad Request)} if the bulletin has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Bulletin> createBulletin(@RequestBody Bulletin bulletin) throws URISyntaxException {
        LOG.debug("REST request to save Bulletin : {}", bulletin);
        if (bulletin.getId() != null) {
            throw new BadRequestAlertException("A new bulletin cannot already have an ID", ENTITY_NAME, "idexists");
        }
        bulletin = bulletinRepository.save(bulletin);
        return ResponseEntity.created(new URI("/api/bulletins/" + bulletin.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, bulletin.getId().toString()))
            .body(bulletin);
    }

    /**
     * {@code PUT  /bulletins/:id} : Updates an existing bulletin.
     *
     * @param id the id of the bulletin to save.
     * @param bulletin the bulletin to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bulletin,
     * or with status {@code 400 (Bad Request)} if the bulletin is not valid,
     * or with status {@code 500 (Internal Server Error)} if the bulletin couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Bulletin> updateBulletin(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Bulletin bulletin
    ) throws URISyntaxException {
        LOG.debug("REST request to update Bulletin : {}, {}", id, bulletin);
        if (bulletin.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bulletin.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bulletinRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        bulletin = bulletinRepository.save(bulletin);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bulletin.getId().toString()))
            .body(bulletin);
    }

    /**
     * {@code PATCH  /bulletins/:id} : Partial updates given fields of an existing bulletin, field will ignore if it is null
     *
     * @param id the id of the bulletin to save.
     * @param bulletin the bulletin to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated bulletin,
     * or with status {@code 400 (Bad Request)} if the bulletin is not valid,
     * or with status {@code 404 (Not Found)} if the bulletin is not found,
     * or with status {@code 500 (Internal Server Error)} if the bulletin couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Bulletin> partialUpdateBulletin(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Bulletin bulletin
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Bulletin partially : {}, {}", id, bulletin);
        if (bulletin.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, bulletin.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!bulletinRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Bulletin> result = bulletinRepository
            .findById(bulletin.getId())
            .map(existingBulletin -> {
                updateIfPresent(existingBulletin::setSemestre, bulletin.getSemestre());
                updateIfPresent(existingBulletin::setMoyenne, bulletin.getMoyenne());
                updateIfPresent(existingBulletin::setRang, bulletin.getRang());
                updateIfPresent(existingBulletin::setAppreciation, bulletin.getAppreciation());

                return existingBulletin;
            })
            .map(bulletinRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, bulletin.getId().toString())
        );
    }

    /**
     * {@code GET  /bulletins} : get all the Bulletins.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Bulletins in body.
     */
    @GetMapping("")
    public List<Bulletin> getAllBulletins() {
        LOG.debug("REST request to get all Bulletins");
        return bulletinRepository.findAllWithEagerRelationships();
    }

    /**
     * {@code GET  /bulletins/:id} : get the "id" bulletin.
     *
     * @param id the id of the bulletin to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the bulletin, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Bulletin> getBulletin(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Bulletin : {}", id);
        Optional<Bulletin> bulletin = bulletinRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(bulletin);
    }

    /**
     * {@code DELETE  /bulletins/:id} : delete the "id" bulletin.
     *
     * @param id the id of the bulletin to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBulletin(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Bulletin : {}", id);
        Bulletin entity = bulletinRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        entity.setArchive(true);
        bulletinRepository.save(entity);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }

    public record BulletinAppreciationRequest(Long eleveId, Integer semestre, Double moyenne, String appreciation) {}
}
