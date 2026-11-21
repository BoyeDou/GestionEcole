package com.mamadou.scolaire.web.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.AuditEvent;
import com.mamadou.scolaire.repository.AuditEventRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests du journal d'audit.
 */
@IntegrationTest
@AutoConfigureMockMvc
class AuditEventResourceIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ADMIN" })
    void shouldReturnAuditEventsForAdmin() throws Exception {
        auditEventRepository.saveAndFlush(event("admin-audit", "CREATE", "ELEVE", "42", "Creation de l'eleve ETEST042"));

        mockMvc
            .perform(get("/api/audit-events").param("page", "0").param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(header().exists("X-Total-Count"))
            .andExpect(jsonPath("$[0].login").value("admin-audit"))
            .andExpect(jsonPath("$[0].action").value("CREATE"))
            .andExpect(jsonPath("$[0].entityType").value("ELEVE"))
            .andExpect(jsonPath("$[0].entityId").value("42"));
    }

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_ADMIN" })
    void shouldFilterAuditEvents() throws Exception {
        auditEventRepository.saveAndFlush(event("filtre-audit", "CANCEL", "PAIEMENT", "7", "Annulation"));
        auditEventRepository.saveAndFlush(event("filtre-audit", "CREATE", "NOTE", "8", "Creation"));

        mockMvc
            .perform(get("/api/audit-events").param("login", "filtre-audit").param("action", "CANCEL"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].entityType").value("PAIEMENT"));
    }

    @Test
    @Transactional
    @WithMockUser(authorities = { "ROLE_PROFESSEUR" })
    void shouldForbidAuditEventsForTeacher() throws Exception {
        mockMvc.perform(get("/api/audit-events")).andExpect(status().isForbidden());
    }

    private AuditEvent event(String login, String action, String entityType, String entityId, String details) {
        AuditEvent event = new AuditEvent();
        event.setEventDate(Instant.now());
        event.setLogin(login);
        event.setAction(action);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setDetails(details);
        event.setIpAddress("127.0.0.1");
        return event;
    }
}
