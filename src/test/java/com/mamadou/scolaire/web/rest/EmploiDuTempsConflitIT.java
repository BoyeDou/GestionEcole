package com.mamadou.scolaire.web.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.EmploiDuTemps;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EmploiDuTempsRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.MatiereRepository;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class EmploiDuTempsConflitIT {

    @Autowired
    private MockMvc restEmploiDuTempsMockMvc;

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ClasseRepository classeRepository;

    @Autowired
    private MatiereRepository matiereRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EmploiDuTempsRepository emploiDuTempsRepository;

    @Test
    @Transactional
    void overlappingSlotForSameClassShouldBeRejected() throws Exception {
        Classe classe = classeRepository.saveAndFlush(new Classe().nomclasse("6e CONFLIT"));
        Matiere matiere = matiereRepository.saveAndFlush(new Matiere().nommatiere("Conflit").coefficient(2));
        Enseignant premier = enseignantRepository.saveAndFlush(
            new Enseignant().matricule("ECONF01").prenom("Awa").nom("Un").datnaiss(LocalDate.of(1990, 1, 1))
        );
        Enseignant second = enseignantRepository.saveAndFlush(
            new Enseignant().matricule("ECONF02").prenom("Moussa").nom("Deux").datnaiss(LocalDate.of(1991, 1, 1))
        );

        emploiDuTempsRepository.saveAndFlush(
            new EmploiDuTemps()
                .jour("LUNDI")
                .heureDebut("08:00")
                .heureFin("10:00")
                .salle("A1")
                .classe(classe)
                .matiere(matiere)
                .enseignant(premier)
        );

        Map<String, Object> chevauchement = Map.of(
            "jour",
            "LUNDI",
            "heureDebut",
            "09:00",
            "heureFin",
            "11:00",
            "salle",
            "A2",
            "classe",
            Map.of("id", classe.getId()),
            "matiere",
            Map.of("id", matiere.getId()),
            "enseignant",
            Map.of("id", second.getId())
        );

        restEmploiDuTempsMockMvc
            .perform(post("/api/emploi-du-temps").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(chevauchement)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("error.conflitemploi"));
    }

    @Test
    @Transactional
    void nonOverlappingSlotShouldBeAccepted() throws Exception {
        Classe classe = classeRepository.saveAndFlush(new Classe().nomclasse("6e LIBRE"));
        Matiere matiere = matiereRepository.saveAndFlush(new Matiere().nommatiere("Libre").coefficient(2));
        Enseignant enseignant = enseignantRepository.saveAndFlush(
            new Enseignant().matricule("ECONF03").prenom("Awa").nom("Trois").datnaiss(LocalDate.of(1992, 1, 1))
        );

        emploiDuTempsRepository.saveAndFlush(
            new EmploiDuTemps()
                .jour("LUNDI")
                .heureDebut("08:00")
                .heureFin("10:00")
                .salle("B1")
                .classe(classe)
                .matiere(matiere)
                .enseignant(enseignant)
        );

        Map<String, Object> libre = Map.of(
            "jour",
            "LUNDI",
            "heureDebut",
            "10:00",
            "heureFin",
            "12:00",
            "salle",
            "B1",
            "classe",
            Map.of("id", classe.getId()),
            "matiere",
            Map.of("id", matiere.getId()),
            "enseignant",
            Map.of("id", enseignant.getId())
        );

        restEmploiDuTempsMockMvc
            .perform(post("/api/emploi-du-temps").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(libre)))
            .andExpect(status().isCreated());
    }
}
