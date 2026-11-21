package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.EmploiDuTemps;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.repository.EmploiDuTempsRepository;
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
 * REST controller for managing {@link com.mamadou.scolaire.domain.EmploiDuTemps}.
 * Les lectures sont ouvertes a tous les profils, les ecritures sont reservees a l'administrateur
 * par la configuration de securite.
 */
@RestController
@RequestMapping("/api/emploi-du-temps")
@Transactional
public class EmploiDuTempsResource {

    private static final Logger LOG = LoggerFactory.getLogger(EmploiDuTempsResource.class);

    private static final String ENTITY_NAME = "emploiDuTemps";

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final EmploiDuTempsRepository emploiDuTempsRepository;

    public EmploiDuTempsResource(EmploiDuTempsRepository emploiDuTempsRepository) {
        this.emploiDuTempsRepository = emploiDuTempsRepository;
    }

    @PostMapping("")
    public ResponseEntity<EmploiDuTempsDTO> createEmploiDuTemps(@Valid @RequestBody EmploiDuTemps emploiDuTemps) throws URISyntaxException {
        LOG.debug("REST request to save EmploiDuTemps : {}", emploiDuTemps);
        if (emploiDuTemps.getId() != null) {
            throw new BadRequestAlertException("A new emploiDuTemps cannot already have an ID", ENTITY_NAME, "idexists");
        }
        emploiDuTemps = emploiDuTempsRepository.save(emploiDuTemps);
        return ResponseEntity.created(new URI("/api/emploi-du-temps/" + emploiDuTemps.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, emploiDuTemps.getId().toString()))
            .body(toDto(emploiDuTemps));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmploiDuTempsDTO> updateEmploiDuTemps(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EmploiDuTemps emploiDuTemps
    ) throws URISyntaxException {
        LOG.debug("REST request to update EmploiDuTemps : {}, {}", id, emploiDuTemps);
        if (emploiDuTemps.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, emploiDuTemps.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!emploiDuTempsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        emploiDuTemps = emploiDuTempsRepository.save(emploiDuTemps);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, emploiDuTemps.getId().toString()))
            .body(toDto(emploiDuTemps));
    }

    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<EmploiDuTempsDTO> partialUpdateEmploiDuTemps(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EmploiDuTemps emploiDuTemps
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update EmploiDuTemps partially : {}, {}", id, emploiDuTemps);
        if (emploiDuTemps.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, emploiDuTemps.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        if (!emploiDuTempsRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        Optional<EmploiDuTempsDTO> result = emploiDuTempsRepository
            .findById(emploiDuTemps.getId())
            .map(existing -> {
                updateIfPresent(existing::setJour, emploiDuTemps.getJour());
                updateIfPresent(existing::setHeureDebut, emploiDuTemps.getHeureDebut());
                updateIfPresent(existing::setHeureFin, emploiDuTemps.getHeureFin());
                updateIfPresent(existing::setSalle, emploiDuTemps.getSalle());
                updateIfPresent(existing::setMatiere, emploiDuTemps.getMatiere());
                updateIfPresent(existing::setClasse, emploiDuTemps.getClasse());
                updateIfPresent(existing::setEnseignant, emploiDuTemps.getEnseignant());
                return existing;
            })
            .map(emploiDuTempsRepository::save)
            .map(this::toDto);
        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, emploiDuTemps.getId().toString())
        );
    }

    @GetMapping("")
    public List<EmploiDuTempsDTO> getAllEmploiDuTemps() {
        LOG.debug("REST request to get all EmploiDuTemps");
        return emploiDuTempsRepository.findAllByOrderByJourAscHeureDebutAsc().stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmploiDuTempsDTO> getEmploiDuTemps(@PathVariable("id") Long id) {
        LOG.debug("REST request to get EmploiDuTemps : {}", id);
        return ResponseUtil.wrapOrNotFound(emploiDuTempsRepository.findById(id).map(this::toDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmploiDuTemps(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete EmploiDuTemps : {}", id);
        EmploiDuTemps entity = emploiDuTempsRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        entity.setArchive(true);
        emploiDuTempsRepository.save(entity);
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
     * Convertit un creneau en DTO avec les libelles de la matiere, de la classe
     * et de l'enseignant, afin que l'interface n'ait pas a recharger ces entites.
     */
    private EmploiDuTempsDTO toDto(EmploiDuTemps emploiDuTemps) {
        Matiere matiere = emploiDuTemps.getMatiere();
        Classe classe = emploiDuTemps.getClasse();
        Enseignant enseignant = emploiDuTemps.getEnseignant();
        return new EmploiDuTempsDTO(
            emploiDuTemps.getId(),
            emploiDuTemps.getJour(),
            emploiDuTemps.getHeureDebut(),
            emploiDuTemps.getHeureFin(),
            emploiDuTemps.getSalle(),
            matiere == null ? null : new MatiereInfo(matiere.getId(), matiere.getNommatiere()),
            classe == null ? null : new ClasseInfo(classe.getId(), classe.getNomclasse()),
            enseignant == null ? null : new EnseignantInfo(enseignant.getId(), enseignant.getPrenom(), enseignant.getNom())
        );
    }

    public record EmploiDuTempsDTO(
        Long id,
        String jour,
        String heureDebut,
        String heureFin,
        String salle,
        MatiereInfo matiere,
        ClasseInfo classe,
        EnseignantInfo enseignant
    ) {}

    public record MatiereInfo(Long id, String nommatiere) {}

    public record ClasseInfo(Long id, String nomclasse) {}

    public record EnseignantInfo(Long id, String prenom, String nom) {}
}
