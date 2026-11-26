package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Conversation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Conversation entity.
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findFirstByCle(String cle);

    @EntityGraph(attributePaths = { "participants" })
    @Query(
        "select distinct conversation from Conversation conversation join conversation.participants participant where participant.login = :login and participant.masquee = false order by conversation.dateCreation desc"
    )
    List<Conversation> findVisibleForUser(@Param("login") String login);
}
