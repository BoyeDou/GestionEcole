package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Calcul et envoi des relances pour les factures impayees.
 */
@Service
public class RelanceService {

    private final EleveRepository eleveRepository;
    private final PaiementRepository paiementRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public RelanceService(
        EleveRepository eleveRepository,
        PaiementRepository paiementRepository,
        NotificationService notificationService,
        AuditService auditService
    ) {
        this.eleveRepository = eleveRepository;
        this.paiementRepository = paiementRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional
    public RelanceResult relancerImpayes() {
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
        return new RelanceResult(elevesNotifies, facturesImpayees);
    }

    public record RelanceResult(int elevesNotifies, long facturesImpayees) {}
}
