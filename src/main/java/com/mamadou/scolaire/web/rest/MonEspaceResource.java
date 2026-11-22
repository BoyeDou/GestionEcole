package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.*;
import com.mamadou.scolaire.repository.*;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.service.NotificationService;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * API dediee a l'espace personnel de chaque profil :
 * administrateur, professeur, eleve et parent.
 *
 * <p>Les donnees sont filtrees cote serveur selon le compte connecte : un eleve ne voit que
 * ses notes, un parent que celles de ses enfants, un professeur que ses classes.</p>
 *
 * <p>L'emploi du temps est organise par classe, les paiements par eleve et un bulletin
 * (notes regroupees + moyenne) est genere pour chaque eleve.</p>
 */
@RestController
@RequestMapping("/api/mon-espace")
@Transactional
@PreAuthorize(
    "hasAnyAuthority('" +
        AuthoritiesConstants.ADMIN +
        "','" +
        AuthoritiesConstants.DIRECTION +
        "','" +
        AuthoritiesConstants.PROFESSEUR +
        "','" +
        AuthoritiesConstants.ELEVE +
        "','" +
        AuthoritiesConstants.PARENT +
        "')"
)
public class MonEspaceResource {

    private static final Logger LOG = LoggerFactory.getLogger(MonEspaceResource.class);

    private final EleveRepository eleveRepository;
    private final EnseignantRepository enseignantRepository;
    private final NoteRepository noteRepository;
    private final PaiementRepository paiementRepository;
    private final ClasseRepository classeRepository;
    private final EmploiDuTempsRepository emploiDuTempsRepository;
    private final AbsenceRepository absenceRepository;
    private final BulletinRepository bulletinRepository;
    private final com.mamadou.scolaire.repository.UserRepository userRepository;
    private final com.mamadou.scolaire.repository.MatiereRepository matiereRepository;
    private final BulletinPublicationRepository bulletinPublicationRepository;

    private final NotificationService notificationService;

    public MonEspaceResource(
        EleveRepository eleveRepository,
        EnseignantRepository enseignantRepository,
        NoteRepository noteRepository,
        PaiementRepository paiementRepository,
        ClasseRepository classeRepository,
        EmploiDuTempsRepository emploiDuTempsRepository,
        AbsenceRepository absenceRepository,
        BulletinRepository bulletinRepository,
        com.mamadou.scolaire.repository.UserRepository userRepository,
        com.mamadou.scolaire.repository.MatiereRepository matiereRepository,
        BulletinPublicationRepository bulletinPublicationRepository,
        NotificationService notificationService
    ) {
        this.eleveRepository = eleveRepository;
        this.enseignantRepository = enseignantRepository;
        this.noteRepository = noteRepository;
        this.paiementRepository = paiementRepository;
        this.classeRepository = classeRepository;
        this.emploiDuTempsRepository = emploiDuTempsRepository;
        this.absenceRepository = absenceRepository;
        this.bulletinRepository = bulletinRepository;
        this.userRepository = userRepository;
        this.matiereRepository = matiereRepository;
        this.bulletinPublicationRepository = bulletinPublicationRepository;
        this.notificationService = notificationService;
    }

