package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.domain.Paiement;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.repository.PaiementRepository;
import com.mamadou.scolaire.service.VerificationTokenService;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifie qu'un QR code d'une autre ecole est resolu dans le bon tenant.
 */
@IntegrationTest
@AutoConfigureMockMvc
class MultiTenantQrIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private PaiementRepository paiementRepository;

    @Autowired
    private VerificationTokenService verificationTokenService;

    @AfterEach
    void nettoyerContexte() {
        TenantContext.clear();
    }

    @Test
    void verifie_un_recu_dune_autre_ecole() throws Exception {
        Etablissement ecole = new Etablissement();
        ecole.setCode("QR-" + UUID.randomUUID().toString().substring(0, 8));
        ecole.setNom("Ecole QR");
        ecole.setActif(true);
        ecole = etablissementRepository.saveAndFlush(ecole);

        TenantContext.set(ecole.getId());
        Eleve eleve = new Eleve();
        eleve.setMatricule("QR-" + UUID.randomUUID().toString().substring(0, 8));
        eleve.setPrenom("Qr");
        eleve.setNom("Eleve");
        eleve.setDatnaiss(LocalDate.of(2012, 3, 4));
        eleve = eleveRepository.saveAndFlush(eleve);

        Paiement paiement = new Paiement();
        paiement.setMontant(15000.0);
        paiement.setDatepaiement(LocalDate.now());
        paiement.setLibelle("Validation QR multi-ecole");
        paiement.setEleve(eleve);
        paiement = paiementRepository.saveAndFlush(paiement);
        assertThat(paiement.getEtablissementId()).isEqualTo(ecole.getId());
        assertThat(paiementRepository.findById(paiement.getId())).isPresent();
        TenantContext.clear();

        String token = verificationTokenService.token("RECU|" + ecole.getId() + "|" + paiement.getId());
        assertThat(verificationTokenService.verifier(token)).contains("RECU|" + ecole.getId() + "|" + paiement.getId());
        TenantContext.set(ecole.getId());
        assertThat(paiementRepository.findOneWithEagerRelationships(paiement.getId())).isPresent();
        TenantContext.clear();

        mockMvc
            .perform(get("/api/public/verification/" + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("RECU"))
            .andExpect(jsonPath("$.statut").value("VALIDE"))
            .andExpect(jsonPath("$.nom").value("Qr Eleve"))
            .andExpect(jsonPath("$.montant").value(15000.0));
    }
}
