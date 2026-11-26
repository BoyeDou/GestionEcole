package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.AuditEvent;
import com.mamadou.scolaire.repository.AuditEventRepository;
import com.mamadou.scolaire.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Journalise les actions metier sensibles.
 *
 * <p>Le journal est volontairement tolerant : une erreur d'ecriture ne doit pas
 * faire echouer l'action metier elle-meme. Elle est tracee dans les journaux
 * techniques.</p>
 */
@Service
public class AuditService {

    private static final Logger LOG = LoggerFactory.getLogger(AuditService.class);
    private static final int MAX_DETAILS_LENGTH = 2000;

    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String action, String entityType, Object entityId, String details) {
        recordAs(SecurityUtils.getCurrentUserLogin().orElse("system"), action, entityType, entityId, details);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAs(String login, String action, String entityType, Object entityId, String details) {
        try {
            AuditEvent event = new AuditEvent();
            event.setEventDate(Instant.now());
            event.setLogin(login);
            event.setAction(action);
            event.setEntityType(entityType);
            event.setEntityId(entityId == null ? null : entityId.toString());
            event.setDetails(truncate(details));
            event.setIpAddress(currentIpAddress());
            auditEventRepository.save(event);
        } catch (RuntimeException exception) {
            LOG.warn("Impossible d'enregistrer l'evenement d'audit {} {} {}", action, entityType, entityId, exception);
        }
    }

    private String truncate(String value) {
        if (value == null || value.length() <= MAX_DETAILS_LENGTH) {
            return value;
        }
        return value.substring(0, MAX_DETAILS_LENGTH);
    }

    private String currentIpAddress() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
