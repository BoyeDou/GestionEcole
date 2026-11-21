package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifie qu'une matiere est archivee avec ses notes et ses cours, sans
 * suppression physique, et que ses affectations sont conservees.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class MatiereSuppressionIT {

    private static final long MATIERE_ID = 9_999_001L;
    private static final long NOTE_ID = 9_999_101L;
    private static final long EMPLOI_ID = 9_999_201L;
    private static final long CLASSE_ID = 9_999_301L;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc restMatiereMockMvc;

    @Autowired
    private EntityManager em;

    @Test
    @Transactional
    void deleteMatiereShouldArchiveNotesAndSchedule() throws Exception {
        insertMatiere();
        jdbcTemplate.update(
            "insert into note (id, valeur, typenote, datenote, semestre, matiere_id) values (?, ?, ?, ?, ?, ?)",
            NOTE_ID,
            12.5,
            "Devoir",
            "2026-01-10",
            1,
            MATIERE_ID
        );
        jdbcTemplate.update(
            "insert into emploi_du_temps (id, jour, heure_debut, heure_fin, salle, matiere_id) values (?, ?, ?, ?, ?, ?)",
            EMPLOI_ID,
            "LUNDI",
            "08:00",
            "10:00",
            "A1",
            MATIERE_ID
        );

        restMatiereMockMvc.perform(delete("/api/matieres/{id}", MATIERE_ID)).andExpect(status().isNoContent());
        em.flush();

        assertThat(count("matiere", "id", MATIERE_ID)).isEqualTo(1);
        assertThat(isArchived("matiere", MATIERE_ID)).isTrue();
        assertThat(count("note", "matiere_id", MATIERE_ID)).isEqualTo(1);
        assertThat(isArchived("note", NOTE_ID)).isTrue();
        assertThat(count("emploi_du_temps", "matiere_id", MATIERE_ID)).isEqualTo(1);
        assertThat(isArchived("emploi_du_temps", EMPLOI_ID)).isTrue();
    }

    @Test
    @Transactional
    void deleteMatiereShouldKeepClassAssignments() throws Exception {
        insertMatiere();
        jdbcTemplate.update("insert into classe (id, nomclasse) values (?, ?)", CLASSE_ID, "Test archivage");
        jdbcTemplate.update("insert into classe_matiere (classe_id, matiere_id) values (?, ?)", CLASSE_ID, MATIERE_ID);

        restMatiereMockMvc.perform(delete("/api/matieres/{id}", MATIERE_ID)).andExpect(status().isNoContent());
        em.flush();

        assertThat(count("matiere", "id", MATIERE_ID)).isEqualTo(1);
        assertThat(isArchived("matiere", MATIERE_ID)).isTrue();
        assertThat(count("classe_matiere", "matiere_id", MATIERE_ID)).isEqualTo(1);
    }

    private void insertMatiere() {
        jdbcTemplate.update("insert into matiere (id, nommatiere, coefficient) values (?, ?, ?)", MATIERE_ID, "Test archivage", 2);
    }

    private long count(String table, String column, long value) {
        Long count = jdbcTemplate.queryForObject("select count(*) from " + table + " where " + column + " = ?", Long.class, value);
        return count == null ? 0L : count;
    }

    private boolean isArchived(String table, long id) {
        Boolean archived = jdbcTemplate.queryForObject("select archive from " + table + " where id = ?", Boolean.class, id);
        return Boolean.TRUE.equals(archived);
    }
}
