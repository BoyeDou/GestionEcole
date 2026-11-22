package com.mamadou.scolaire.web.rest;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.ParentRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
class SearchResourceIT {

    @Autowired
    private MockMvc restSearchMockMvc;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private ClasseRepository classeRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ADMIN" })
    void searchShouldReturnMainEntities() throws Exception {
        eleveRepository.saveAndFlush(
            new Eleve().matricule("ESEARCH001").prenom("Awa").nom("SearchEleve").datnaiss(LocalDate.of(2012, 1, 1))
        );
        parentRepository.saveAndFlush(new Parent().prenom("Moussa").nom("SearchParent").telephone("770009901"));
        classeRepository.saveAndFlush(new Classe().nomclasse("SearchClasse"));
        enseignantRepository.saveAndFlush(
            new Enseignant().matricule("ESEARCH02").prenom("Awa").nom("SearchEnseignant").datnaiss(LocalDate.of(1990, 1, 1))
        );

        restSearchMockMvc
            .perform(get("/api/search").param("q", "Search"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.resultats[*].type", hasItems("ELEVE", "PARENT", "CLASSE", "ENSEIGNANT")));
    }

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ELEVE" })
    void studentCannotSearch() throws Exception {
        restSearchMockMvc.perform(get("/api/search").param("q", "Awa")).andExpect(status().isForbidden());
    }
}
