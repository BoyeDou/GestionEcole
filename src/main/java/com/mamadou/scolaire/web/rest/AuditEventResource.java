package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.AuditEvent;
import com.mamadou.scolaire.repository.AuditEventRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.PaginationUtil;

/**
 * REST controller du journal d'audit metier.
 */
@RestController
@RequestMapping("/api/audit-events")
public class AuditEventResource {

    private static final Logger LOG = LoggerFactory.getLogger(AuditEventResource.class);

    private final AuditEventRepository auditEventRepository;

    public AuditEventResource(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    /**
     * {@code GET /audit-events} : liste paginee des evenements, filtrable.
     */
    @GetMapping("")
    public ResponseEntity<List<AuditEvent>> getAll(
        @RequestParam(name = "login", required = false) String login,
        @RequestParam(name = "action", required = false) String action,
        @RequestParam(name = "entityType", required = false) String entityType,
        Pageable pageable
    ) {
        LOG.debug("REST request to get audit events");
        Page<AuditEvent> page = auditEventRepository.search(blankToNull(login), blankToNull(action), blankToNull(entityType), pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return new ResponseEntity<>(page.getContent(), headers, HttpStatus.OK);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
