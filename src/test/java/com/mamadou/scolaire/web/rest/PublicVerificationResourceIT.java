package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.AuditEvent;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.AuditEventRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import com.mamadou.scolaire.service.VerificationTokenService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class PublicVerificationResourceIT {

    @Autowired
    private MockMvc restMockMvc;

    @Autowired
    private VerificationTokenService tokenService;

    @Autowired
    private PaiementRepository paiementRepository;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Test
    void devraitVerifierUnRecuSansAuthentification() throws Exception {
        Paiement paiement = creerPaiement(false);
        String token = tokenService.token("RECU|" + paiement.getId());

        restMockMvc
            .perform(get("/api/public/verification/" + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("RECU"))
            .andExpect(jsonPath("$.valide").value(true))
            .andExpect(jsonPath("$.statut").value("VALIDE"))
            .andExpect(jsonPath("$.montant").value(1000.0));

        Page<AuditEvent> evenements = auditEventRepository.search("public", "QR_VERIFICATION", "RECU", PageRequest.of(0, 20));
        assertThat(evenements.getContent()).anyMatch(
            evenement -> evenement.getDetails().contains("resultat=VALIDE") && evenement.getDetails().contains("tokenHash=")
        );
    }

    @Test
    void devraitSignalerUnRecuAnnule() throws Exception {
        Paiement paiement = creerPaiement(true);
        String token = tokenService.token("RECU|" + paiement.getId());

        restMockMvc
            .perform(get("/api/public/verification/" + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valide").value(false))
            .andExpect(jsonPath("$.statut").value("ANNULE"));
    }

    @Test
    void devraitVerifierUnBulletin() throws Exception {
        Optional<Eleve> eleve = eleveRepository.findAll().stream().findFirst();
        Eleve valeurEleve = eleve.orElse(null);
        if (valeurEleve == null) {
            return;
        }
        String token = tokenService.token("BULLETIN|" + valeurEleve.getId() + "|1|12.5");

        restMockMvc
            .perform(get("/api/public/verification/" + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("BULLETIN"))
            .andExpect(jsonPath("$.semestre").value(1))
            .andExpect(jsonPath("$.moyenne").value(12.5))
            .andExpect(jsonPath("$.matricule").value(valeurEleve.getMatricule()));
    }

    @Test
    void devraitRefuserUnJetonInvalide() throws Exception {
        restMockMvc.perform(get("/api/public/verification/jeton.invalide")).andExpect(status().isNotFound());

        Page<AuditEvent> evenements = auditEventRepository.search("public", "QR_VERIFICATION", "INCONNU", PageRequest.of(0, 20));
        assertThat(evenements.getContent()).anyMatch(evenement -> evenement.getDetails().contains("resultat=INVALIDE"));
    }

    private Paiement creerPaiement(boolean annule) {
        Paiement paiement = new Paiement();
        paiement.setMontant(1000.0);
        paiement.setDatepaiement(LocalDate.now());
        paiement.setLibelle("Verification QR");
        paiement.setModepaiement("Espèces");
        paiement.setAnnule(annule);
        eleveRepository.findAll().stream().findFirst().ifPresent(paiement::setEleve);
        return paiementRepository.saveAndFlush(paiement);
    }
}
