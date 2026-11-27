package com.mamadou.scolaire.web.rest;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Inscription;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.InscriptionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class AnnonceResourceIT {

    @Autowired
    private MockMvc restMockMvc;

    @Autowired
    private ObjectMapper om;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private ClasseRepository classeRepository;

    @Test
    void devraitAfficherUneAnnoncePourTous() throws Exception {
        creerAnnonce("Annonce pour tous", List.of(), List.of());

        restMockMvc
            .perform(get("/api/annonces").with(eleve()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titre", hasItem("Annonce pour tous")));
    }

    @Test
    void devraitCiblerUnRole() throws Exception {
        creerAnnonce("Annonce professeurs", List.of("ROLE_PROFESSEUR"), List.of());

        restMockMvc
            .perform(get("/api/annonces").with(eleve()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titre", not(hasItem("Annonce professeurs"))));

        restMockMvc
            .perform(get("/api/annonces").with(professeur()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titre", hasItem("Annonce professeurs")));
    }

    @Test
    void devraitCiblerUneClasse() throws Exception {
        List<Long> classes = inscriptionRepository.findCurrentClasseIdsByEleveLogin("eleve");
        if (classes.isEmpty()) {
            Eleve eleve = eleveRepository
                .findFirstByUserLogin("eleve")
                .orElseGet(() -> {
                    Eleve nouveau = new Eleve();
                    nouveau.setMatricule("TEST-ANNONCE-" + System.nanoTime());
                    nouveau.setPrenom("Eleve");
                    nouveau.setNom("Test");
                    nouveau.setSexe("M");
                    nouveau.setDatnaiss(LocalDate.of(2015, 1, 1));
                    nouveau.setUserLogin("eleve");
                    return eleveRepository.saveAndFlush(nouveau);
                });
            Classe classe = classeRepository
                .findAll()
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    Classe nouvelle = new Classe();
                    nouvelle.setNomclasse("Classe test annonce");
                    return classeRepository.saveAndFlush(nouvelle);
                });
            Inscription inscription = new Inscription();
            inscription.setEleve(eleve);
            inscription.setClasse(classe);
            inscription.setDateinscription(LocalDate.now());
            inscription.setAnneeScolaire("2026-2027");
            inscriptionRepository.saveAndFlush(inscription);
            classes = List.of(classe.getId());
        }

        creerAnnonce("Annonce classe", List.of(), List.of(classes.get(0)));

        restMockMvc
            .perform(get("/api/annonces").with(eleve()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titre", hasItem("Annonce classe")));

        restMockMvc
            .perform(get("/api/annonces").with(professeur()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titre", not(hasItem("Annonce classe"))));
    }

    @Test
    void devraitArchiverUneAnnonce() throws Exception {
        long id = creerAnnonce("Annonce a archiver", List.of(), List.of());

        restMockMvc.perform(delete("/api/annonces/" + id).with(admin())).andExpect(status().isNoContent());

        restMockMvc
            .perform(get("/api/annonces").with(eleve()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titre", not(hasItem("Annonce a archiver"))));

        restMockMvc
            .perform(get("/api/annonces/admin").with(admin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id == " + id + ")].archive").value(true));
    }

    private long creerAnnonce(String titre, List<String> roles, List<Long> classes) throws Exception {
        String body = om.writeValueAsString(
            Map.of("titre", titre, "contenu", "Contenu de test", "roles", roles, "classeIds", classes, "epinglee", false)
        );
        String response = restMockMvc
            .perform(post("/api/annonces").with(admin()).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.titre").value(titre))
            .andReturn()
            .getResponse()
            .getContentAsString();
        return om.readTree(response).get("id").asLong();
    }

    private RequestPostProcessor admin() {
        return user("admin").authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private RequestPostProcessor eleve() {
        return user("eleve").authorities(new SimpleGrantedAuthority("ROLE_ELEVE"));
    }

    private RequestPostProcessor professeur() {
        return user("professeur").authorities(new SimpleGrantedAuthority("ROLE_PROFESSEUR"));
    }
}
