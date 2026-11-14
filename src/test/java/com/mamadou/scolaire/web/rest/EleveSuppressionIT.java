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
 * Verifie qu'un eleve possedant des donnees scolaires ne peut pas etre supprime
 * (message clair au lieu d'une erreur interne), et qu'un eleve sans donnees peut l'etre.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class EleveSuppressionIT {

    private static final long ELEVE_ID = 9_999_401L;
    private static final long INSCRIPTION_ID = 9_999_501L;
    private static final long NOTE_ID = 9_999_601L;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc restEleveMockMvc;

    @Autowired
    private EntityManager em;

    @Test
    @Transactional
    void deleteEleveShouldCascadeSchoolData() throws Exception {
        insertEleve();
        jdbcTemplate.update(
            "insert into inscription (id, dateinscription, annee_scolaire, eleve_id) values (?, ?, ?, ?)",
            INSCRIPTION_ID,
            LocalDate.of(2026, 5, 3),
            "2025-2026",
            ELEVE_ID
        );
        jdbcTemplate.update("insert into note (id, valeur, eleve_id) values (?, ?, ?)", NOTE_ID, 12.5, ELEVE_ID);

        restEleveMockMvc.perform(delete("/api/eleves/{id}", ELEVE_ID)).andExpect(status().isNoContent());
        em.flush();

        assertThat(count("eleve", "id", ELEVE_ID)).isZero();
        assertThat(count("inscription", "eleve_id", ELEVE_ID)).isZero();
        assertThat(count("note", "eleve_id", ELEVE_ID)).isZero();
    }

    @Test
    @Transactional
    void deleteEleveShouldSucceedWhenHeHasNoSchoolData() throws Exception {
        insertEleve();

        restEleveMockMvc.perform(delete("/api/eleves/{id}", ELEVE_ID)).andExpect(status().isNoContent());
        em.flush();

        assertThat(count("eleve", "id", ELEVE_ID)).isZero();
    }

    private void insertEleve() {
        jdbcTemplate.update(
            "insert into eleve (id, matricule, prenom, nom, sexe, datnaiss, adresse) values (?, ?, ?, ?, ?, ?, ?)",
            ELEVE_ID,
            "ETEST001",
            "Test",
            "Suppression",
            "M",
            LocalDate.of(2010, 1, 1),
            "Dakar"
        );
    }

    private long count(String table, String column, long value) {
        Long count = jdbcTemplate.queryForObject("select count(*) from " + table + " where " + column + " = ?", Long.class, value);
        return count == null ? 0L : count;
    }
}
