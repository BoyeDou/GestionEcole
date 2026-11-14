package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Notification;
import com.mamadou.scolaire.repository.NotificationRepository;
import com.mamadou.scolaire.security.SecurityUtils;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Notifications internes de l'utilisateur connecte.
 */
@RestController
@RequestMapping("/api/notifications")
@Transactional
@PreAuthorize("isAuthenticated()")
public class NotificationResource {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationResource.class);

    private final NotificationRepository notificationRepository;

    public NotificationResource(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("")
    public List<NotificationDTO> getNotifications() {
        String login = currentLogin();
        return notificationRepository.findTop50ByDestinataireLoginOrderByDateCreationDesc(login).stream().map(this::toDTO).toList();
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount() {
        String login = currentLogin();
        return Map.of("count", notificationRepository.countByDestinataireLoginAndLueFalse(login));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable("id") Long id) {
        String login = currentLogin();
        Notification notification = notificationRepository
            .findByIdAndDestinataireLogin(id, login)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable"));
        notification.setLue(true);
        notificationRepository.save(notification);
        LOG.debug("Notification {} marquee comme lue pour {}", id, login);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        notificationRepository.markAllRead(currentLogin());
        return ResponseEntity.noContent().build();
    }

    private String currentLogin() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
    }

    private NotificationDTO toDTO(Notification notification) {
        return new NotificationDTO(
            notification.getId(),
            notification.getTitre(),
            notification.getMessage(),
            notification.getType(),
            notification.getDateCreation() == null ? null : notification.getDateCreation().toString(),
            Boolean.TRUE.equals(notification.getLue()),
            notification.getLien()
        );
    }

    public record NotificationDTO(Long id, String titre, String message, String type, String dateCreation, boolean lue, String lien) {}
}
