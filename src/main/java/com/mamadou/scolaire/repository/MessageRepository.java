package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Message;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Message entity.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    @EntityGraph(attributePaths = "attachment")
    @Query(
        "select message from Message message where message.conversation.id = :conversationId and (:beforeId is null or message.id < :beforeId) order by message.id desc"
    )
    List<Message> findPageForConversation(
        @Param("conversationId") Long conversationId,
        @Param("beforeId") Long beforeId,
        Pageable pageable
    );

    Optional<Message> findFirstByConversationIdOrderByDateEnvoiDescIdDesc(Long conversationId);

    long countByConversationIdAndDateEnvoiAfterAndExpediteurLoginNot(Long conversationId, Instant after, String expediteurLogin);

    @Query(value = "select id, expediteur_login, destinataire_login from message where conversation_id is null", nativeQuery = true)
    List<Object[]> findLegacyMessages();

    @Modifying
    @Query(value = "update message set conversation_id = :conversationId where id = :id", nativeQuery = true)
    void assignConversation(@Param("id") Long id, @Param("conversationId") Long conversationId);
}
