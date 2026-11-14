package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Notification;
import com.mamadou.scolaire.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", authorities = { "ROLE_ADMIN" })
class NotificationResourceIT {

    @Autowired
    private MockMvc restNotificationMockMvc;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    @Transactional
    void getNotificationsAndUnreadCount() throws Exception {
        notificationRepository.saveAndFlush(
            new Notification("admin", "Bulletins publiés", "Le semestre 1 est disponible.", "BULLETIN", "/mon-espace")
        );

        restNotificationMockMvc
            .perform(get("/api/notifications"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].titre").value("Bulletins publiés"))
            .andExpect(jsonPath("$[0].lue").value(false));

        restNotificationMockMvc
            .perform(get("/api/notifications/unread-count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    @Transactional
    void markNotificationAsRead() throws Exception {
        Notification notification = notificationRepository.saveAndFlush(
            new Notification("admin", "Test", "Message", "TEST", "/mon-espace")
        );

        restNotificationMockMvc.perform(put("/api/notifications/{id}/read", notification.getId())).andExpect(status().isNoContent());

        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("admin")).isZero();
    }

    @Test
    @Transactional
    void markAllNotificationsAsRead() throws Exception {
        notificationRepository.saveAndFlush(new Notification("admin", "Test 1", "Message 1", "TEST", "/mon-espace"));
        notificationRepository.saveAndFlush(new Notification("admin", "Test 2", "Message 2", "TEST", "/mon-espace"));

        restNotificationMockMvc.perform(put("/api/notifications/read-all")).andExpect(status().isNoContent());

        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("admin")).isZero();
    }
}
