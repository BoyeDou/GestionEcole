package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.service.AuditService;
import com.mamadou.scolaire.service.FactureService;
import com.mamadou.scolaire.service.NotificationService;
import com.mamadou.scolaire.service.PdfService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import com.mamadou.scolaire.web.rest.support.CsvExporter;
import com.mamadou.scolaire.web.rest.support.PageRequestFactory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.Paiement}.
 */
@RestController
@RequestMapping("/api/paiements")
@Transactional
public class PaiementResource {

    private static final Logger LOG = LoggerFactory.getLogger(PaiementResource.class);

    private static final String ENTITY_NAME = "paiement";

    private static final Set<String> SORTABLE_PROPERTIES = Set.of("id", "montant", "datepaiement", "modepaiement", "libelle", "facture");

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final PaiementRepository paiementRepository;

    private final EleveRepository eleveRepository;

    private final AuditService auditService;

    private final NotificationService notificationService;

    private final PdfService pdfService;

    public PaiementResource(
        PaiementRepository paiementRepository,
        EleveRepository eleveRepository,
        AuditService auditService,
        NotificationService notificationService,
        PdfService pdfService
    ) {
        this.paiementRepository = paiementRepository;
        this.eleveRepository = eleveRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
        this.pdfService = pdfService;
    }