    @GetMapping("")
    public MonEspaceDTO getMonEspace() {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
        LOG.debug("REST request to get MonEspace for {}", login);

        List<String> roles = userRepository
            .findOneByLogin(login)
            .map(user -> user.getAuthorities().stream().map(Authority::getName).sorted().collect(Collectors.toList()))
            .orElseGet(List::of);

        boolean isAdmin = roles.contains(AuthoritiesConstants.ADMIN) || roles.contains(AuthoritiesConstants.DIRECTION);
        boolean isProf = roles.contains(AuthoritiesConstants.PROFESSEUR);
        boolean isEleve = roles.contains(AuthoritiesConstants.ELEVE);
        boolean isParent = roles.contains(AuthoritiesConstants.PARENT);

        List<PublicationSemestre> publications = publications();
        Set<Integer> semestresPublies = publications
            .stream()
            .filter(PublicationSemestre::publie)
            .map(PublicationSemestre::semestre)
            .collect(Collectors.toSet());

        if (isAdmin) {
            List<Eleve> eleves = elevesTries(eleveRepository.findAll());
            List<Classe> classes = classesTriees(classeRepository.findAll());
            List<Note> notes = notesTriees(noteRepository.findAll());
            List<Paiement> paiements = paiementsTries(paiementRepository.findAll());
            List<EmploiDuTemps> cours = emploiDuTempsRepository.findAllByOrderByJourAscHeureDebutAsc();
            List<Absence> absences = absencesTriees(absenceRepository.findAllWithEagerRelationships());
            return build(
                login,
                roles,
                null,
                List.of(),
                null,
                classes,
                eleves,
                notes,
                paiements,
                cours,
                absences,
                bulletins(eleves, notes, classes, absences),
                eleveRepository.count(),
                enseignantRepository.count(),
                classeRepository.count(),
                noteRepository.count(),
                paiements
                    .stream()
                    .filter(p -> !p.isAnnule())
                    .count(),
                publications
            );
        }

        if (isProf) {
            Enseignant enseignant = enseignantRepository.findFirstByUserLogin(login).orElse(null);
            if (enseignant == null) {
                return empty(login, roles);
            }
            List<Classe> classes = classesTriees(classesOfEnseignant(enseignant));
            Set<Long> classeIds = classes.stream().map(Classe::getId).filter(Objects::nonNull).collect(Collectors.toSet());
            List<Eleve> eleves = elevesOfClasses(classeIds);
            List<Note> notes = eleves.isEmpty() ? List.of() : notesTriees(noteRepository.findByEleveIdInOrderByDatenoteDesc(ids(eleves)));
            List<EmploiDuTemps> cours = classeIds.isEmpty()
                ? List.of()
                : emploiDuTempsRepository.findByClasseIdInOrderByJourAscHeureDebutAsc(classeIds);
            List<Absence> absences = eleves.isEmpty()
                ? List.of()
                : absencesTriees(absenceRepository.findByEleveIdInOrderByDateabsenceDesc(ids(eleves)));
            return build(
                login,
                roles,
                null,
                List.of(),
                toEnseignantInfo(enseignant),
                classes,
                eleves,
                notes,
                List.of(),
                cours,
                absences,
                List.of(),
                (long) eleves.size(),
                null,
                (long) classes.size(),
                (long) notes.size(),
                null,
                publications
            );
        }

        if (isEleve) {
            Eleve eleve = eleveRepository.findFirstByUserLogin(login).orElse(null);
            if (eleve == null) {
                return empty(login, roles);
            }
            List<Classe> classes = classesTriees(classesOfEleve(eleve));
            Set<Long> classeIds = classes.stream().map(Classe::getId).filter(Objects::nonNull).collect(Collectors.toSet());
            List<Note> notes = notesTriees(noteRepository.findByEleveIdOrderByDatenoteDesc(eleve.getId()));
            List<EmploiDuTemps> cours = classeIds.isEmpty()
                ? List.of()
                : emploiDuTempsRepository.findByClasseIdInOrderByJourAscHeureDebutAsc(classeIds);
            List<Absence> absences =
                eleve.getId() == null
                    ? List.of()
                    : absencesTriees(absenceRepository.findByEleveIdInOrderByDateabsenceDesc(List.of(eleve.getId())));
            return build(
                login,
                roles,
                toEleveInfo(eleve),
                List.of(),
                null,
                classes,
                List.of(eleve),
                notes,
                List.of(),
                cours,
                absences,
                filtrerBulletinsPublies(bulletins(List.of(eleve), notes, classes, absences), semestresPublies),
                null,
                null,
                (long) classes.size(),
                (long) notes.size(),
                null,
                publications
            );
        }

        if (isParent) {
            List<Eleve> enfants = elevesTries(enfantsDuParent(login));
            Set<Long> eleveIds = ids(enfants);
            List<Note> notes = eleveIds.isEmpty() ? List.of() : notesTriees(noteRepository.findByEleveIdInOrderByDatenoteDesc(eleveIds));
            List<Paiement> paiements = eleveIds.isEmpty()
                ? List.of()
                : paiementsTries(paiementRepository.findByEleveIdInOrderByDatepaiementDesc(eleveIds));
            Set<Long> classeIds = new HashSet<>();
            List<Classe> classes = new ArrayList<>();
            for (Eleve enfant : enfants) {
                for (Classe classe : classesOfEleve(enfant)) {
                    if (classe.getId() != null && classeIds.add(classe.getId())) {
                        classes.add(classe);
                    }
                }
            }
            classes = classesTriees(classes);
            List<EmploiDuTemps> cours = classeIds.isEmpty()
                ? List.of()
                : emploiDuTempsRepository.findByClasseIdInOrderByJourAscHeureDebutAsc(classeIds);
            List<Absence> absences = eleveIds.isEmpty()
                ? List.of()
                : absencesTriees(absenceRepository.findByEleveIdInOrderByDateabsenceDesc(eleveIds));
            return build(
                login,
                roles,
                null,
                enfants.stream().map(this::toEleveInfo).toList(),
                null,
                classes,
                enfants,
                notes,
                paiements,
                cours,
                absences,
                filtrerBulletinsPublies(bulletins(enfants, notes, classes, absences), semestresPublies),
                (long) enfants.size(),
                null,
                (long) classes.size(),
                (long) notes.size(),
                (long) paiements.size(),
                publications
            );
        }

        return empty(login, roles);
    }

    /**
     * Saisie d'une note par un professeur (ou par un administrateur).
     * Le professeur ne peut noter qu'un eleve de ses classes, dans une matiere
     * qui lui est affectee et qui correspond a sa specialite.
     */
    @PostMapping("/notes")
    @PreAuthorize(
        "hasAnyAuthority('" +
            AuthoritiesConstants.ADMIN +
            "','" +
            AuthoritiesConstants.DIRECTION +
            "','" +
            AuthoritiesConstants.PROFESSEUR +
            "')"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public NoteInfo createNote(@RequestBody NoteRequest request) {
        return enregistrerNote(request);
    }

    /**
     * Saisie groupee des trois notes d'un eleve (devoir 1, devoir 2, composition).
     */
    @PostMapping("/notes/bulk")
    @PreAuthorize(
        "hasAnyAuthority('" +
            AuthoritiesConstants.ADMIN +
            "','" +
            AuthoritiesConstants.DIRECTION +
            "','" +
            AuthoritiesConstants.PROFESSEUR +
            "')"
    )
    public List<NoteInfo> saveNotes(@RequestBody List<NoteRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }
        return requests.stream().map(this::enregistrerNote).toList();
    }

    private NoteInfo enregistrerNote(NoteRequest request) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
        Eleve eleve = eleveRepository
            .findById(request.eleveId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Eleve introuvable"));
        if (request.valeur() == null || request.valeur() < 0 || request.valeur() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note doit etre comprise entre 0 et 20");
        }

        Matiere matiere = null;
        if (request.matiereId() != null) {
            matiere = matiereRepository
                .findById(request.matiereId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Matiere introuvable"));
        }

        if (
            !SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN) &&
            !SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.DIRECTION)
        ) {
            Enseignant enseignant = enseignantRepository
                .findFirstByUserLogin(login)
                .orElseThrow(() -> new AccessDeniedException("Aucun profil enseignant associe a ce compte"));
            List<Classe> classesEleve = classesOfEleve(eleve);
            Set<Long> classeIds = classesOfEnseignant(enseignant).stream().map(Classe::getId).collect(Collectors.toSet());
            boolean autorise = classesEleve.stream().anyMatch(classe -> classeIds.contains(classe.getId()));
            if (!autorise) {
                throw new AccessDeniedException("Cet eleve n'appartient pas a vos classes");
            }
            if (matiere == null) {
                throw new AccessDeniedException("La matiere est obligatoire pour saisir une note");
            }
            Matiere matiereNote = matiere;
            boolean matiereDansClasse = classesEleve
                .stream()
                .flatMap(classe -> classe.getMatieres().stream())
                .anyMatch(
                    affectation -> affectation.getMatiere() != null && Objects.equals(affectation.getMatiere().getId(), matiereNote.getId())
                );
            if (!matiereDansClasse || !specialiteCorrespond(enseignant.getSpecialite(), matiere.getNommatiere())) {
                throw new AccessDeniedException("Vous ne pouvez saisir des notes que dans vos classes et votre matiere de specialite");
            }
        }

