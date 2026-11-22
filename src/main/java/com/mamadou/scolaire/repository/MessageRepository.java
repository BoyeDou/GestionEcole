package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Message;
import java.util.List;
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
    @Query(
        "select message from Message message where (message.expediteurLogin = :premier and message.destinataireLogin = :second) or (message.expediteurLogin = :second and message.destinataireLogin = :premier) order by message.dateEnvoi asc, message.id asc"
    )
    List<Message> conversation(@Param("premier") String premier, @Param("second") String second);

    @Query(
        "select message from Message message where message.expediteurLogin = :login or message.destinataireLogin = :login order by message.dateEnvoi desc, message.id desc"
    )
    List<Message> allForUser(@Param("login") String login);

    long countByDestinataireLoginAndLuFalse(String login);

    @Modifying
    @Query(
        "update Message message set message.lu = true where message.destinataireLogin = :login and message.expediteurLogin = :autre and message.lu = false"
    )
    int markConversationRead(@Param("login") String login, @Param("autre") String autre);
}
