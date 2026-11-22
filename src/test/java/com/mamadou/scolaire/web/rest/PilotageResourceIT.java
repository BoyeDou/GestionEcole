package com.mamadou.scolaire.web.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.repository.EleveRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
class PilotageResourceIT {

    @Autowired
    private MockMvc restPilotageMockMvc;

    @Autowired
    private EleveRepository eleveRepository;

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ADMIN" })
    void getPilotageShouldReturnIndicators() throws Exception {
        eleveRepository.saveAndFlush(new Eleve().matricule("EPILOT001").prenom("Awa").nom("Pilotage").datnaiss(LocalDate.of(2012, 1, 1)));

        restPilotageMockMvc
            .perform(get("/api/pilotage"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.effectif").isNumber())
            .andExpect(jsonPath("$.recettesEncaissees").isNumber())
            .andExpect(jsonPath("$.tauxRecouvrement").isNumber())
            .andExpect(jsonPath("$.effectifsParClasse").isArray())
            .andExpect(jsonPath("$.derniersPaiements").isArray());
    }

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_DIRECTION" })
    void directionCanReadPilotage() throws Exception {
        restPilotageMockMvc.perform(get("/api/pilotage")).andExpect(status().isOk());
    }

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ELEVE" })
    void studentCannotReadPilotage() throws Exception {
        restPilotageMockMvc.perform(get("/api/pilotage")).andExpect(status().isForbidden());
    }
}
