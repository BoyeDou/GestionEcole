package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Absence;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.repository.AbsenceRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.NotificationRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
class AbsenceJustificationIT {

    @Autowired
    private MockMvc restMonEspaceMockMvc;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private AbsenceRepository absenceRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    @Transactional
    @WithMockUser(username = "e2e_just_parent", authorities = { "ROLE_PARENT" })
    void parentShouldJustifyChildAbsence() throws Exception {
        Eleve eleve = eleveRepository.saveAndFlush(
            new Eleve()
                .matricule("EJUST001")
                .prenom("Awa")
                .nom("Justifiee")
                .datnaiss(LocalDate.of(2012, 1, 1))
                .userLogin("e2e_just_eleve")
                .parentLogin("e2e_just_parent")
        );
        Absence absence = absenceRepository.saveAndFlush(
            new Absence().dateabsence(LocalDate.now().minusDays(1)).motif("Maladie").nbrheures(4).eleve(eleve)
        );

        restMonEspaceMockMvc
            .perform(
                put("/api/mon-espace/absences/{id}/justifier", absence.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"motif\":\"Certificat medical\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.justifiee").value(true))
            .andExpect(jsonPath("$.motifJustification").value("Certificat medical"))
            .andExpect(jsonPath("$.justifieePar").value("e2e_just_parent"));

        Absence justifiee = absenceRepository.findById(absence.getId()).orElseThrow();
        assertThat(justifiee.isJustifiee()).isTrue();
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("e2e_just_parent")).isGreaterThanOrEqualTo(1);
    }

    @Test
    @Transactional
    @WithMockUser(username = "autre_parent", authorities = { "ROLE_PARENT" })
    void otherParentShouldNotJustifyAbsence() throws Exception {
        Eleve eleve = eleveRepository.saveAndFlush(
            new Eleve()
                .matricule("EJUST002")
                .prenom("Moussa")
                .nom("Protege")
                .datnaiss(LocalDate.of(2012, 1, 1))
                .userLogin("e2e_just_eleve2")
                .parentLogin("e2e_just_parent2")
        );
        Absence absence = absenceRepository.saveAndFlush(
            new Absence().dateabsence(LocalDate.now()).motif("Retard").nbrheures(2).eleve(eleve)
        );

        restMonEspaceMockMvc
            .perform(
                put("/api/mon-espace/absences/{id}/justifier", absence.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"motif\":\"Tentative\"}")
            )
            .andExpect(status().isForbidden());
    }
}