        Note note;
        if (request.id() != null) {
            note = noteRepository
                .findById(request.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Note introuvable"));
            if (note.getEleve() == null || !Objects.equals(note.getEleve().getId(), eleve.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note ne correspond pas a cet eleve");
            }
        } else {
            note = new Note();
            note.setEleve(eleve);
            note.setMatiere(matiere);
        }
        note.setValeur(request.valeur());
        note.setTypenote(normaliserTypeNote(request.typenote()));
        note.setDatenote(request.datenote() == null ? LocalDate.now() : request.datenote());
        note.setSemestre(request.semestre() == null ? 1 : request.semestre());
        if (matiere != null) {
            note.setMatiere(matiere);
        }
        note = noteRepository.save(note);
        LOG.debug("Note {} enregistree pour l'eleve {}", note.getId(), eleve.getId());
        return toNoteInfo(note);
    }

    /**
     * Saisie d'une absence par un professeur (ou par un administrateur).
     * Le professeur ne peut enregistrer une absence que pour un eleve de ses classes.
     */
    @PostMapping("/absences")
    @PreAuthorize(
        "hasAnyAuthority('" +
            AuthoritiesConstants.ADMIN +
            "','" +
            AuthoritiesConstants.DIRECTION +
            "','" +
            AuthoritiesConstants.PROFESSEUR +
            "')"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public AbsenceInfo createAbsence(@RequestBody AbsenceRequest request) {
        if (request.eleveId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'eleve est obligatoire");
        }
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
        Eleve eleve = eleveRepository
            .findById(request.eleveId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Eleve introuvable"));
        verifierEleveAutorise(login, eleve);

        Integer nbrheures = request.nbrheures();
        if (nbrheures != null && (nbrheures < 1 || nbrheures > 12)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nombre d'heures doit etre compris entre 1 et 12");
        }

        Absence absence = new Absence();
        absence.setDateabsence(request.dateabsence() == null ? LocalDate.now() : request.dateabsence());
        absence.setMotif(request.motif());
        absence.setNbrheures(nbrheures);
        absence.setEleve(eleve);
        absence = absenceRepository.save(absence);
        String message =
            "Une absence a ete enregistree le " +
            absence.getDateabsence() +
            (absence.getMotif() == null || absence.getMotif().isBlank() ? "." : " (" + absence.getMotif() + ").");
        notificationService.notifierEleveEtParent(eleve, "Absence enregistree", message, "ABSENCE", "/mon-espace");
        LOG.debug("Absence {} creee pour l'eleve {}", absence.getId(), eleve.getId());
        return toAbsenceInfo(absence);
    }

    /**
     * Permet a un eleve ou a son parent de justifier une absence.
     */
    @PutMapping("/absences/{id}/justifier")
    @PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ELEVE + "','" + AuthoritiesConstants.PARENT + "')")
    public AbsenceInfo justifierAbsence(@PathVariable("id") Long id, @RequestBody JustificationRequest request) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
        Absence absence = absenceRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Absence introuvable"));
        Eleve eleve = absence.getEleve();
        if (eleve == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Absence sans eleve");
        }
        boolean autorise =
            login.equalsIgnoreCase(eleve.getUserLogin()) ||
            login.equalsIgnoreCase(eleve.getParentLogin()) ||
            (eleve.getParent() != null && login.equalsIgnoreCase(eleve.getParent().getTelephone()));
        if (!autorise) {
            throw new AccessDeniedException("Cette absence ne concerne pas votre compte");
        }
        if (request == null || request.motif() == null || request.motif().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le motif de justification est obligatoire");
        }
        absence.setJustifiee(true);
        absence.setMotifJustification(request.motif().trim());
        absence.setDateJustification(LocalDateTime.now());
        absence.setJustifieePar(login);
        absenceRepository.save(absence);
        notificationService.notifierEleveEtParent(
            eleve,
            "Absence justifiee",
            "L'absence du " + absence.getDateabsence() + " a ete justifiee.",
            "ABSENCE",
            "/mon-espace"
        );
        return toAbsenceInfo(absence);
    }

    /**
     * Archive une absence saisie par erreur. Un professeur ne peut archiver
     * que les absences des eleves de ses classes.
     */
    @DeleteMapping("/absences/{id}")
    @PreAuthorize(
        "hasAnyAuthority('" +
            AuthoritiesConstants.ADMIN +
            "','" +
            AuthoritiesConstants.DIRECTION +
            "','" +
            AuthoritiesConstants.PROFESSEUR +
            "')"
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAbsence(@PathVariable("id") Long id) {
        Absence absence = absenceRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Absence introuvable"));
        if (absence.getEleve() != null) {
            String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
            verifierEleveAutorise(login, absence.getEleve());
        }
        absence.setArchive(true);
        absenceRepository.save(absence);
    }

    /**
     * Verifie que l'utilisateur connecte peut agir sur cet eleve : l'administrateur
     * partout, le professeur uniquement dans ses classes.
     */
    private void verifierEleveAutorise(String login, Eleve eleve) {
        if (
            SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN) ||
            SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.DIRECTION)
        ) {
            return;
        }
        Enseignant enseignant = enseignantRepository
            .findFirstByUserLogin(login)
            .orElseThrow(() -> new AccessDeniedException("Aucun profil enseignant associe a ce compte"));
        Set<Long> classeIds = classesOfEnseignant(enseignant).stream().map(Classe::getId).collect(Collectors.toSet());
        boolean autorise = classesOfEleve(eleve)
            .stream()
            .anyMatch(classe -> classeIds.contains(classe.getId()));
        if (!autorise) {
            throw new AccessDeniedException("Cet eleve n'appartient pas a vos classes");
        }
    }

