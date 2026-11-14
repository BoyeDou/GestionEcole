package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifie qu'une classe utilisee par des inscriptions ou l'emploi du temps ne peut
 * pas etre supprimee (message clair au lieu d'une erreur interne).
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class ClasseSuppressionIT {

    private static final long CLASSE_ID = 9_999_701L;
    private static final long INSCRIPTION_ID = 9_999_801L;
    private static final long EMPLOI_ID = 9_999_901L;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc restClasseMockMvc;

    @Autowired
    private EntityManager em;

    @Test
    @Transactional
    void deleteClasseShouldCascadeEnrollmentsAndSchedule() throws Exception {
        insertClasse();
        jdbcTemplate.update(
            "insert into inscription (id, dateinscription, annee_scolaire, classe_id) values (?, ?, ?, ?)",
            INSCRIPTION_ID,
            LocalDate.of(2026, 5, 3),
            "2025-2026",
            CLASSE_ID
        );
        jdbcTemplate.update("insert into emploi_du_temps (id, jour, classe_id) values (?, ?, ?)", EMPLOI_ID, "LUNDI", CLASSE_ID);

        restClasseMockMvc.perform(delete("/api/classes/{id}", CLASSE_ID)).andExpect(status().isNoContent());
        em.flush();

        assertThat(count("classe", "id", CLASSE_ID)).isZero();
        assertThat(count("inscription", "classe_id", CLASSE_ID)).isZero();
        assertThat(count("emploi_du_temps", "classe_id", CLASSE_ID)).isZero();
    }

    @Test
    @Transactional
    void deleteClasseShouldSucceedWhenNotUsed() throws Exception {
        insertClasse();

        restClasseMockMvc.perform(delete("/api/classes/{id}", CLASSE_ID)).andExpect(status().isNoContent());
        em.flush();

        assertThat(count("classe", "id", CLASSE_ID)).isZero();
    }

    private void insertClasse() {
        jdbcTemplate.update("insert into classe (id, nomclasse) values (?, ?)", CLASSE_ID, "Test suppression");
    }

    private long count(String table, String column, long value) {
        Long count = jdbcTemplate.queryForObject("select count(*) from " + table + " where " + column + " = ?", Long.class, value);
        return count == null ? 0L : count;
    }
}
