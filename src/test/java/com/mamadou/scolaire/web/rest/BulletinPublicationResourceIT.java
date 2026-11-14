package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.repository.NotificationRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class BulletinPublicationResourceIT {

    @Autowired
    private MockMvc restBulletinPublicationMockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    @Transactional
    void getAllShouldReturnBothSemesters() throws Exception {
        restBulletinPublicationMockMvc
            .perform(get("/api/bulletin-publications"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].semestre").value(1))
            .andExpect(jsonPath("$[1].semestre").value(2));
    }

    @Test
    @Transactional
    void publishAndUnpublishSemester() throws Exception {
        jdbcTemplate.update(
            "insert into eleve (id, matricule, prenom, nom, datnaiss, user_login, parent_login) values (?, ?, ?, ?, ?, ?, ?)",
            9_999_001L,
            "ENOTIF001",
            "Eleve",
            "Notification",
            LocalDate.of(2010, 1, 1),
            "eleve_notif",
            "parent_notif"
        );

        restBulletinPublicationMockMvc
            .perform(put("/api/bulletin-publications/1").contentType(MediaType.APPLICATION_JSON).content("{\"publie\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.semestre").value(1))
            .andExpect(jsonPath("$.publie").value(true))
            .andExpect(jsonPath("$.datePublication").isNotEmpty());

        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("eleve_notif")).isEqualTo(1);
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("parent_notif")).isEqualTo(1);

        // Une nouvelle publication du meme semestre ne cree pas de doublon.
        restBulletinPublicationMockMvc
            .perform(put("/api/bulletin-publications/1").contentType(MediaType.APPLICATION_JSON).content("{\"publie\":true}"))
            .andExpect(status().isOk());
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("eleve_notif")).isEqualTo(1);
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("parent_notif")).isEqualTo(1);

        restBulletinPublicationMockMvc
            .perform(put("/api/bulletin-publications/1").contentType(MediaType.APPLICATION_JSON).content("{\"publie\":false}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.publie").value(false));
    }

    @Test
    @Transactional
    void invalidSemesterShouldBeRejected() throws Exception {
        restBulletinPublicationMockMvc
            .perform(put("/api/bulletin-publications/3").contentType(MediaType.APPLICATION_JSON).content("{\"publie\":true}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ELEVE" })
    void studentShouldNotPublish() throws Exception {
        restBulletinPublicationMockMvc
            .perform(put("/api/bulletin-publications/1").contentType(MediaType.APPLICATION_JSON).content("{\"publie\":true}"))
            .andExpect(status().isForbidden());
    }
}
