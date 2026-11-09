package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.*;
import com.mamadou.scolaire.repository.*;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.SecurityUtils;
import java.time.LocalDate;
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
    private final com.mamadou.scolaire.repository.UserRepository userRepository;

    public MonEspaceResource(
        EleveRepository eleveRepository,
        EnseignantRepository enseignantRepository,
        NoteRepository noteRepository,
        PaiementRepository paiementRepository,
        ClasseRepository classeRepository,
        EmploiDuTempsRepository emploiDuTempsRepository,
        com.mamadou.scolaire.repository.UserRepository userRepository
    ) {
        this.eleveRepository = eleveRepository;
        this.enseignantRepository = enseignantRepository;
        this.noteRepository = noteRepository;
        this.paiementRepository = paiementRepository;
        this.classeRepository = classeRepository;
        this.emploiDuTempsRepository = emploiDuTempsRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("")
    public MonEspaceDTO getMonEspace() {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
        LOG.debug("REST request to get MonEspace for {}", login);

        List<String> roles = userRepository
            .findOneByLogin(login)
            .map(user -> user.getAuthorities().stream().map(Authority::getName).sorted().collect(Collectors.toList()))
            .orElseGet(List::of);

        boolean isAdmin = roles.contains(AuthoritiesConstants.ADMIN);
        boolean isProf = roles.contains(AuthoritiesConstants.PROFESSEUR);
        boolean isEleve = roles.contains(AuthoritiesConstants.ELEVE);
        boolean isParent = roles.contains(AuthoritiesConstants.PARENT);

        if (isAdmin) {
            List<Eleve> eleves = elevesTries(eleveRepository.findAll());
            List<Classe> classes = classesTriees(classeRepository.findAll());
            List<Note> notes = notesTriees(noteRepository.findAll());
            List<Paiement> paiements = paiementsTries(paiementRepository.findAll());
            List<EmploiDuTemps> cours = emploiDuTempsRepository.findAllByOrderByJourAscHeureDebutAsc();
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
                eleveRepository.count(),
                enseignantRepository.count(),
                classeRepository.count(),
                noteRepository.count(),
                paiementRepository.count()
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
                (long) eleves.size(),
                null,
                (long) classes.size(),
                (long) notes.size(),
                null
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
                null,
                null,
                (long) classes.size(),
                (long) notes.size(),
                null
            );
        }

        if (isParent) {
            List<Eleve> enfants = elevesTries(eleveRepository.findByParentLogin(login));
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
                (long) enfants.size(),
                null,
                (long) classes.size(),
                (long) notes.size(),
                (long) paiements.size()
            );
        }

        return empty(login, roles);
    }

    /**
     * Saisie d'une note par un professeur (ou par un administrateur).
     * Le professeur ne peut noter qu'un eleve inscrit dans l'une de ses classes.
     */
    @PostMapping("/notes")
    @PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.PROFESSEUR + "')")
    @ResponseStatus(HttpStatus.CREATED)
    public NoteInfo createNote(@RequestBody NoteRequest request) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
        Eleve eleve = eleveRepository
            .findById(request.eleveId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Eleve introuvable"));
        if (request.valeur() == null || request.valeur() < 0 || request.valeur() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note doit etre comprise entre 0 et 20");
        }

        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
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

        Note note = new Note();
        note.setValeur(request.valeur());
        note.setTypenote(request.typenote() == null || request.typenote().isBlank() ? "Devoir" : request.typenote());
        note.setDatenote(request.datenote() == null ? LocalDate.now() : request.datenote());
        note.setSemestre(request.semestre() == null ? 1 : request.semestre());
        note.setEleve(eleve);
        note = noteRepository.save(note);
        LOG.debug("Note {} creee pour l'eleve {}", note.getId(), eleve.getId());
        return toNoteInfo(note);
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
        Long totalEleves,
        Long totalEnseignants,
        Long totalClasses,
        Long totalNotes,
        Long totalPaiements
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
            paiements.stream().map(this::toPaiementInfo).toList(),
            cours.stream().map(this::toCoursInfo).toList(),
            classesDetail(classes, eleves, cours),
            paiementsParEleve(eleves, paiements),
            bulletins(eleves, notes),
            totalEleves,
            totalEnseignants,
            totalClasses,
            totalNotes,
            totalPaiements
        );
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
            null,
            null,
            null,
            null,
            null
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
                    .sorted(Comparator.comparing(Matiere::getNommatiere, Comparator.nullsLast(String::compareToIgnoreCase)))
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
            if (paiement.getEleve() != null && paiement.getEleve().getId() != null) {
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
     * Genere le bulletin de chaque eleve : toutes ses notes regroupees par semestre,
     * avec la moyenne de chaque semestre et la moyenne generale.
     */
    private List<BulletinInfo> bulletins(Collection<Eleve> eleves, List<Note> notes) {
        Map<Long, List<Note>> notesParEleve = new HashMap<>();
        for (Note note : notes) {
            if (note.getEleve() != null && note.getEleve().getId() != null) {
                notesParEleve.computeIfAbsent(note.getEleve().getId(), key -> new ArrayList<>()).add(note);
            }
        }
        return eleves
            .stream()
            .map(eleve -> {
                List<Note> liste = notesParEleve.getOrDefault(eleve.getId(), List.of());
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
                        Double moyenne = moyenne(entree.getValue());
                        return new BulletinSemestre(
                            entree.getKey(),
                            entree.getValue().stream().map(this::toNoteInfo).toList(),
                            moyenne,
                            appreciation(moyenne)
                        );
                    })
                    .toList();
                Double moyenneGenerale = moyenne(liste);
                return new BulletinInfo(toEleveInfo(eleve), semestres, moyenneGenerale, liste.size());
            })
            .toList();
    }

    private Double moyenne(Collection<Note> notes) {
        if (notes == null || notes.isEmpty()) {
            return null;
        }
        double total = 0;
        int nombre = 0;
        for (Note note : notes) {
            if (note.getValeur() != null) {
                total += note.getValeur();
                nombre++;
            }
        }
        if (nombre == 0) {
            return null;
        }
        return Math.round((total / nombre) * 100.0) / 100.0;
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
                Classe classe = inscription.getClasse();
                if (classe != null && classe.getId() != null) {
                    classes.putIfAbsent(classe.getId(), classe);
                }
            }
        }
        return new ArrayList<>(classes.values());
    }

    private List<Classe> classesOfEnseignant(Enseignant enseignant) {
        Map<Long, Classe> classes = new LinkedHashMap<>();
        if (enseignant.getMatieres() != null) {
            for (Matiere matiere : enseignant.getMatieres()) {
                if (matiere.getClasses() != null) {
                    for (Classe classe : matiere.getClasses()) {
                        if (classe.getId() != null) {
                            classes.putIfAbsent(classe.getId(), classe);
                        }
                    }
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
        return eleves.stream().sorted(Comparator.comparing(Eleve::getMatricule, Comparator.nullsLast(String::compareTo))).toList();
    }

    private List<Classe> classesTriees(Collection<Classe> classes) {
        return classes
            .stream()
            .sorted(Comparator.comparing(Classe::getNomclasse, Comparator.nullsLast(String::compareToIgnoreCase)))
            .toList();
    }

    private List<Note> notesTriees(Collection<Note> notes) {
        return notes
            .stream()
            .sorted(Comparator.comparing(Note::getDatenote, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder())))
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

    private MatiereInfo toMatiereInfo(Matiere matiere) {
        return new MatiereInfo(
            matiere.getId(),
            matiere.getNommatiere(),
            matiere.getCoefficient(),
            matiere.getEnseignant() == null ? null : nomEnseignant(matiere.getEnseignant())
        );
    }

    private ClasseInfo toClasseInfo(Classe classe) {
        return new ClasseInfo(
            classe.getId(),
            classe.getNomclasse(),
            classe.getInscriptions() == null ? 0 : classe.getInscriptions().size()
        );
    }

    private NoteInfo toNoteInfo(Note note) {
        Eleve eleve = note.getEleve();
        return new NoteInfo(
            note.getId(),
            note.getValeur(),
            note.getTypenote(),
            note.getDatenote() == null ? null : note.getDatenote().toString(),
            note.getSemestre(),
            eleve == null ? null : eleve.getId(),
            eleve == null ? null : eleve.getMatricule()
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
        List<ClasseDetail> classesDetail,
        List<PaiementEleve> paiementsParEleve,
        List<BulletinInfo> bulletins,
        Long totalEleves,
        Long totalEnseignants,
        Long totalClasses,
        Long totalNotes,
        Long totalPaiements
    ) {}

    public record EleveInfo(Long id, String matricule, String prenom, String nom, String sexe, String datnaiss, String adresse) {}

    public record EnseignantInfo(Long id, String matricule, String prenom, String nom, String specialite, String cin, String datnaiss) {}

    public record MatiereInfo(Long id, String nommatiere, Integer coefficient, String enseignant) {}

    public record ClasseInfo(Long id, String nomclasse, Integer effectif) {}

    public record NoteInfo(Long id, Double valeur, String typenote, String datenote, Integer semestre, Long eleveId, String matricule) {}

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

    public record ClasseDetail(
        Long id,
        String nomclasse,
        List<MatiereInfo> matieres,
        List<EleveInfo> eleves,
        Integer effectif,
        List<CoursInfo> cours
    ) {}

    public record PaiementEleve(EleveInfo eleve, List<PaiementInfo> paiements, Double total) {}

    public record BulletinSemestre(Integer semestre, List<NoteInfo> notes, Double moyenne, String appreciation) {}

    public record BulletinInfo(EleveInfo eleve, List<BulletinSemestre> semestres, Double moyenne, Integer nombreNotes) {}

    public record NoteRequest(Long eleveId, Double valeur, String typenote, LocalDate datenote, Integer semestre) {}
}
