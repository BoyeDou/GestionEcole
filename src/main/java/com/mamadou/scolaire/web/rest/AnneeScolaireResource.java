package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.AnneeScolaire;
import com.mamadou.scolaire.repository.AnneeScolaireRepository;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.AnneeScolaire}.
 */
@RestController
@RequestMapping("/api/annee-scolaires")
@Transactional
public class AnneeScolaireResource {

    private static final Logger LOG = LoggerFactory.getLogger(AnneeScolaireResource.class);

    private static final String ENTITY_NAME = "anneeScolaire";

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final AnneeScolaireRepository anneeScolaireRepository;

    public AnneeScolaireResource(AnneeScolaireRepository anneeScolaireRepository) {
        this.anneeScolaireRepository = anneeScolaireRepository;
    }

    /**
     * {@code POST  /annee-scolaires} : Create a new anneeScolaire.
     *
     * @param anneeScolaire the anneeScolaire to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new anneeScolaire, or with status {@code 400 (Bad Request)} if the anneeScolaire has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AnneeScolaire> createAnneeScolaire(@Valid @RequestBody AnneeScolaire anneeScolaire) throws URISyntaxException {
        LOG.debug("REST request to save AnneeScolaire : {}", anneeScolaire);
        if (anneeScolaire.getId() != null) {
            throw new BadRequestAlertException("A new anneeScolaire cannot already have an ID", ENTITY_NAME, "idexists");
        }
        anneeScolaire = anneeScolaireRepository.save(anneeScolaire);
        return ResponseEntity.created(new URI("/api/annee-scolaires/" + anneeScolaire.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, anneeScolaire.getId().toString()))
            .body(anneeScolaire);
    }

    /**
     * {@code PUT  /annee-scolaires/:id} : Updates an existing anneeScolaire.
     *
     * @param id the id of the anneeScolaire to save.
     * @param anneeScolaire the anneeScolaire to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated anneeScolaire,
     * or with status {@code 400 (Bad Request)} if the anneeScolaire is not valid,
     * or with status {@code 500 (Internal Server Error)} if the anneeScolaire couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AnneeScolaire> updateAnneeScolaire(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AnneeScolaire anneeScolaire
    ) throws URISyntaxException {
        LOG.debug("REST request to update AnneeScolaire : {}, {}", id, anneeScolaire);
        if (anneeScolaire.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, anneeScolaire.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!anneeScolaireRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        anneeScolaire = anneeScolaireRepository.save(anneeScolaire);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, anneeScolaire.getId().toString()))
            .body(anneeScolaire);
    }

    /**
     * {@code PATCH  /annee-scolaires/:id} : Partial updates given fields of an existing anneeScolaire, field will ignore if it is null
     *
     * @param id the id of the anneeScolaire to save.
     * @param anneeScolaire the anneeScolaire to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated anneeScolaire,
     * or with status {@code 400 (Bad Request)} if the anneeScolaire is not valid,
     * or with status {@code 404 (Not Found)} if the anneeScolaire is not found,
     * or with status {@code 500 (Internal Server Error)} if the anneeScolaire couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AnneeScolaire> partialUpdateAnneeScolaire(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AnneeScolaire anneeScolaire
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AnneeScolaire partially : {}, {}", id, anneeScolaire);
        if (anneeScolaire.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, anneeScolaire.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!anneeScolaireRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AnneeScolaire> result = anneeScolaireRepository
            .findById(anneeScolaire.getId())
            .map(existingAnneeScolaire -> {
                updateIfPresent(existingAnneeScolaire::setDatedebut, anneeScolaire.getDatedebut());
                updateIfPresent(existingAnneeScolaire::setDatefin, anneeScolaire.getDatefin());
                updateIfPresent(existingAnneeScolaire::setLibelle, anneeScolaire.getLibelle());

                return existingAnneeScolaire;
            })
            .map(anneeScolaireRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, anneeScolaire.getId().toString())
        );
    }

    /**
     * {@code GET  /annee-scolaires} : get all the Annee Scolaires.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Annee Scolaires in body.
     */
    @GetMapping("")
    public List<AnneeScolaire> getAllAnneeScolaires() {
        LOG.debug("REST request to get all AnneeScolaires");
        return anneeScolaireRepository
            .findAll()
            .stream()
            .filter(annee -> !annee.isArchive())
            .toList();
    }

    /**
     * {@code GET  /annee-scolaires/:id} : get the "id" anneeScolaire.
     *
     * @param id the id of the anneeScolaire to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the anneeScolaire, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AnneeScolaire> getAnneeScolaire(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AnneeScolaire : {}", id);
        Optional<AnneeScolaire> anneeScolaire = anneeScolaireRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(anneeScolaire);
    }

    /**
     * {@code DELETE  /annee-scolaires/:id} : delete the "id" anneeScolaire.
     *
     * @param id the id of the anneeScolaire to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnneeScolaire(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AnneeScolaire : {}", id);
        AnneeScolaire entity = anneeScolaireRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        entity.setArchive(true);
        anneeScolaireRepository.save(entity);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
