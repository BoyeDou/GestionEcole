package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.domain.Note;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.MatiereRepository;
import com.mamadou.scolaire.repository.NoteRepository;
import java.time.LocalDate;
import java.util.List;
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
class NoteBulkIT {

    @Autowired
    private MockMvc restMonEspaceMockMvc;

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private MatiereRepository matiereRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Test
    @Transactional
    void shouldSaveAndUpdateThreeNotes() throws Exception {
        Eleve eleve = eleveRepository.saveAndFlush(
            new Eleve().matricule("EBULK001").prenom("Awa").nom("Bulk").datnaiss(LocalDate.of(2012, 1, 1))
        );
        Matiere matiere = matiereRepository.saveAndFlush(new Matiere().nommatiere("Bulk").coefficient(2));

        List<Map<String, Object>> notes = List.of(
            Map.of("eleveId", eleve.getId(), "matiereId", matiere.getId(), "valeur", 17, "typenote", "Devoir", "semestre", 1),
            Map.of("eleveId", eleve.getId(), "matiereId", matiere.getId(), "valeur", 19, "typenote", "Devoir", "semestre", 1),
            Map.of("eleveId", eleve.getId(), "matiereId", matiere.getId(), "valeur", 20, "typenote", "Composition", "semestre", 1)
        );

        restMonEspaceMockMvc
            .perform(post("/api/mon-espace/notes/bulk").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(notes)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));

        List<Note> enregistrees = noteRepository.findByEleveIdOrderByDatenoteDesc(eleve.getId());
        assertThat(enregistrees).hasSize(3);

        Note premierDevoir = enregistrees
            .stream()
            .filter(note -> "Devoir".equals(note.getTypenote()))
            .findFirst()
            .orElseThrow();
        List<Map<String, Object>> miseAJour = List.of(
            Map.of(
                "id",
                premierDevoir.getId(),
                "eleveId",
                eleve.getId(),
                "matiereId",
                matiere.getId(),
                "valeur",
                15,
                "typenote",
                "Devoir",
                "semestre",
                1
            )
        );

        restMonEspaceMockMvc
            .perform(post("/api/mon-espace/notes/bulk").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(miseAJour)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].valeur").value(15));

        assertThat(noteRepository.findByEleveIdOrderByDatenoteDesc(eleve.getId())).hasSize(3);
    }
}
