package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.service.MatriculeGenerator;
import com.mamadou.scolaire.service.UserService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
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
 * REST controller for managing {@link com.mamadou.scolaire.domain.Enseignant}.
 */
@RestController
@RequestMapping("/api/enseignants")
@Transactional
public class EnseignantResource {

    private static final Logger LOG = LoggerFactory.getLogger(EnseignantResource.class);

    private static final String ENTITY_NAME = "enseignant";

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final EnseignantRepository enseignantRepository;

    private final UserService userService;

    public EnseignantResource(EnseignantRepository enseignantRepository, UserService userService) {
        this.enseignantRepository = enseignantRepository;
        this.userService = userService;
    }

    /**
     * {@code POST  /enseignants} : Create a new enseignant.
     *
     * @param enseignant the enseignant to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new enseignant, or with status {@code 400 (Bad Request)} if the enseignant has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Enseignant> createEnseignant(@Valid @RequestBody Enseignant enseignant) throws URISyntaxException {
        LOG.debug("REST request to save Enseignant : {}", enseignant);
        if (enseignant.getId() != null) {
            throw new BadRequestAlertException("A new enseignant cannot already have an ID", ENTITY_NAME, "idexists");
        }
        appliquerMatricule(enseignant);
        creerCompte(enseignant);
        enseignant = enseignantRepository.save(enseignant);
        return ResponseEntity.created(new URI("/api/enseignants/" + enseignant.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, enseignant.getId().toString()))
            .body(enseignant);
    }

    /**
     * {@code PUT  /enseignants/:id} : Updates an existing enseignant.
     *
     * @param id the id of the enseignant to save.
     * @param enseignant the enseignant to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated enseignant,
     * or with status {@code 400 (Bad Request)} if the enseignant is not valid,
     * or with status {@code 500 (Internal Server Error)} if the enseignant couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Enseignant> updateEnseignant(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Enseignant enseignant
    ) throws URISyntaxException {
        LOG.debug("REST request to update Enseignant : {}, {}", id, enseignant);
        if (enseignant.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, enseignant.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!enseignantRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        preserverLogin(enseignant);
        appliquerMatricule(enseignant);
        if (enseignant.getUserLogin() == null) {
            creerCompte(enseignant);
        }
        enseignant = enseignantRepository.save(enseignant);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, enseignant.getId().toString()))
            .body(enseignant);
    }

    /**
     * {@code PATCH  /enseignants/:id} : Partial updates given fields of an existing enseignant, field will ignore if it is null
     *
     * @param id the id of the enseignant to save.
     * @param enseignant the enseignant to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated enseignant,
     * or with status {@code 400 (Bad Request)} if the enseignant is not valid,
     * or with status {@code 404 (Not Found)} if the enseignant is not found,
     * or with status {@code 500 (Internal Server Error)} if the enseignant couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Enseignant> partialUpdateEnseignant(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Enseignant enseignant
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Enseignant partially : {}, {}", id, enseignant);
        if (enseignant.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, enseignant.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!enseignantRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Enseignant> result = enseignantRepository
            .findById(enseignant.getId())
            .map(existingEnseignant -> {
                updateIfPresent(existingEnseignant::setPrenom, enseignant.getPrenom());
                updateIfPresent(existingEnseignant::setNom, enseignant.getNom());
                updateIfPresent(existingEnseignant::setDatnaiss, enseignant.getDatnaiss());
                updateIfPresent(existingEnseignant::setCin, enseignant.getCin());
                updateIfPresent(existingEnseignant::setSpecialite, enseignant.getSpecialite());
                appliquerMatricule(existingEnseignant);
                if (existingEnseignant.getUserLogin() == null) {
                    creerCompte(existingEnseignant);
                }

                return existingEnseignant;
            })
            .map(enseignantRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, enseignant.getId().toString())
        );
    }

    /**
     * {@code GET  /enseignants} : get all the Enseignants.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Enseignants in body.
     */
    @GetMapping("")
    public List<Enseignant> getAllEnseignants() {
        LOG.debug("REST request to get all Enseignants");
        return enseignantRepository
            .findAll()
            .stream()
            .filter(enseignant -> !enseignant.isArchive())
            .toList();
    }

    /**
     * {@code GET  /enseignants/:id} : get the "id" enseignant.
     *
     * @param id the id of the enseignant to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the enseignant, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Enseignant> getEnseignant(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Enseignant : {}", id);
        Optional<Enseignant> enseignant = enseignantRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(enseignant);
    }

    /**
     * {@code DELETE  /enseignants/:id} : delete the "id" enseignant.
     *
     * @param id the id of the enseignant to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnseignant(@PathVariable("id") Long id) {
        LOG.debug("REST request to archive Enseignant : {}", id);
        Enseignant enseignant = enseignantRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        if (enseignant.getUserLogin() != null) {
            userService.deactivateAccount(enseignant.getUserLogin());
        }
        enseignant.setArchive(true);
        enseignantRepository.save(enseignant);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private void appliquerMatricule(Enseignant enseignant) {
        String matricule = MatriculeGenerator.forEnseignant(enseignant.getPrenom(), enseignant.getNom(), enseignant.getDatnaiss());
        if (matricule == null) {
            throw new BadRequestAlertException(
                "Le prenom, le nom et la date de naissance sont necessaires pour generer le matricule",
                ENTITY_NAME,
                "matriculeimpossible"
            );
        }
        enseignant.setMatricule(matricule);
    }

    /**
     * Creates the login account of the teacher when it does not exist yet.
     * The login is the matricule and the default password can be changed by the user later.
     */
    private void creerCompte(Enseignant enseignant) {
        String login = enseignant.getMatricule().toLowerCase(Locale.ROOT);
        userService.createAccount(
            login,
            UserService.DEFAULT_ACCOUNT_PASSWORD,
            enseignant.getPrenom(),
            enseignant.getNom(),
            login + "@douschool.local",
            AuthoritiesConstants.PROFESSEUR
        );
        enseignant.setUserLogin(login);
    }

    /**
     * Keeps the account link of the teacher when the update form does not send it.
     */
    private void preserverLogin(Enseignant enseignant) {
        enseignantRepository
            .findById(enseignant.getId())
            .ifPresent(existing -> {
                if (enseignant.getUserLogin() == null) {
                    enseignant.setUserLogin(existing.getUserLogin());
                }
            });
    }
}
