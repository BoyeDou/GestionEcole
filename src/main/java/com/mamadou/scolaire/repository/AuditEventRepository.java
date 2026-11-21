package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository du journal d'audit.
 */
@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    @Query(
        "select event from AuditEvent event where " +
            "(:login is null or lower(event.login) like lower(concat('%', :login, '%'))) and " +
            "(:action is null or event.action = :action) and " +
            "(:entityType is null or event.entityType = :entityType) " +
            "order by event.eventDate desc"
    )
    Page<AuditEvent> search(
        @Param("login") String login,
        @Param("action") String action,
        @Param("entityType") String entityType,
        Pageable pageable
    );
}
