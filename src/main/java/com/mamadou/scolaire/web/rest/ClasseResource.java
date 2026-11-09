package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Inscription;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.MatiereRepository;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.Classe}.
 *
 * <p>Les reponses exposent un DTO complet (matieres, eleves, effectif) afin d'eviter
 * tout chargement paresseux cote serialisation.</p>
 */
@RestController
@RequestMapping("/api/classes")
@Transactional
public class ClasseResource {

    private static final Logger LOG = LoggerFactory.getLogger(ClasseResource.class);

    private static final String ENTITY_NAME = "classe";

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final ClasseRepository classeRepository;
    private final MatiereRepository matiereRepository;

    public ClasseResource(ClasseRepository classeRepository, MatiereRepository matiereRepository) {
        this.classeRepository = classeRepository;
        this.matiereRepository = matiereRepository;
    }

    /**
     * {@code POST  /classes} : Create a new classe.
     *
     * @param request the classe to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new classe.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ClasseDTO> createClasse(@Valid @RequestBody ClasseRequest request) throws URISyntaxException {
        LOG.debug("REST request to save Classe : {}", request);
        if (request.id() != null) {
            throw new BadRequestAlertException("A new classe cannot already have an ID", ENTITY_NAME, "idexists");
        }
        Classe classe = new Classe();
        appliquer(classe, request);
        classe = classeRepository.save(classe);
        return ResponseEntity.created(new URI("/api/classes/" + classe.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, classe.getId().toString()))
            .body(toDto(classe));
    }

    /**
     * {@code PUT  /classes/:id} : Updates an existing classe.
     *
     * @param id the id of the classe to save.
     * @param request the classe to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated classe.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClasseDTO> updateClasse(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ClasseRequest request
    ) throws URISyntaxException {
        LOG.debug("REST request to update Classe : {}, {}", id, request);
        if (!classeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Classe classe = classeRepository.findById(id).orElseThrow();
        appliquer(classe, request);
        classe = classeRepository.save(classe);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, classe.getId().toString()))
            .body(toDto(classe));
    }

    /**
     * {@code PATCH  /classes/:id} : Partial updates given fields of an existing classe.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ClasseDTO> partialUpdateClasse(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody ClasseRequest request
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Classe partially : {}, {}", id, request);
        if (!classeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ClasseDTO> result = classeRepository
            .findById(id)
            .map(existingClasse -> {
                if (request.nomclasse() != null) {
                    existingClasse.setNomclasse(request.nomclasse());
                }
                if (request.matiereIds() != null) {
                    existingClasse.setMatieres(resoudreMatieres(request.matiereIds()));
                }
                return classeRepository.save(existingClasse);
            })
            .map(this::toDto);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, String.valueOf(id))
        );
    }

    /**
     * {@code GET  /classes} : get all the Classes.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Classes in body.
     */
    @GetMapping("")
    public List<ClasseDTO> getAllClasses() {
        LOG.debug("REST request to get all Classes");
        return classeRepository.findAll().stream().map(this::toDto).toList();
    }

    /**
     * {@code GET  /classes/:id} : get the "id" classe.
     *
     * @param id the id of the classe to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the classe, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClasseDTO> getClasse(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Classe : {}", id);
        Optional<ClasseDTO> classe = classeRepository.findById(id).map(this::toDto);
        return ResponseUtil.wrapOrNotFound(classe);
    }

    /**
     * {@code DELETE  /classes/:id} : delete the "id" classe.
     *
     * @param id the id of the classe to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClasse(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Classe : {}", id);
        classeRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private void appliquer(Classe classe, ClasseRequest request) {
        classe.setNomclasse(request.nomclasse());
        classe.setMatieres(resoudreMatieres(request.matiereIds()));
    }

    private Set<Matiere> resoudreMatieres(List<Long> matiereIds) {
        if (matiereIds == null || matiereIds.isEmpty()) {
            return new HashSet<>();
        }
        List<Long> ids = matiereIds.stream().filter(Objects::nonNull).distinct().toList();
        List<Matiere> matieres = matiereRepository.findAllById(ids);
        if (matieres.size() != ids.size()) {
            throw new BadRequestAlertException("Une matiere selectionnee est introuvable", ENTITY_NAME, "matiereinconnue");
        }
        return new HashSet<>(matieres);
    }

    private ClasseDTO toDto(Classe classe) {
        List<MatiereInfo> matieres = classe
            .getMatieres()
            .stream()
            .sorted(Comparator.comparing(Matiere::getNommatiere, Comparator.nullsLast(String::compareToIgnoreCase)))
            .map(this::toMatiereInfo)
            .toList();

        List<EleveInfo> eleves = classe
            .getInscriptions()
            .stream()
            .map(Inscription::getEleve)
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(Eleve::getMatricule, Comparator.nullsLast(String::compareTo)))
            .map(this::toEleveInfo)
            .toList();

        return new ClasseDTO(classe.getId(), classe.getNomclasse(), matieres, eleves, eleves.size());
    }

    private MatiereInfo toMatiereInfo(Matiere matiere) {
        Long enseignantId = matiere.getEnseignant() == null ? null : matiere.getEnseignant().getId();
        String enseignantNom = null;
        if (matiere.getEnseignant() != null) {
            enseignantNom = (nomComplet(matiere.getEnseignant().getPrenom(), matiere.getEnseignant().getNom()));
        }
        return new MatiereInfo(matiere.getId(), matiere.getNommatiere(), matiere.getCoefficient(), enseignantId, enseignantNom);
    }

    private EleveInfo toEleveInfo(Eleve eleve) {
        return new EleveInfo(
            eleve.getId(),
            eleve.getMatricule(),
            eleve.getPrenom(),
            eleve.getNom(),
            eleve.getSexe(),
            eleve.getDatnaiss() == null ? null : eleve.getDatnaiss().toString()
        );
    }

    private String nomComplet(String prenom, String nom) {
        String complet = ((prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom)).trim();
        return complet.isEmpty() ? null : complet;
    }

    public record ClasseDTO(Long id, String nomclasse, List<MatiereInfo> matieres, List<EleveInfo> eleves, Integer effectif) {}

    public record MatiereInfo(Long id, String nommatiere, Integer coefficient, Long enseignantId, String enseignantNom) {}

    public record EleveInfo(Long id, String matricule, String prenom, String nom, String sexe, String datnaiss) {}

    public record ClasseRequest(Long id, @NotBlank String nomclasse, List<Long> matiereIds) {}
}
