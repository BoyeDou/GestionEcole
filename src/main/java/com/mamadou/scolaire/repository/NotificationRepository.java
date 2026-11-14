package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Notification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Notification entity.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop50ByDestinataireLoginOrderByDateCreationDesc(String destinataireLogin);

    long countByDestinataireLoginAndLueFalse(String destinataireLogin);

    Optional<Notification> findByIdAndDestinataireLogin(Long id, String destinataireLogin);

    @Modifying
    @Query(
        "update Notification notification set notification.lue = true where notification.destinataireLogin = :login and notification.lue = false"
    )
    int markAllRead(@Param("login") String login);
}
