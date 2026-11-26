package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.MessageAttachment;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the MessageAttachment entity.
 */
@Repository
public interface MessageAttachmentRepository extends JpaRepository<MessageAttachment, Long> {
    List<MessageAttachment> findByMessageIsNullAndDateUploadBefore(Instant limite);
}
