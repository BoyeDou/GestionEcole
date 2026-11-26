package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.ConversationParticipant;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ConversationParticipant entity.
 */
@Repository
public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, Long> {
    Optional<ConversationParticipant> findByConversationIdAndLogin(Long conversationId, String login);

    List<ConversationParticipant> findByConversationId(Long conversationId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update ConversationParticipant participant set participant.masquee = false where participant.conversation.id = :conversationId")
    int unhideAll(@Param("conversationId") Long conversationId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        "update ConversationParticipant participant set participant.lastReadAt = :date where participant.conversation.id = :conversationId and participant.login = :login"
    )
    int markRead(@Param("conversationId") Long conversationId, @Param("login") String login, @Param("date") Instant date);
}