    private MonEspaceDTO build(
        String login,
        List<String> roles,
        EleveInfo eleve,
        List<EleveInfo> enfants,
        EnseignantInfo enseignant,
        List<Classe> classes,
        Collection<Eleve> eleves,
        List<Note> notes,
        List<Paiement> paiements,
        List<EmploiDuTemps> cours,
        List<Absence> absences,
        List<BulletinInfo> bulletins,
        Long totalEleves,
        Long totalEnseignants,
        Long totalClasses,
        Long totalNotes,
        Long totalPaiements,
        List<PublicationSemestre> publications
    ) {
        return new MonEspaceDTO(
            login,
            roles,
            eleve,
            enfants,
            enseignant,
            classes.stream().map(this::toClasseInfo).toList(),
            eleves.stream().map(this::toEleveInfo).toList(),
            notes.stream().map(this::toNoteInfo).toList(),
            paiements
                .stream()
                .filter(p -> !p.isAnnule())
                .map(this::toPaiementInfo)
                .toList(),
            cours.stream().map(this::toCoursInfo).toList(),
            absences.stream().map(this::toAbsenceInfo).toList(),
            classesDetail(classes, eleves, cours),
            paiementsParEleve(eleves, paiements),
            bulletins,
            totalEleves,
            totalEnseignants,
            totalClasses,
            totalNotes,
            totalPaiements,
            publications
        );
    }

    /**
     * Retourne les statuts de publication des deux semestres, en creant les lignes
     * manquantes si necessaire.
     */
    private List<PublicationSemestre> publications() {
        Map<Integer, BulletinPublication> parSemestre = new HashMap<>();
        for (BulletinPublication publication : bulletinPublicationRepository.findAllByOrderBySemestreAsc()) {
            parSemestre.put(publication.getSemestre(), publication);
        }
        List<PublicationSemestre> result = new ArrayList<>();
        for (int semestre = 1; semestre <= 2; semestre++) {
            BulletinPublication publication = parSemestre.get(semestre);
            if (publication == null) {
                publication = new BulletinPublication();
                publication.setSemestre(semestre);
                publication.setPublie(false);
                publication = bulletinPublicationRepository.save(publication);
            }
            result.add(
                new PublicationSemestre(
                    semestre,
                    Boolean.TRUE.equals(publication.getPublie()),
                    publication.getDatePublication() == null ? null : publication.getDatePublication().toString()
                )
            );
        }
        return result;
    }

    /**
     * Ne conserve que les semestres publies pour un eleve ou un parent.
     * Si aucun semestre n'est publie, le bulletin est vide et le frontend affiche
     * le message "Bulletin pas encore disponible".
     */
    private List<BulletinInfo> filtrerBulletinsPublies(List<BulletinInfo> bulletins, Set<Integer> semestresPublies) {
        return bulletins
            .stream()
            .map(bulletin -> {
                List<BulletinSemestre> semestres = bulletin
                    .semestres()
                    .stream()
                    .filter(semestre -> semestre.semestre() != null && semestresPublies.contains(semestre.semestre()))
                    .toList();
                if (semestres.isEmpty()) {
                    return new BulletinInfo(bulletin.eleve(), List.of(), null, bulletin.nombreNotes(), null, bulletin.nombreAbsences());
                }
                int nombreNotes = semestres
                    .stream()
                    .mapToInt(semestre -> semestre.notes().size())
                    .sum();
                Integer rang = semestres.size() == bulletin.semestres().size() ? bulletin.rang() : null;
                return new BulletinInfo(
                    bulletin.eleve(),
                    semestres,
                    moyenneGenerale(semestres),
                    nombreNotes,
                    rang,
                    bulletin.nombreAbsences()
                );
            })
            .toList();
    }

    /**
     * Retourne les enfants rattaches au parent connecte.
     * Le numero de telephone sert de login : on cherche d'abord par la relation
     * {@code Eleve.parent}, puis on retombe sur l'ancien champ {@code parentLogin}
     * pour les eleves crees avant l'introduction de l'entite Parent.
     */
    private List<Eleve> enfantsDuParent(String login) {
        List<Eleve> enfants = eleveRepository.findByParentTelephone(login);
        if (enfants.isEmpty()) {
            enfants = eleveRepository.findByParentLogin(login);
        }
        return enfants;
    }

    private MonEspaceDTO empty(String login, List<String> roles) {
        return build(
            login,
            roles,
            null,
            List.of(),
            null,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            null,
            null,
            null,
            null,
            null,
            publications()
        );
    }

    /**
     * Regroupe l'emploi du temps par classe : chaque classe expose ses creneaux et ses eleves.
     */
    private List<ClasseDetail> classesDetail(List<Classe> classes, Collection<Eleve> eleves, List<EmploiDuTemps> cours) {
        Map<Long, List<Eleve>> elevesParClasse = new HashMap<>();
        for (Eleve eleve : eleves) {
            for (Classe classe : classesOfEleve(eleve)) {
                if (classe.getId() != null) {
                    elevesParClasse.computeIfAbsent(classe.getId(), key -> new ArrayList<>()).add(eleve);
                }
            }
        }

        Map<Long, List<CoursInfo>> coursParClasse = new HashMap<>();
        for (EmploiDuTemps creneau : cours) {
            if (creneau.getClasse() != null && creneau.getClasse().getId() != null) {
                coursParClasse.computeIfAbsent(creneau.getClasse().getId(), key -> new ArrayList<>()).add(toCoursInfo(creneau));
            }
        }

        return classes
            .stream()
            .map(classe -> {
                List<EleveInfo> elevesClasse = elevesParClasse
                    .getOrDefault(classe.getId(), List.of())
                    .stream()
                    .sorted(Comparator.comparing(Eleve::getMatricule, Comparator.nullsLast(String::compareTo)))
                    .map(this::toEleveInfo)
                    .toList();
                List<MatiereInfo> matieresClasse = classe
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
                return new ClasseDetail(
                    classe.getId(),
                    classe.getNomclasse(),
                    matieresClasse,
                    elevesClasse,
                    elevesClasse.size(),
                    coursParClasse.getOrDefault(classe.getId(), List.of())
                );
            })
            .toList();
    }

