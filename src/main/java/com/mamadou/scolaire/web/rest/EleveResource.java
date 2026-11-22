package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.ParentRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.service.AuditService;
import com.mamadou.scolaire.service.MatriculeGenerator;
import com.mamadou.scolaire.service.UserService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import com.mamadou.scolaire.web.rest.support.CsvExporter;
import com.mamadou.scolaire.web.rest.support.PageRequestFactory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.Eleve}.
 */
@RestController
@RequestMapping("/api/eleves")
@Transactional
public class EleveResource {

    private static final Logger LOG = LoggerFactory.getLogger(EleveResource.class);

    private static final String ENTITY_NAME = "eleve";

    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "matricule", "prenom", "nom", "sexe", "datnaiss");

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final EleveRepository eleveRepository;

    private final UserService userService;

    private final ParentRepository parentRepository;

    private final AuditService auditService;

    public EleveResource(
        EleveRepository eleveRepository,
        UserService userService,
        ParentRepository parentRepository,
        AuditService auditService
    ) {
        this.eleveRepository = eleveRepository;
        this.userService = userService;
        this.parentRepository = parentRepository;
        this.auditService = auditService;
    }

    /**
     * {@code POST  /eleves} : Create a new eleve.
     *
     * @param eleve the eleve to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new eleve, or with status {@code 400 (Bad Request)} if the eleve has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Eleve> createEleve(@Valid @RequestBody Eleve eleve) throws URISyntaxException {
        LOG.debug("REST request to save Eleve : {}", eleve);
        if (eleve.getId() != null) {
            throw new BadRequestAlertException("A new eleve cannot already have an ID", ENTITY_NAME, "idexists");
        }
        appliquerMatricule(eleve);
        creerCompte(eleve);
        synchroniserParent(eleve);
        eleve = eleveRepository.save(eleve);
        auditService.record("CREATE", "ELEVE", eleve.getId(), "Creation de l'eleve " + eleve.getMatricule());
        return ResponseEntity.created(new URI("/api/eleves/" + eleve.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, eleve.getId().toString()))
            .body(eleve);
    }

    /**
     * {@code PUT  /eleves/:id} : Updates an existing eleve.
     *
     * @param id the id of the eleve to save.
     * @param eleve the eleve to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated eleve,
     * or with status {@code 400 (Bad Request)} if the eleve is not valid,
     * or with status {@code 500 (Internal Server Error)} if the eleve couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Eleve> updateEleve(@PathVariable(value = "id", required = false) final Long id, @Valid @RequestBody Eleve eleve)
        throws URISyntaxException {
        LOG.debug("REST request to update Eleve : {}, {}", id, eleve);
        if (eleve.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, eleve.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!eleveRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        preserverLogins(eleve);
        appliquerMatricule(eleve);
        if (eleve.getUserLogin() == null) {
            creerCompte(eleve);
        }
        synchroniserParent(eleve);
        eleve = eleveRepository.save(eleve);
        auditService.record("UPDATE", "ELEVE", eleve.getId(), "Modification de l'eleve " + eleve.getMatricule());
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, eleve.getId().toString()))
            .body(eleve);
    }

    /**
     * {@code PATCH  /eleves/:id} : Partial updates given fields of an existing eleve, field will ignore if it is null
     *
     * @param id the id of the eleve to save.
     * @param eleve the eleve to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated eleve,
     * or with status {@code 400 (Bad Request)} if the eleve is not valid,
     * or with status {@code 404 (Not Found)} if the eleve is not found,
     * or with status {@code 500 (Internal Server Error)} if the eleve couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Eleve> partialUpdateEleve(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Eleve eleve
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Eleve partially : {}, {}", id, eleve);
        if (eleve.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, eleve.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!eleveRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Eleve> result = eleveRepository
            .findById(eleve.getId())
            .map(existingEleve -> {
                updateIfPresent(existingEleve::setMatricule, eleve.getMatricule());
                updateIfPresent(existingEleve::setPrenom, eleve.getPrenom());
                updateIfPresent(existingEleve::setNom, eleve.getNom());
                updateIfPresent(existingEleve::setSexe, eleve.getSexe());
                updateIfPresent(existingEleve::setDatnaiss, eleve.getDatnaiss());
                updateIfPresent(existingEleve::setAdresse, eleve.getAdresse());
                if (eleve.getParent() != null) {
                    existingEleve.setParent(eleve.getParent());
                }
                appliquerMatricule(existingEleve);
                if (existingEleve.getUserLogin() == null) {
                    creerCompte(existingEleve);
                }
                synchroniserParent(existingEleve);

                return existingEleve;
            })
            .map(eleveRepository::save);
        result.ifPresent(saved -> auditService.record("UPDATE", "ELEVE", saved.getId(), "Modification de l'eleve " + saved.getMatricule()));

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, eleve.getId().toString())
        );
    }

    /**
     * {@code GET  /eleves} : get all the Eleves.
     *
     * <p>Sans parametre de pagination, la liste complete est renvoyee afin de
     * rester compatible avec les usages existants. Avec {@code page} ou
     * {@code size}, une page est renvoyee et le total est expose dans l'en-tete
     * {@code X-Total-Count}.</p>
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Eleves in body.
     */
    @GetMapping("")
    public ResponseEntity<List<Eleve>> getAllEleves(
        @RequestParam(name = "inclureArchives", defaultValue = "false") boolean inclureArchives,
        @RequestParam(name = "classeId", required = false) Long classeId,
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size,
        @RequestParam(name = "sort", required = false) List<String> sort
    ) {
        LOG.debug(
            "REST request to get all Eleves (inclureArchives={}, classeId={}, page={}, size={})",
            inclureArchives,
            classeId,
            page,
            size
        );
        if (!PageRequestFactory.isPaginationRequested(page, size)) {
            if (classeId != null) {
                return ResponseEntity.ok(eleveRepository.findByClasseId(classeId, inclureArchives, Pageable.unpaged()).getContent());
            }
            List<Eleve> eleves = inclureArchives
                ? eleveRepository.findAll()
                : eleveRepository
                      .findAll()
                      .stream()
                      .filter(eleve -> !eleve.isArchive())
                      .toList();
            return ResponseEntity.ok(eleves);
        }

        var pageable = PageRequestFactory.build(page, size, sort, SORTABLE_PROPERTIES, Sort.by("id").ascending());
        Page<Eleve> result =
            classeId != null
                ? eleveRepository.findByClasseId(classeId, inclureArchives, pageable)
                : (inclureArchives ? eleveRepository.findAll(pageable) : eleveRepository.findByArchiveFalse(pageable));
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(result.getTotalElements())).body(result.getContent());
    }

    /**
     * {@code GET  /eleves/export} : exporte la liste des eleves au format CSV.
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportEleves(@RequestParam(name = "inclureArchives", defaultValue = "false") boolean inclureArchives) {
        List<Eleve> eleves = inclureArchives
            ? eleveRepository.findAll()
            : eleveRepository
                  .findAll()
                  .stream()
                  .filter(eleve -> !eleve.isArchive())
                  .toList();

        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(CsvExporter.line("Matricule", "Prenom", "Nom", "Sexe", "Date de naissance", "Adresse", "Parent", "Login", "Statut"));
        csv.append('\n');
        for (Eleve eleve : eleves) {
            csv.append(
                CsvExporter.line(
                    eleve.getMatricule(),
                    eleve.getPrenom(),
                    eleve.getNom(),
                    eleve.getSexe(),
                    eleve.getDatnaiss(),
                    eleve.getAdresse(),
                    eleve.getParentLogin(),
                    eleve.getUserLogin(),
                    eleve.isArchive() ? "Archive" : "Actif"
                )
            );
            csv.append('\n');
        }

        auditService.record("EXPORT", "ELEVE", null, "Export CSV de " + eleves.size() + " eleve(s)");
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"eleves.csv\"")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * {@code GET  /eleves/:id} : get the "id" eleve.
     *
     * @param id the id of the eleve to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the eleve, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Eleve> getEleve(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Eleve : {}", id);
        Optional<Eleve> eleve = eleveRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(eleve);
    }

    /**
     * {@code DELETE  /eleves/:id} : archive the "id" eleve.
     *
     * <p>L'eleve n'est plus supprime physiquement : ses notes, paiements, bulletins,
     * absences et inscriptions sont conserves pour la tracabilite, notamment
     * financiere. Le compte de connexion est desactive et l'eleve est marque comme
     * archive ; il disparait des listes courantes mais reste consultable.</p>
     *
     * @param id the id of the eleve to archive.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEleve(@PathVariable("id") Long id) {
        LOG.debug("REST request to archive Eleve : {}", id);
        Eleve eleve = eleveRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        eleve.setArchive(true);
        if (eleve.getUserLogin() != null && !eleve.getUserLogin().isBlank()) {
            userService.deactivateAccount(eleve.getUserLogin());
        }
        eleveRepository.save(eleve);
        auditService.record("ARCHIVE", "ELEVE", eleve.getId(), "Archivage de l'eleve " + eleve.getMatricule());

        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code PUT  /eleves/:id/restaurer} : restaure un eleve archive.
     */
    @PutMapping("/{id}/restaurer")
    public ResponseEntity<Eleve> restaurerEleve(@PathVariable("id") Long id) {
        LOG.debug("REST request to restore Eleve : {}", id);
        Eleve eleve = eleveRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        eleve.setArchive(false);
        if (eleve.getUserLogin() != null && !eleve.getUserLogin().isBlank()) {
            userService.reactivateAccount(eleve.getUserLogin());
        }
        eleveRepository.save(eleve);
        auditService.record("RESTORE", "ELEVE", eleve.getId(), "Restauration de l'eleve " + eleve.getMatricule());
        return ResponseEntity.ok().body(eleve);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private void appliquerMatricule(Eleve eleve) {
        String matricule = MatriculeGenerator.forEleve(eleve.getPrenom(), eleve.getNom(), eleve.getDatnaiss());
        if (matricule == null) {
            throw new BadRequestAlertException(
                "Le prenom, le nom et la date de naissance sont necessaires pour generer le matricule",
                ENTITY_NAME,
                "matriculeimpossible"
            );
        }
        eleve.setMatricule(matricule);
    }

    /**
     * Creates the login account of the student when it does not exist yet.
     * The login is the matricule and the default password can be changed by the user later.
     */
    private void creerCompte(Eleve eleve) {
        String login = eleve.getMatricule().toLowerCase(Locale.ROOT);
        userService.createAccount(
            login,
            UserService.DEFAULT_ACCOUNT_PASSWORD,
            eleve.getPrenom(),
            eleve.getNom(),
            login + "@douschool.local",
            AuthoritiesConstants.ELEVE
        );
        eleve.setUserLogin(login);
    }

    /**
     * Keeps the account links of the student when the update form does not send them.
     */
    private void preserverLogins(Eleve eleve) {
        eleveRepository
            .findById(eleve.getId())
            .ifPresent(existing -> {
                if (eleve.getUserLogin() == null) {
                    eleve.setUserLogin(existing.getUserLogin());
                }
                if (eleve.getParentLogin() == null) {
                    eleve.setParentLogin(existing.getParentLogin());
                }
                if (eleve.getParent() == null) {
                    eleve.setParent(existing.getParent());
                }
            });
    }

    /**
     * Aligne le login parent historique sur le telephone du parent rattache.
     * Le numero de telephone du parent sert d'identifiant de connexion.
     */
    private void synchroniserParent(Eleve eleve) {
        Parent parent = eleve.getParent();
        if (parent == null) {
            return;
        }
        String login = null;
        if (parent.getUserLogin() != null && !parent.getUserLogin().isBlank()) {
            login = parent.getUserLogin();
        } else if (parent.getTelephone() != null && !parent.getTelephone().isBlank()) {
            login = parent.getTelephone();
        } else if (parent.getId() != null) {
            // Le formulaire envoie souvent seulement l'identifiant du parent.
            login = parentRepository
                .findById(parent.getId())
                .map(entity -> entity.getUserLogin() != null ? entity.getUserLogin() : entity.getTelephone())
                .orElse(null);
        }
        if (login != null && !login.isBlank()) {
            eleve.setParentLogin(login);
        }
    }
}
