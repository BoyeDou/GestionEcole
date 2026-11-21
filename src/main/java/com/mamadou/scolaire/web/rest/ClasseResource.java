package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.ClasseMatiere;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.EmploiDuTemps;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Inscription;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EmploiDuTempsRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.InscriptionRepository;
import com.mamadou.scolaire.repository.MatiereRepository;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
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
 * <p>Les reponses exposent un DTO complet (matieres avec leur enseignant, eleves,
 * effectif) afin d'eviter tout chargement paresseux cote serialisation.</p>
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
    private final EnseignantRepository enseignantRepository;
    private final InscriptionRepository inscriptionRepository;
    private final EmploiDuTempsRepository emploiDuTempsRepository;

    public ClasseResource(
        ClasseRepository classeRepository,
        MatiereRepository matiereRepository,
        EnseignantRepository enseignantRepository,
        InscriptionRepository inscriptionRepository,
        EmploiDuTempsRepository emploiDuTempsRepository
    ) {
        this.classeRepository = classeRepository;
        this.matiereRepository = matiereRepository;
        this.enseignantRepository = enseignantRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.emploiDuTempsRepository = emploiDuTempsRepository;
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
        classe.setNomclasse(request.nomclasse());
        classe = classeRepository.save(classe);
        appliquerMatieres(classe, request.matieres());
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

        Classe classe = classeRepository.findOneWithEagerRelationships(id).orElseThrow();
        classe.setNomclasse(request.nomclasse());
        appliquerMatieres(classe, request.matieres());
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
            .findOneWithEagerRelationships(id)
            .map(existingClasse -> {
                if (request.nomclasse() != null) {
                    existingClasse.setNomclasse(request.nomclasse());
                }
                if (request.matieres() != null) {
                    appliquerMatieres(existingClasse, request.matieres());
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
        return classeRepository
            .findAllWithEagerRelationships()
            .stream()
            .filter(classe -> !classe.isArchive())
            .map(this::toDto)
            .toList();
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
        Optional<ClasseDTO> classe = classeRepository.findOneWithEagerRelationships(id).map(this::toDto);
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
        if (!classeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }
        // Archivage en cascade logique : inscriptions et cours conserves.
        for (Inscription inscription : inscriptionRepository.findByClasseId(id)) {
            inscription.setArchive(true);
            inscriptionRepository.save(inscription);
        }
        for (EmploiDuTemps cours : emploiDuTempsRepository.findByClasseIdInOrderByJourAscHeureDebutAsc(List.of(id))) {
            cours.setArchive(true);
            emploiDuTempsRepository.save(cours);
        }
        Classe entity = classeRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
        entity.setArchive(true);
        classeRepository.save(entity);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * Remplace les matieres de la classe et l'enseignant associe a chacune.
     * Les affectations deja presentes sont mises a jour au lieu d'etre recreees,
     * ce qui evite les conflits sur la cle composite (classe, matiere).
     */
    private void appliquerMatieres(Classe classe, List<MatiereSelection> selections) {
        Map<Long, MatiereSelection> demandes = (selections == null ? List.<MatiereSelection>of() : selections).stream()
            .filter(selection -> selection != null && selection.matiereId() != null)
            .collect(Collectors.toMap(MatiereSelection::matiereId, Function.identity(), (a, b) -> a, LinkedHashMap::new));

        Set<Long> idsDemandes = demandes.keySet();

        classe
            .getMatieres()
            .removeIf(affectation -> affectation.getMatiere() == null || !idsDemandes.contains(affectation.getMatiere().getId()));

        List<Matiere> matieres = matiereRepository.findAllById(idsDemandes);
        if (matieres.size() != idsDemandes.size()) {
            throw new BadRequestAlertException("Une matiere selectionnee est introuvable", ENTITY_NAME, "matiereinconnue");
        }
        Map<Long, Matiere> matieresParId = matieres.stream().collect(Collectors.toMap(Matiere::getId, Function.identity()));

        Set<Long> idsEnseignants = demandes
            .values()
            .stream()
            .map(MatiereSelection::enseignantId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, Enseignant> enseignantsParId = enseignantRepository
            .findAllById(idsEnseignants)
            .stream()
            .collect(Collectors.toMap(Enseignant::getId, Function.identity()));
        if (enseignantsParId.size() != idsEnseignants.size()) {
            throw new BadRequestAlertException("Un enseignant selectionne est introuvable", ENTITY_NAME, "enseignantinconnu");
        }

        Map<Long, ClasseMatiere> existantes = classe
            .getMatieres()
            .stream()
            .filter(affectation -> affectation.getMatiere() != null && affectation.getMatiere().getId() != null)
            .collect(Collectors.toMap(affectation -> affectation.getMatiere().getId(), Function.identity()));

        for (MatiereSelection selection : demandes.values()) {
            Matiere matiere = matieresParId.get(selection.matiereId());
            if (matiere == null) {
                throw new BadRequestAlertException("Une matiere selectionnee est introuvable", ENTITY_NAME, "matiereinconnue");
            }
            Enseignant enseignant = selection.enseignantId() == null ? null : enseignantsParId.get(selection.enseignantId());
            ClasseMatiere affectation = existantes.get(matiere.getId());
            if (affectation == null) {
                classe.getMatieres().add(new ClasseMatiere(classe, matiere, enseignant));
            } else {
                affectation.setEnseignant(enseignant);
            }
        }
    }

    private ClasseDTO toDto(Classe classe) {
        List<MatiereInfo> matieres = classe
            .getMatieres()
            .stream()
            .filter(affectation -> affectation.getMatiere() == null || !affectation.getMatiere().isArchive())
            .sorted(
                Comparator.comparing(
                    affectation -> affectation.getMatiere().getNommatiere(),
                    Comparator.nullsLast(String::compareToIgnoreCase)
                )
            )
            .map(this::toMatiereInfo)
            .toList();

        List<EleveInfo> eleves = classe
            .getInscriptions()
            .stream()
            .filter(inscription -> !inscription.isArchive())
            .map(Inscription::getEleve)
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(Eleve::getMatricule, Comparator.nullsLast(String::compareTo)))
            .map(this::toEleveInfo)
            .toList();

        return new ClasseDTO(classe.getId(), classe.getNomclasse(), matieres, eleves, eleves.size());
    }

    private MatiereInfo toMatiereInfo(ClasseMatiere affectation) {
        Matiere matiere = affectation.getMatiere();
        Enseignant enseignant = affectation.getEnseignant();
        Long enseignantId = enseignant == null ? null : enseignant.getId();
        String enseignantNom = enseignant == null ? null : nomComplet(enseignant.getPrenom(), enseignant.getNom());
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

    public record MatiereSelection(Long matiereId, Long enseignantId) {}

    public record EleveInfo(Long id, String matricule, String prenom, String nom, String sexe, String datnaiss) {}

    public record ClasseRequest(Long id, @NotBlank String nomclasse, List<MatiereSelection> matieres) {}
}
