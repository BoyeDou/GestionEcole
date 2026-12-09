package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import com.mamadou.scolaire.security.TenantContext;
import com.mamadou.scolaire.service.AuditService;
import com.mamadou.scolaire.service.VerificationTokenService;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Verification publique des recus et bulletins a partir du QR code.
 *
 * <p>Aucune authentification n'est requise : le jeton signe garantit que le
 * document a bien ete emis par la plateforme.</p>
 *
 * <p>La classe n'est volontairement pas annotee {@code @Transactional} : l'audit
 * ouvre sa propre transaction ({@code REQUIRES_NEW}). Conserver une transaction
 * englobante immobiliserait une connexion pendant que l'audit en demande une
 * seconde, ce qui sature le pool et bloque les requetes concurrentes. Les
 * lectures sont de toute facon chargees avec leurs relations utiles.</p>
 */
@RestController
@RequestMapping("/api/public/verification")
public class PublicVerificationResource {

    private final VerificationTokenService tokenService;

    private final PaiementRepository paiementRepository;

    private final EleveRepository eleveRepository;

    private final AuditService auditService;

    public PublicVerificationResource(
        VerificationTokenService tokenService,
        PaiementRepository paiementRepository,
        EleveRepository eleveRepository,
        AuditService auditService
    ) {
        this.tokenService = tokenService;
        this.paiementRepository = paiementRepository;
        this.eleveRepository = eleveRepository;
        this.auditService = auditService;
    }

    @GetMapping("/{token}")
    public ResponseEntity<VerificationDTO> verifier(@PathVariable("token") String token) {
        Optional<String> contenu = tokenService.verifier(token);
        String valeurJeton = contenu.orElse(null);
        if (valeurJeton == null) {
            auditer("INCONNU", "inconnu", "INVALIDE", token, "signature");
            return ResponseEntity.notFound().build();
        }
        String[] parties = valeurJeton.split("\\|", -1);
        try {
            if (parties.length == 2 && "RECU".equals(parties[0])) {
                return avecTenant(1L, () -> verifierRecu(Long.valueOf(parties[1]), token));
            }
            if (parties.length == 3 && "RECU".equals(parties[0])) {
                return avecTenant(lireTenant(parties[1]), () -> verifierRecu(Long.valueOf(parties[2]), token));
            }
            if (parties.length == 4 && "BULLETIN".equals(parties[0])) {
                return avecTenant(1L, () -> verifierBulletin(Long.valueOf(parties[1]), Integer.valueOf(parties[2]), parties[3], token));
            }
            if (parties.length == 5 && "BULLETIN".equals(parties[0])) {
                return avecTenant(lireTenant(parties[1]), () ->
                    verifierBulletin(Long.valueOf(parties[2]), Integer.valueOf(parties[3]), parties[4], token)
                );
            }
        } catch (NumberFormatException exception) {
            auditer("INCONNU", "inconnu", "INVALIDE", token, "format");
            return ResponseEntity.notFound().build();
        }
        auditer("INCONNU", "inconnu", "INVALIDE", token, "type");
        return ResponseEntity.notFound().build();
    }

    private Long lireTenant(String valeur) {
        long tenant = Long.parseLong(valeur);
        if (tenant <= 0) {
            throw new NumberFormatException("Etablissement invalide");
        }
        return tenant;
    }

    private ResponseEntity<VerificationDTO> avecTenant(Long tenant, Supplier<ResponseEntity<VerificationDTO>> action) {
        TenantContext.set(tenant);
        try {
            return action.get();
        } finally {
            TenantContext.clear();
        }
    }

    private ResponseEntity<VerificationDTO> verifierRecu(Long id, String token) {
        Optional<Paiement> paiement = paiementRepository.findOneWithEagerRelationships(id);
        Paiement valeur = paiement.orElse(null);
        if (valeur == null) {
            auditer("RECU", "paiement." + id, "INTROUVABLE", token, null);
            return ResponseEntity.notFound().build();
        }
        Eleve eleve = valeur.getEleve();
        boolean annule = valeur.isAnnule();
        auditer("RECU", "paiement." + id, annule ? "ANNULE" : "VALIDE", token, null);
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

    private ResponseEntity<VerificationDTO> verifierBulletin(Long eleveId, Integer semestre, String moyenne, String token) {
        Optional<Eleve> eleve = eleveRepository.findById(eleveId);
        Eleve valeurEleve = eleve.orElse(null);
        String reference = "eleve." + eleveId + ".S" + semestre;
        if (valeurEleve == null) {
            auditer("BULLETIN", reference, "INTROUVABLE", token, null);
            return ResponseEntity.notFound().build();
        }
        Double valeurMoyenne = moyenne == null || moyenne.isBlank() ? null : Double.valueOf(moyenne);
        auditer("BULLETIN", reference, "VALIDE", token, null);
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

    private void auditer(String type, String reference, String resultat, String token, String raison) {
        String details = "resultat=" + resultat + "; tokenHash=" + hashToken(token);
        if (raison != null) {
            details += "; raison=" + raison;
        }
        HttpServletRequest request = requeteCourante();
        if (request != null) {
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null && !userAgent.isBlank()) {
                details += "; userAgent=" + tronquer(userAgent, 300);
            }
        }
        auditService.recordAs("public", "QR_VERIFICATION", type, reference, details);
    }

    private HttpServletRequest requeteCourante() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest((token == null ? "" : token).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception exception) {
            return "indisponible";
        }
    }

    private String tronquer(String valeur, int longueur) {
        return valeur.length() <= longueur ? valeur : valeur.substring(0, longueur);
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