    /**
     * Regroupe les paiements par eleve : chaque eleve expose ses paiements et le total verse.
     */
    private List<PaiementEleve> paiementsParEleve(Collection<Eleve> eleves, List<Paiement> paiements) {
        Map<Long, List<Paiement>> paiementsParEleve = new HashMap<>();
        for (Paiement paiement : paiements) {
            if (!paiement.isAnnule() && paiement.getEleve() != null && paiement.getEleve().getId() != null) {
                paiementsParEleve.computeIfAbsent(paiement.getEleve().getId(), key -> new ArrayList<>()).add(paiement);
            }
        }
        return eleves
            .stream()
            .map(eleve -> {
                List<PaiementInfo> liste = paiementsParEleve
                    .getOrDefault(eleve.getId(), List.of())
                    .stream()
                    .map(this::toPaiementInfo)
                    .toList();
                double total = liste
                    .stream()
                    .mapToDouble(paiement -> paiement.montant() == null ? 0 : paiement.montant())
                    .sum();
                return new PaiementEleve(toEleveInfo(eleve), liste, total);
            })
            .toList();
    }

    /**
     * Genere le bulletin de chaque eleve.
     *
     * <p>Moyenne d'une matiere = (moyenne des devoirs + note de composition) / 2.
     * Moyenne du semestre = somme(moyenne matiere * coefficient) / somme(coefficients).
     * Seuls les types Devoir et Composition sont pris en compte.</p>
     */
    private List<BulletinInfo> bulletins(Collection<Eleve> eleves, List<Note> notes, List<Classe> classes, Collection<Absence> absences) {
        // Nombre d'absences enregistrees pour chaque eleve.
        Map<Long, Integer> absencesParEleve = new HashMap<>();
        for (Absence absence : absences) {
            if (absence.getEleve() != null && absence.getEleve().getId() != null) {
                absencesParEleve.merge(absence.getEleve().getId(), 1, Integer::sum);
            }
        }

        // Appreciations personnalisees enregistrees par l'administrateur, par eleve et semestre.
        Map<String, String> appreciationsEnregistrees = new HashMap<>();
        for (Bulletin bulletin : bulletinRepository.findAll()) {
            if (
                bulletin.getEleve() != null &&
                bulletin.getEleve().getId() != null &&
                bulletin.getSemestre() != null &&
                bulletin.getAppreciation() != null &&
                !bulletin.getAppreciation().isBlank()
            ) {
                appreciationsEnregistrees.put(cleBulletin(bulletin.getEleve().getId(), bulletin.getSemestre()), bulletin.getAppreciation());
            }
        }

        Map<Long, List<Note>> notesParEleve = new HashMap<>();
        for (Note note : notes) {
            if (note.getEleve() != null && note.getEleve().getId() != null) {
                notesParEleve.computeIfAbsent(note.getEleve().getId(), key -> new ArrayList<>()).add(note);
            }
        }
        List<BulletinInfo> result = new ArrayList<>();
        Map<Long, Eleve> elevesParId = new HashMap<>();
        for (Eleve eleve : eleves) {
            if (eleve.getId() != null) {
                elevesParId.put(eleve.getId(), eleve);
            }
            List<Note> liste = notesParEleve
                .getOrDefault(eleve.getId(), List.of())
                .stream()
                .filter(note -> estNoteDevoir(note) || estNoteComposition(note))
                .toList();
            Map<Long, Matiere> matieresEleve = matieresOfEleve(eleve);
            Map<Integer, List<Note>> notesParSemestre = new LinkedHashMap<>();
            liste
                .stream()
                .sorted(Comparator.comparing(Note::getSemestre, Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(note ->
                    notesParSemestre
                        .computeIfAbsent(note.getSemestre() == null ? 1 : note.getSemestre(), key -> new ArrayList<>())
                        .add(note)
                );
            List<BulletinSemestre> semestres = notesParSemestre
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entree -> {
                    List<BulletinMatiere> matieres = calculerMoyennesMatieres(entree.getValue(), matieresEleve);
                    Double moyenne = moyenneSemestre(matieres);
                    String appreciationPerso = appreciationsEnregistrees.get(cleBulletin(eleve.getId(), entree.getKey()));
                    return new BulletinSemestre(
                        entree.getKey(),
                        entree.getValue().stream().map(this::toNoteInfo).toList(),
                        moyenne,
                        appreciationPerso == null || appreciationPerso.isBlank() ? appreciation(moyenne) : appreciationPerso,
                        matieres
                    );
                })
                .toList();
            Double moyenneGenerale = moyenneGenerale(semestres);
            result.add(
                new BulletinInfo(
                    toEleveInfo(eleve),
                    semestres,
                    moyenneGenerale,
                    liste.size(),
                    null,
                    absencesParEleve.getOrDefault(eleve.getId(), 0)
                )
            );
        }

        // Rang de chaque eleve dans sa classe, calcule sur la moyenne generale.
        Map<Long, Integer> rangs = new HashMap<>();
        for (Classe classe : classes) {
            List<BulletinInfo> bulletinsClasse = result
                .stream()
                .filter(bulletin -> bulletin.moyenne() != null)
                .filter(bulletin -> {
                    Eleve eleve = elevesParId.get(bulletin.eleve().id());
                    return (
                        eleve != null &&
                        classesOfEleve(eleve)
                            .stream()
                            .anyMatch(c -> Objects.equals(c.getId(), classe.getId()))
                    );
                })
                .sorted(Comparator.comparing(BulletinInfo::moyenne).reversed())
                .toList();
            int position = 0;
            int rang = 0;
            Double moyennePrecedente = null;
            for (BulletinInfo bulletin : bulletinsClasse) {
                position++;
                if (moyennePrecedente == null || Double.compare(moyennePrecedente, bulletin.moyenne()) != 0) {
                    rang = position;
                    moyennePrecedente = bulletin.moyenne();
                }
                rangs.putIfAbsent(bulletin.eleve().id(), rang);
            }
        }

        return result
            .stream()
            .map(bulletin ->
                new BulletinInfo(
                    bulletin.eleve(),
                    bulletin.semestres(),
                    bulletin.moyenne(),
                    bulletin.nombreNotes(),
                    rangs.get(bulletin.eleve().id()),
                    bulletin.nombreAbsences()
                )
            )
            .toList();
    }

    private Map<Long, Matiere> matieresOfEleve(Eleve eleve) {
        Map<Long, Matiere> matieres = new LinkedHashMap<>();
        for (Classe classe : classesOfEleve(eleve)) {
            for (ClasseMatiere affectation : classe.getMatieres()) {
                Matiere matiere = affectation.getMatiere();
                if (matiere != null && matiere.getId() != null) {
                    matieres.putIfAbsent(matiere.getId(), matiere);
                }
            }
        }
        return matieres;
    }

    private List<BulletinMatiere> calculerMoyennesMatieres(List<Note> notes, Map<Long, Matiere> matieresEleve) {
        Map<Long, List<Note>> notesParMatiere = new LinkedHashMap<>();
        for (Note note : notes) {
            if (note.getMatiere() != null && note.getMatiere().getId() != null) {
                notesParMatiere.computeIfAbsent(note.getMatiere().getId(), key -> new ArrayList<>()).add(note);
            }
        }
        return notesParMatiere
            .entrySet()
            .stream()
            .map(entree -> {
                Matiere matiere = entree.getValue().get(0).getMatiere();
                Matiere matiereClasse = matieresEleve.get(matiere.getId());
                Integer coefficient = coefficient(matiereClasse, matiere);
                Double moyenneDevoir = moyenneValeurs(
                    entree.getValue().stream().filter(this::estNoteDevoir).map(Note::getValeur).filter(Objects::nonNull).toList()
                );
                Double moyenneComposition = moyenneValeurs(
                    entree.getValue().stream().filter(this::estNoteComposition).map(Note::getValeur).filter(Objects::nonNull).toList()
                );
                Double moyenne = moyenneMatiere(moyenneDevoir, moyenneComposition);
                long nombreDevoirs = entree.getValue().stream().filter(this::estNoteDevoir).count();
                return new BulletinMatiere(
                    matiere.getId(),
                    matiere.getNommatiere(),
                    coefficient,
                    moyenneDevoir,
                    moyenneComposition,
                    moyenne,
                    (int) nombreDevoirs
                );
            })
            .sorted(Comparator.comparing(BulletinMatiere::nommatiere, Comparator.nullsLast(String::compareToIgnoreCase)))
            .toList();
    }

    private Integer coefficient(Matiere matiereClasse, Matiere matiere) {
        if (matiereClasse != null && matiereClasse.getCoefficient() != null && matiereClasse.getCoefficient() > 0) {
            return matiereClasse.getCoefficient();
        }
        if (matiere.getCoefficient() != null && matiere.getCoefficient() > 0) {
            return matiere.getCoefficient();
        }
        return 1;
    }

    private Double moyenneMatiere(Double moyenneDevoir, Double moyenneComposition) {
        if (moyenneDevoir != null && moyenneComposition != null) {
            return arrondir((moyenneDevoir + moyenneComposition) / 2);
        }
        if (moyenneDevoir != null) {
            return moyenneDevoir;
        }
        return moyenneComposition;
    }

    private Double moyenneSemestre(List<BulletinMatiere> matieres) {
        double total = 0;
        int totalCoefficients = 0;
        for (BulletinMatiere matiere : matieres) {
            if (matiere.moyenne() != null && matiere.coefficient() != null && matiere.coefficient() > 0) {
                total += matiere.moyenne() * matiere.coefficient();
                totalCoefficients += matiere.coefficient();
            }
        }
        if (totalCoefficients == 0) {
            return null;
        }
        return arrondir(total / totalCoefficients);
    }

    private Double moyenneGenerale(List<BulletinSemestre> semestres) {
        List<Double> moyennes = semestres.stream().map(BulletinSemestre::moyenne).filter(Objects::nonNull).toList();
        return moyenneValeurs(moyennes);
    }

    private Double moyenneValeurs(Collection<Double> valeurs) {
        if (valeurs == null || valeurs.isEmpty()) {
            return null;
        }
        double total = 0;
        int nombre = 0;
        for (Double valeur : valeurs) {
            if (valeur != null) {
                total += valeur;
                nombre++;
            }
        }
        if (nombre == 0) {
            return null;
        }
        return arrondir(total / nombre);
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }

    private boolean estNoteDevoir(Note note) {
        return note != null && "Devoir".equalsIgnoreCase(note.getTypenote());
    }

    private boolean estNoteComposition(Note note) {
        return note != null && "Composition".equalsIgnoreCase(note.getTypenote());
    }

    private String normaliserTypeNote(String typenote) {
        if (typenote != null && "Composition".equalsIgnoreCase(typenote.trim())) {
            return "Composition";
        }
        return "Devoir";
    }

    /**
     * Compare la specialite de l'enseignant et le nom de la matiere sans tenir
     * compte de la casse, des accents ni des espaces superflus.
     */
    private boolean specialiteCorrespond(String specialite, String nomMatiere) {
        String specialiteNormalisee = normaliserSpecialite(specialite);
        String matiereNormalisee = normaliserSpecialite(nomMatiere);
        return !specialiteNormalisee.isEmpty() && specialiteNormalisee.equals(matiereNormalisee);
    }

    private String normaliserSpecialite(String valeur) {
        if (valeur == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT).trim();
    }

    private String cleBulletin(Long eleveId, Integer semestre) {
        return eleveId + ":" + semestre;
    }

    /**
     * Appreciation renvoyee sous forme de code traduisible cote interface.
     */
    private String appreciation(Double moyenne) {
        if (moyenne == null) {
            return null;
        }
        if (moyenne >= 16) {
            return "EXCELLENT";
        }
        if (moyenne >= 14) {
            return "TRES_BIEN";
        }
        if (moyenne >= 12) {
            return "BIEN";
        }
        if (moyenne >= 10) {
            return "ASSEZ_BIEN";
        }
        return "INSUFFISANT";
    }

    private List<Classe> classesOfEleve(Eleve eleve) {
        Map<Long, Classe> classes = new LinkedHashMap<>();
        if (eleve.getInscriptions() != null) {
            for (Inscription inscription : eleve.getInscriptions()) {
                if (inscription.isArchive()) {
                    continue;
                }
                Classe classe = inscription.getClasse();
                if (classe != null && classe.getId() != null && !classe.isArchive()) {
                    classes.putIfAbsent(classe.getId(), classe);
                }
            }
        }
        return new ArrayList<>(classes.values());
    }

    private List<Classe> classesOfEnseignant(Enseignant enseignant) {
        Map<Long, Classe> classes = new LinkedHashMap<>();
        if (enseignant.getAffectations() != null) {
            for (ClasseMatiere affectation : enseignant.getAffectations()) {
                Classe classe = affectation.getClasse();
                if (
                    classe != null &&
                    classe.getId() != null &&
                    !classe.isArchive() &&
                    (affectation.getMatiere() == null || !affectation.getMatiere().isArchive())
                ) {
                    classes.putIfAbsent(classe.getId(), classe);
                }
            }
        }
        return new ArrayList<>(classes.values());
    }

    private List<Eleve> elevesOfClasses(Set<Long> classeIds) {
        if (classeIds.isEmpty()) {
            return List.of();
        }
        List<Eleve> result = new ArrayList<>();
        for (Eleve eleve : eleveRepository.findAll()) {
            boolean match = classesOfEleve(eleve)
                .stream()
                .anyMatch(classe -> classeIds.contains(classe.getId()));
            if (match) {
                result.add(eleve);
            }
        }
        result.sort(Comparator.comparing(Eleve::getMatricule, Comparator.nullsLast(String::compareTo)));
        return result;
    }

    private List<Eleve> elevesTries(Collection<Eleve> eleves) {
        return eleves
            .stream()
            .filter(eleve -> !eleve.isArchive())
            .sorted(Comparator.comparing(Eleve::getMatricule, Comparator.nullsLast(String::compareTo)))
            .toList();
    }

    private List<Classe> classesTriees(Collection<Classe> classes) {
        return classes
            .stream()
            .filter(classe -> !classe.isArchive())
            .sorted(Comparator.comparing(Classe::getNomclasse, Comparator.nullsLast(String::compareToIgnoreCase)))
            .toList();
    }

    private List<Note> notesTriees(Collection<Note> notes) {
        return notes
            .stream()
            .sorted(Comparator.comparing(Note::getDatenote, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())))
            .toList();
    }