    /**
     * {@code POST  /paiements} : Create a new paiement.
     *
     * @param paiement the paiement to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new paiement, or with status {@code 400 (Bad Request)} if the paiement has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Paiement> createPaiement(@Valid @RequestBody Paiement paiement) throws URISyntaxException {
        LOG.debug("REST request to save Paiement : {}", paiement);
        if (paiement.getId() != null) {
            throw new BadRequestAlertException("A new paiement cannot already have an ID", ENTITY_NAME, "idexists");
        }
        appliquerFacture(paiement);
        verifierFactureNonPayee(paiement, null);
        paiement.setAnnule(false);
        paiement.setMotifAnnulation(null);
        paiement.setDateAnnulation(null);
        paiement.setAnnulePar(null);
        paiement = paiementRepository.save(paiement);
        auditService.record("CREATE", "PAIEMENT", paiement.getId(), detailsPaiement("Creation", paiement));
        notifierPaiement(paiement);
        return ResponseEntity.created(new URI("/api/paiements/" + paiement.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, paiement.getId().toString()))
            .body(paiement);
    }

    /**
     * {@code PUT  /paiements/:id} : Updates an existing paiement.
     *
     * @param id the id of the paiement to save.
     * @param paiement the paiement to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paiement,
     * or with status {@code 400 (Bad Request)} if the paiement is not valid,
     * or with status {@code 500 (Internal Server Error)} if the paiement couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Paiement> updatePaiement(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Paiement paiement
    ) throws URISyntaxException {
        LOG.debug("REST request to update Paiement : {}, {}", id, paiement);
        if (paiement.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paiement.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paiementRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        Paiement existant = paiementRepository.findById(id).orElseThrow();
        if (existant.isAnnule()) {
            throw new BadRequestAlertException("Un paiement annule ne peut plus etre modifie", ENTITY_NAME, "paiementannule");
        }

        appliquerFacture(paiement);
        verifierFactureNonPayee(paiement, id);
        paiement = paiementRepository.save(paiement);
        auditService.record("UPDATE", "PAIEMENT", paiement.getId(), detailsPaiement("Modification", paiement));
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paiement.getId().toString()))
            .body(paiement);
    }

    /**
     * {@code PATCH  /paiements/:id} : Partial updates given fields of an existing paiement, field will ignore if it is null
     *
     * @param id the id of the paiement to save.
     * @param paiement the paiement to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated paiement,
     * or with status {@code 400 (Bad Request)} if the paiement is not valid,
     * or with status {@code 404 (Not Found)} if the paiement is not found,
     * or with status {@code 500 (Internal Server Error)} if the paiement couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Paiement> partialUpdatePaiement(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Paiement paiement
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Paiement partially : {}, {}", id, paiement);
        if (paiement.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, paiement.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!paiementRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Paiement> result = paiementRepository
            .findById(paiement.getId())
            .map(existingPaiement -> {
                if (existingPaiement.isAnnule()) {
                    throw new BadRequestAlertException("Un paiement annule ne peut plus etre modifie", ENTITY_NAME, "paiementannule");
                }
                updateIfPresent(existingPaiement::setMontant, paiement.getMontant());
                updateIfPresent(existingPaiement::setDatepaiement, paiement.getDatepaiement());
                updateIfPresent(existingPaiement::setModepaiement, paiement.getModepaiement());
                updateIfPresent(existingPaiement::setLibelle, paiement.getLibelle());
                updateIfPresent(existingPaiement::setFacture, paiement.getFacture());
                appliquerFacture(existingPaiement);

                return existingPaiement;
            })
            .map(paiementRepository::save);
        result.ifPresent(saved -> auditService.record("UPDATE", "PAIEMENT", saved.getId(), detailsPaiement("Modification", saved)));

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paiement.getId().toString())
        );
    }

    /**
     * {@code GET  /paiements} : get all the Paiements.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Paiements in body.
     */
    @GetMapping("")
    public ResponseEntity<List<Paiement>> getAllPaiements(
        @RequestParam(name = "page", required = false) Integer page,
        @RequestParam(name = "size", required = false) Integer size,
        @RequestParam(name = "sort", required = false) List<String> sort
    ) {
        LOG.debug("REST request to get all Paiements (page={}, size={})", page, size);
        if (!PageRequestFactory.isPaginationRequested(page, size)) {
            return ResponseEntity.ok(paiementRepository.findAllWithEagerRelationships());
        }

        var pageable = PageRequestFactory.build(page, size, sort, SORTABLE_PROPERTIES, Sort.by("id").ascending());
        Page<Paiement> result = paiementRepository.findAllPaged(pageable);
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(result.getTotalElements())).body(result.getContent());
    }

    /**
     * {@code GET  /paiements/export} : exporte la liste des paiements au format CSV.
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportPaiements(@RequestParam(name = "inclureAnnules", defaultValue = "true") boolean inclureAnnules) {
        List<Paiement> paiements = paiementRepository
            .findAllWithEagerRelationships()
            .stream()
            .filter(paiement -> inclureAnnules || !paiement.isAnnule())
            .toList();

        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(
            CsvExporter.line("ID", "Matricule", "Eleve", "Montant", "Date", "Mode", "Libelle", "Facture", "Statut", "Motif annulation")
        );
        csv.append('\n');
        for (Paiement paiement : paiements) {
            Eleve eleve = paiement.getEleve();
            String nom =
                eleve == null
                    ? ""
                    : ((eleve.getPrenom() == null ? "" : eleve.getPrenom() + " ") + (eleve.getNom() == null ? "" : eleve.getNom())).trim();
            csv.append(
                CsvExporter.line(
                    paiement.getId(),
                    eleve == null ? null : eleve.getMatricule(),
                    nom,
                    paiement.getMontant(),
                    paiement.getDatepaiement(),
                    paiement.getModepaiement(),
                    paiement.getLibelle(),
                    paiement.getFacture(),
                    paiement.isAnnule() ? "Annule" : "Paye",
                    paiement.getMotifAnnulation()
                )
            );
            csv.append('\n');
        }

        auditService.record("EXPORT", "PAIEMENT", null, "Export CSV de " + paiements.size() + " paiement(s)");
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"paiements.csv\"")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * {@code POST  /paiements/relances-impayes} : notifie les eleves et parents
     * ayant au moins une facture non reglee.
     */
    @PostMapping("/relances-impayes")
    public ResponseEntity<RelanceResult> relancerImpayes() {
        List<Eleve> eleves = eleveRepository
            .findAll()
            .stream()
            .filter(eleve -> !eleve.isArchive())
            .toList();
        int elevesNotifies = 0;
        long facturesImpayees = 0;
        for (Eleve eleve : eleves) {
            Set<String> facturesPayees = paiementRepository
                .findByEleveId(eleve.getId())
                .stream()
                .filter(paiement -> !paiement.isAnnule() && paiement.getFacture() != null)
                .map(Paiement::getFacture)
                .collect(Collectors.toSet());
            long manquantes = FactureService.FACTURES.stream()
                .filter(facture -> !facturesPayees.contains(facture.code()))
                .count();
            if (manquantes == 0) {
                continue;
            }
            elevesNotifies++;
            facturesImpayees += manquantes;
            notificationService.notifierEleveEtParent(
                eleve,
                "Rappel de paiement",
                "Vous avez " + manquantes + " facture(s) non reglee(s). Consultez votre espace pour connaitre le detail.",
                "PAIEMENT",
                "/mon-espace"
            );
        }
        auditService.record(
            "RELANCE",
            "PAIEMENT",
            null,
            "Relance des impayes : " + elevesNotifies + " eleve(s), " + facturesImpayees + " facture(s)"
        );
        return ResponseEntity.ok(new RelanceResult(elevesNotifies, facturesImpayees));
    }

    /**
     * {@code GET  /paiements/factures?matricule=...} : liste les factures d'un eleve.
     * Chaque facture indique si elle est deja payee.
     */
    @GetMapping("/factures")
    public ResponseEntity<FacturesEleve> getFacturesEleve(@RequestParam("matricule") String matricule) {
        LOG.debug("REST request to get factures for eleve matricule : {}", matricule);
        if (matricule == null || matricule.isBlank()) {
            throw new BadRequestAlertException("Le matricule est obligatoire", ENTITY_NAME, "matriculeobligatoire");
        }
        Optional<Eleve> eleve = eleveRepository.findFirstByMatriculeIgnoreCase(matricule.trim());
        if (eleve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Eleve eleveTrouve = eleve.orElseThrow();
        List<Paiement> paiements = paiementRepository
            .findByEleveId(eleveTrouve.getId())
            .stream()
            .filter(p -> !p.isAnnule())
            .toList();
        Map<String, Paiement> paiementsParFacture = paiements
            .stream()
            .filter(paiement -> paiement.getFacture() != null && !paiement.getFacture().isBlank())
            .collect(Collectors.toMap(paiement -> paiement.getFacture().toUpperCase(), Function.identity(), (a, b) -> a));

        List<FactureInfo> factures = FactureService.FACTURES.stream()
            .map(definition -> {
                Paiement paiement = paiementsParFacture.get(definition.code());
                return new FactureInfo(
                    definition.code(),
                    definition.libelle(),
                    definition.montant(),
                    paiement != null,
                    paiement == null ? null : paiement.getId(),
                    paiement == null ? null : paiement.getDatepaiement()
                );
            })
            .toList();

        FacturesEleve result = new FacturesEleve(
            new EleveInfo(eleveTrouve.getId(), eleveTrouve.getMatricule(), eleveTrouve.getPrenom(), eleveTrouve.getNom()),
            factures
        );
        return ResponseEntity.ok(result);
    }

    /**
     * {@code GET  /paiements/:id} : get the "id" paiement.
     *
     * @param id the id of the paiement to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the paiement, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Paiement> getPaiement(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Paiement : {}", id);
        Optional<Paiement> paiement = paiementRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(paiement);
    }

    /**
     * {@code GET  /paiements/:id/recu} : reçu de paiement au format PDF.
     */
    @GetMapping("/{id}/recu")
    public ResponseEntity<byte[]> getRecuPaiement(@PathVariable("id") Long id) {
        Paiement paiement = paiementRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new BadRequestAlertException("Paiement introuvable", ENTITY_NAME, "idnotfound"));
        byte[] pdf = pdfService.recuPaiement(paiement);
        auditService.record("EXPORT", "PAIEMENT", id, "Reçu PDF du paiement " + id);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"recu-paiement-" + id + ".pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    /**
     * {@code PUT  /paiements/:id/annuler} : annule le paiement en conservant sa trace.
     *
     * @param id the id of the paiement to cancel.
     * @param request the cancellation reason.
     * @return the updated paiement.
     */
    @PutMapping("/{id}/annuler")
    public ResponseEntity<Paiement> annulerPaiement(@PathVariable("id") Long id, @RequestBody(required = false) AnnulationRequest request) {
        LOG.debug("REST request to cancel Paiement : {}", id);
        String motif =
            request == null || request.motif() == null || request.motif().isBlank() ? "Annulation manuelle" : request.motif().trim();
        Paiement paiement = marquerAnnule(id, motif);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, paiement.getId().toString()))
            .body(paiement);
    }

    /**
     * {@code DELETE  /paiements/:id} : annule le "id" paiement.
     *
     * <p>Le paiement n'est plus supprime physiquement : il reste dans
     * l'historique avec le statut annule pour preserver la tracabilite.</p>
     *
     * @param id the id of the paiement to cancel.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaiement(@PathVariable("id") Long id) {
        LOG.debug("REST request to cancel Paiement : {}", id);
        marquerAnnule(id, "Annulation depuis la liste des paiements");
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private Paiement marquerAnnule(Long id, String motif) {
        Paiement paiement = paiementRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        if (paiement.isAnnule()) {
            throw new BadRequestAlertException("Ce paiement est deja annule", ENTITY_NAME, "paiementdejaannule");
        }
        paiement.setAnnule(true);
        paiement.setMotifAnnulation(motif);
        paiement.setDateAnnulation(Instant.now());
        paiement.setAnnulePar(SecurityUtils.getCurrentUserLogin().orElse("system"));
        Paiement saved = paiementRepository.save(paiement);
        auditService.record("CANCEL", "PAIEMENT", saved.getId(), detailsPaiement("Annulation (" + motif + ")", saved));
        return saved;
    }

    private String detailsPaiement(String prefixe, Paiement paiement) {
        String matricule = paiement.getEleve() == null ? null : paiement.getEleve().getMatricule();
        return prefixe + " - facture " + paiement.getFacture() + " - montant " + paiement.getMontant() + " - eleve " + matricule;
    }

    private void notifierPaiement(Paiement paiement) {
        if (paiement.getEleve() == null) {
            return;
        }
        String libelle = FactureService.trouver(paiement.getFacture())
            .map(FactureService.FactureDefinition::libelle)
            .orElse(paiement.getLibelle());
        String message =
            "Un paiement de " +
            paiement.getMontant() +
            " F a ete enregistre" +
            (libelle == null || libelle.isBlank() ? "." : " pour " + libelle + ".");
        notificationService.notifierEleveEtParent(paiement.getEleve(), "Paiement enregistre", message, "PAIEMENT", "/mon-espace");
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }

    /**
     * Force le libelle et le montant a partir de la facture choisie.
     */
    private void appliquerFacture(Paiement paiement) {
        if (paiement.getFacture() == null || paiement.getFacture().isBlank()) {
            return;
        }
        FactureService.FactureDefinition definition = FactureService.trouver(paiement.getFacture()).orElseThrow(() ->
            new BadRequestAlertException("Facture inconnue", ENTITY_NAME, "factureinconnue")
        );
        paiement.setFacture(definition.code());
        paiement.setLibelle(definition.libelle());
        paiement.setMontant(definition.montant());
        if (paiement.getDatepaiement() == null) {
            paiement.setDatepaiement(LocalDate.now());
        }
        if (paiement.getModepaiement() == null || paiement.getModepaiement().isBlank()) {
            paiement.setModepaiement("Espèces");
        }
    }

    /**
     * Empeche de payer deux fois la meme facture pour un eleve.
     */
    private void verifierFactureNonPayee(Paiement paiement, Long idPaiement) {
        if (paiement.getFacture() == null || paiement.getEleve() == null || paiement.getEleve().getId() == null) {
            return;
        }
        paiementRepository
            .findFirstByEleveIdAndFactureAndAnnuleFalse(paiement.getEleve().getId(), paiement.getFacture())
            .filter(existant -> idPaiement == null || !idPaiement.equals(existant.getId()))
            .ifPresent(existant -> {
                throw new BadRequestAlertException("Cette facture est deja payee", ENTITY_NAME, "facturepayee");
            });
    }

    public record EleveInfo(Long id, String matricule, String prenom, String nom) {}

    public record AnnulationRequest(String motif) {}

    public record FactureInfo(String code, String libelle, Double montant, boolean payee, Long paiementId, LocalDate datepaiement) {}

    public record FacturesEleve(EleveInfo eleve, List<FactureInfo> factures) {}

    public record RelanceResult(int elevesNotifies, long facturesImpayees) {}
}
