package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.AbsenceRepository;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.InscriptionRepository;
import com.mamadou.scolaire.repository.NoteRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.service.FactureService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Indicateurs de pilotage de l'etablissement pour l'administrateur et la direction.
 */
@RestController
@RequestMapping("/api/pilotage")
@Transactional(readOnly = true)
@PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
public class PilotageResource {

    private static final Logger LOG = LoggerFactory.getLogger(PilotageResource.class);

    private static final double MONTANT_ANNUEL_PAR_ELEVE = FactureService.MONTANT_INSCRIPTION + 9 * FactureService.MONTANT_MENSUALITE;

    private final EleveRepository eleveRepository;
    private final EnseignantRepository enseignantRepository;
    private final ClasseRepository classeRepository;
    private final InscriptionRepository inscriptionRepository;
    private final PaiementRepository paiementRepository;
    private final AbsenceRepository absenceRepository;
    private final NoteRepository noteRepository;

    public PilotageResource(
        EleveRepository eleveRepository,
        EnseignantRepository enseignantRepository,
        ClasseRepository classeRepository,
        InscriptionRepository inscriptionRepository,
        PaiementRepository paiementRepository,
        AbsenceRepository absenceRepository,
        NoteRepository noteRepository
    ) {
        this.eleveRepository = eleveRepository;
        this.enseignantRepository = enseignantRepository;
        this.classeRepository = classeRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.paiementRepository = paiementRepository;
        this.absenceRepository = absenceRepository;
        this.noteRepository = noteRepository;
    }

    @GetMapping("")
    public PilotageDTO getPilotage() {
        long effectif = eleveRepository.countByArchiveFalse();
        long enseignants = enseignantRepository.countByArchiveFalse();
        long classes = classeRepository.countByArchiveFalse();

        double recettesEncaissees = valeur(paiementRepository.sumMontantEncaisse());
        double recettesAnnulees = valeur(paiementRepository.sumMontantAnnule());
        double attendu = effectif * MONTANT_ANNUEL_PAR_ELEVE;
        double impayes = Math.max(0d, attendu - recettesEncaissees);
        double tauxRecouvrement = attendu == 0d ? 100d : Math.min(100d, (recettesEncaissees / attendu) * 100d);

        LocalDate aujourdhui = LocalDate.now();
        LocalDate debutMois = aujourdhui.withDayOfMonth(1);
        LocalDate finMois = aujourdhui.with(TemporalAdjusters.lastDayOfMonth());
        long absencesMois = absenceRepository.countByDateabsenceBetween(debutMois, finMois);
        double paiementsMois = valeur(paiementRepository.sumMontantEncaisseEntre(debutMois, finMois));

        Double moyenne = noteRepository.averageValeur();

        List<ClasseEffectif> effectifs = classeRepository
            .findAllWithEagerRelationships()
            .stream()
            .filter(classe -> !classe.isArchive())
            .map(classe ->
                new ClasseEffectif(
                    classe.getId(),
                    classe.getNomclasse(),
                    inscriptionRepository.countByClasseIdAndArchiveFalse(classe.getId())
                )
            )
            .sorted(Comparator.comparing(ClasseEffectif::nom, Comparator.nullsLast(String::compareToIgnoreCase)))
            .toList();

        List<PaiementRecent> derniersPaiements = paiementRepository
            .findTop5ByOrderByDatepaiementDescIdDesc()
            .stream()
            .map(this::toPaiementRecent)
            .toList();

        List<RecetteMois> recettesParMois = recettesParMois();
        List<AbsenceClasse> absencesParClasse = absenceRepository
            .countAbsencesParClasse()
            .stream()
            .map(row -> new AbsenceClasse(((Number) row[0]).longValue(), (String) row[1], ((Number) row[2]).longValue()))
            .toList();

        LOG.debug("Indicateurs de pilotage calcules : effectif={}, recettes={}", effectif, recettesEncaissees);
        return new PilotageDTO(
            effectif,
            enseignants,
            classes,
            arrondi(recettesEncaissees),
            arrondi(recettesAnnulees),
            arrondi(impayes),
            arrondi(tauxRecouvrement),
            arrondi(paiementsMois),
            absencesMois,
            moyenne == null ? null : arrondi(moyenne),
            effectifs,
            derniersPaiements,
            recettesParMois,
            absencesParClasse
        );
    }

    private List<RecetteMois> recettesParMois() {
        YearMonth courant = YearMonth.now();
        List<RecetteMois> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth mois = courant.minusMonths(i);
            double montant = valeur(paiementRepository.sumMontantEncaisseEntre(mois.atDay(1), mois.atEndOfMonth()));
            result.add(new RecetteMois(mois.toString(), mois.getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH), arrondi(montant)));
        }
        return result;
    }

    private PaiementRecent toPaiementRecent(Paiement paiement) {
        Eleve eleve = paiement.getEleve();
        String nom =
            eleve == null
                ? "Eleve inconnu"
                : ((eleve.getPrenom() == null ? "" : eleve.getPrenom() + " ") + (eleve.getNom() == null ? "" : eleve.getNom())).trim();
        String matricule = eleve == null ? null : eleve.getMatricule();
        return new PaiementRecent(
            paiement.getId(),
            nom,
            matricule,
            paiement.getMontant(),
            paiement.getDatepaiement() == null ? null : paiement.getDatepaiement().toString(),
            paiement.getLibelle(),
            paiement.isAnnule()
        );
    }

    private double valeur(Double value) {
        return value == null ? 0d : value;
    }

    private double arrondi(double value) {
        return Math.round(value * 100d) / 100d;
    }

    public record PilotageDTO(
        long effectif,
        long enseignants,
        long classes,
        double recettesEncaissees,
        double recettesAnnulees,
        double impayes,
        double tauxRecouvrement,
        double paiementsMois,
        long absencesMois,
        Double moyenneGenerale,
        List<ClasseEffectif> effectifsParClasse,
        List<PaiementRecent> derniersPaiements,
        List<RecetteMois> recettesParMois,
        List<AbsenceClasse> absencesParClasse
    ) {}

    public record ClasseEffectif(Long id, String nom, long effectif) {}

    public record RecetteMois(String mois, String libelle, double montant) {}

    public record AbsenceClasse(Long id, String nom, long nombre) {}

    public record PaiementRecent(
        Long id,
        String eleve,
        String matricule,
        Double montant,
        String datepaiement,
        String libelle,
        boolean annule
    ) {}
}