    private List<Absence> absencesTriees(Collection<Absence> absences) {
        return absences
            .stream()
            .sorted(Comparator.comparing(Absence::getDateabsence, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())))
            .toList();
    }

    private List<Paiement> paiementsTries(Collection<Paiement> paiements) {
        return paiements
            .stream()
            .sorted(Comparator.comparing(Paiement::getDatepaiement, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())))
            .toList();
    }

    private Set<Long> ids(Collection<Eleve> eleves) {
        return eleves.stream().map(Eleve::getId).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private EleveInfo toEleveInfo(Eleve eleve) {
        return new EleveInfo(
            eleve.getId(),
            eleve.getMatricule(),
            eleve.getPrenom(),
            eleve.getNom(),
            eleve.getSexe(),
            eleve.getDatnaiss() == null ? null : eleve.getDatnaiss().toString(),
            eleve.getAdresse()
        );
    }

    private EnseignantInfo toEnseignantInfo(Enseignant enseignant) {
        return new EnseignantInfo(
            enseignant.getId(),
            enseignant.getMatricule(),
            enseignant.getPrenom(),
            enseignant.getNom(),
            enseignant.getSpecialite(),
            enseignant.getCin(),
            enseignant.getDatnaiss() == null ? null : enseignant.getDatnaiss().toString()
        );
    }

    private MatiereInfo toMatiereInfo(ClasseMatiere affectation) {
        Matiere matiere = affectation.getMatiere();
        return new MatiereInfo(
            matiere.getId(),
            matiere.getNommatiere(),
            matiere.getCoefficient(),
            affectation.getEnseignant() == null ? null : nomEnseignant(affectation.getEnseignant())
        );
    }

    private ClasseInfo toClasseInfo(Classe classe) {
        int effectif = (int) (classe.getInscriptions() == null
            ? 0
            : classe
                  .getInscriptions()
                  .stream()
                  .filter(inscription -> !inscription.isArchive())
                  .count());
        return new ClasseInfo(classe.getId(), classe.getNomclasse(), effectif);
    }

    private NoteInfo toNoteInfo(Note note) {
        Eleve eleve = note.getEleve();
        Matiere matiere = note.getMatiere();
        return new NoteInfo(
            note.getId(),
            note.getValeur(),
            note.getTypenote(),
            note.getDatenote() == null ? null : note.getDatenote().toString(),
            note.getSemestre(),
            eleve == null ? null : eleve.getId(),
            eleve == null ? null : eleve.getMatricule(),
            matiere == null ? null : matiere.getId(),
            matiere == null ? null : matiere.getNommatiere()
        );
    }

    private PaiementInfo toPaiementInfo(Paiement paiement) {
        Eleve eleve = paiement.getEleve();
        return new PaiementInfo(
            paiement.getId(),
            paiement.getMontant(),
            paiement.getDatepaiement() == null ? null : paiement.getDatepaiement().toString(),
            paiement.getModepaiement(),
            paiement.getLibelle(),
            eleve == null ? null : eleve.getId(),
            eleve == null ? null : eleve.getMatricule()
        );
    }

    private AbsenceInfo toAbsenceInfo(Absence absence) {
        Eleve eleve = absence.getEleve();
        return new AbsenceInfo(
            absence.getId(),
            eleve == null ? null : eleve.getId(),
            eleve == null ? null : eleve.getMatricule(),
            eleve == null ? null : nomEleve(eleve),
            absence.getDateabsence() == null ? null : absence.getDateabsence().toString(),
            absence.getMotif(),
            absence.getNbrheures(),
            absence.isJustifiee(),
            absence.getMotifJustification(),
            absence.getDateJustification() == null ? null : absence.getDateJustification().toString(),
            absence.getJustifieePar()
        );
    }

    private String nomEleve(Eleve eleve) {
        String prenom = eleve.getPrenom() == null ? "" : eleve.getPrenom();
        String nom = eleve.getNom() == null ? "" : eleve.getNom();
        return (prenom + " " + nom).trim();
    }

    private CoursInfo toCoursInfo(EmploiDuTemps cours) {
        return new CoursInfo(
            cours.getId(),
            cours.getJour(),
            cours.getHeureDebut(),
            cours.getHeureFin(),
            cours.getSalle(),
            cours.getMatiere() == null ? null : cours.getMatiere().getNommatiere(),
            cours.getClasse() == null ? null : cours.getClasse().getNomclasse(),
            cours.getEnseignant() == null ? null : nomEnseignant(cours.getEnseignant())
        );
    }

    private String nomEnseignant(Enseignant enseignant) {
        String prenom = enseignant.getPrenom() == null ? "" : enseignant.getPrenom();
        String nom = enseignant.getNom() == null ? "" : enseignant.getNom();
        String complet = (prenom + " " + nom).trim();
        return complet.isEmpty() ? enseignant.getUserLogin() : complet;
    }

    public record MonEspaceDTO(
        String login,
        List<String> roles,
        EleveInfo eleve,
        List<EleveInfo> enfants,
        EnseignantInfo enseignant,
        List<ClasseInfo> classes,
        List<EleveInfo> eleves,
        List<NoteInfo> notes,
        List<PaiementInfo> paiements,
        List<CoursInfo> emploiDuTemps,
        List<AbsenceInfo> absences,
        List<ClasseDetail> classesDetail,
        List<PaiementEleve> paiementsParEleve,
        List<BulletinInfo> bulletins,
        Long totalEleves,
        Long totalEnseignants,
        Long totalClasses,
        Long totalNotes,
        Long totalPaiements,
        List<PublicationSemestre> publications
    ) {}

    public record PublicationSemestre(Integer semestre, boolean publie, String datePublication) {}

    public record EleveInfo(Long id, String matricule, String prenom, String nom, String sexe, String datnaiss, String adresse) {}

    public record EnseignantInfo(Long id, String matricule, String prenom, String nom, String specialite, String cin, String datnaiss) {}

    public record MatiereInfo(Long id, String nommatiere, Integer coefficient, String enseignant) {}

    public record ClasseInfo(Long id, String nomclasse, Integer effectif) {}

    public record NoteInfo(
        Long id,
        Double valeur,
        String typenote,
        String datenote,
        Integer semestre,
        Long eleveId,
        String matricule,
        Long matiereId,
        String matiere
    ) {}

    public record PaiementInfo(
        Long id,
        Double montant,
        String datepaiement,
        String modepaiement,
        String libelle,
        Long eleveId,
        String matricule
    ) {}

    public record CoursInfo(
        Long id,
        String jour,
        String heureDebut,
        String heureFin,
        String salle,
        String matiere,
        String classe,
        String enseignant
    ) {}

    public record AbsenceInfo(
        Long id,
        Long eleveId,
        String matricule,
        String eleve,
        String dateabsence,
        String motif,
        Integer nbrheures,
        boolean justifiee,
        String motifJustification,
        String dateJustification,
        String justifieePar
    ) {}

    public record ClasseDetail(
        Long id,
        String nomclasse,
        List<MatiereInfo> matieres,
        List<EleveInfo> eleves,
        Integer effectif,
        List<CoursInfo> cours
    ) {}

    public record PaiementEleve(EleveInfo eleve, List<PaiementInfo> paiements, Double total) {}

    public record BulletinMatiere(
        Long matiereId,
        String nommatiere,
        Integer coefficient,
        Double moyenneDevoir,
        Double moyenneComposition,
        Double moyenne,
        Integer nombreDevoirs
    ) {}

    public record BulletinSemestre(
        Integer semestre,
        List<NoteInfo> notes,
        Double moyenne,
        String appreciation,
        List<BulletinMatiere> matieres
    ) {}

    public record BulletinInfo(
        EleveInfo eleve,
        List<BulletinSemestre> semestres,
        Double moyenne,
        Integer nombreNotes,
        Integer rang,
        Integer nombreAbsences
    ) {}

    public record NoteRequest(
        Long id,
        Long eleveId,
        Double valeur,
        String typenote,
        LocalDate datenote,
        Integer semestre,
        Long matiereId
    ) {}

    public record AbsenceRequest(Long eleveId, LocalDate dateabsence, String motif, Integer nbrheures) {}

    public record JustificationRequest(String motif) {}
}
