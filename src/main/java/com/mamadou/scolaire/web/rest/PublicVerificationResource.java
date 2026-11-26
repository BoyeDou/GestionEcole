package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import com.mamadou.scolaire.service.VerificationTokenService;
import java.time.Instant;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verification publique des recus et bulletins a partir du QR code.
 *
 * <p>Aucune authentification n'est requise : le jeton signe garantit que le
 * document a bien ete emis par la plateforme.</p>
 */
@RestController
@RequestMapping("/api/public/verification")
@Transactional(readOnly = true)
public class PublicVerificationResource {

    private final VerificationTokenService tokenService;

    private final PaiementRepository paiementRepository;

    private final EleveRepository eleveRepository;

    public PublicVerificationResource(
        VerificationTokenService tokenService,
        PaiementRepository paiementRepository,
        EleveRepository eleveRepository
    ) {
        this.tokenService = tokenService;
        this.paiementRepository = paiementRepository;
        this.eleveRepository = eleveRepository;
    }

    @GetMapping("/{token}")
    public ResponseEntity<VerificationDTO> verifier(@PathVariable("token") String token) {
        Optional<String> contenu = tokenService.verifier(token);
        String valeurJeton = contenu.orElse(null);
        if (valeurJeton == null) {
            return ResponseEntity.notFound().build();
        }
        String[] parties = valeurJeton.split("\\|", -1);
        try {
            if (parties.length == 2 && "RECU".equals(parties[0])) {
                return verifierRecu(Long.valueOf(parties[1]));
            }
            if (parties.length == 4 && "BULLETIN".equals(parties[0])) {
                return verifierBulletin(Long.valueOf(parties[1]), Integer.valueOf(parties[2]), parties[3]);
            }
        } catch (NumberFormatException exception) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.notFound().build();
    }

    private ResponseEntity<VerificationDTO> verifierRecu(Long id) {
        Optional<Paiement> paiement = paiementRepository.findOneWithEagerRelationships(id);
        Paiement valeur = paiement.orElse(null);
        if (valeur == null) {
            return ResponseEntity.notFound().build();
        }
        Eleve eleve = valeur.getEleve();
        boolean annule = valeur.isAnnule();
        return ResponseEntity.ok(
            new VerificationDTO(
                "RECU",
                !annule,
                annule ? "ANNULE" : "VALIDE",
                nomEleve(eleve),
                eleve == null ? null : eleve.getMatricule(),
                valeur.getLibelle(),
                valeur.getMontant(),
                valeur.getDatepaiement() == null ? null : valeur.getDatepaiement().toString(),
                null,
                null,
                annule ? "Ce recu a ete annule." : "Recu authentique emis par Dou School.",
                Instant.now()
            )
        );
    }

    private ResponseEntity<VerificationDTO> verifierBulletin(Long eleveId, Integer semestre, String moyenne) {
        Optional<Eleve> eleve = eleveRepository.findById(eleveId);
        Eleve valeurEleve = eleve.orElse(null);
        if (valeurEleve == null) {
            return ResponseEntity.notFound().build();
        }
        Double valeurMoyenne = moyenne == null || moyenne.isBlank() ? null : Double.valueOf(moyenne);
        return ResponseEntity.ok(
            new VerificationDTO(
                "BULLETIN",
                true,
                "VALIDE",
                nomEleve(valeurEleve),
                valeurEleve.getMatricule(),
                "Bulletin de notes",
                null,
                null,
                semestre,
                valeurMoyenne,
                "Bulletin authentique emis par Dou School.",
                Instant.now()
            )
        );
    }

    private String nomEleve(Eleve eleve) {
        if (eleve == null) {
            return "—";
        }
        String nom = ((eleve.getPrenom() == null ? "" : eleve.getPrenom() + " ") + (eleve.getNom() == null ? "" : eleve.getNom())).trim();
        return nom.isBlank() ? eleve.getMatricule() : nom;
    }

    public record VerificationDTO(
        String type,
        boolean valide,
        String statut,
        String nom,
        String matricule,
        String libelle,
        Double montant,
        String date,
        Integer semestre,
        Double moyenne,
        String message,
        Instant verifieLe
    ) {}
}
