package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.BulletinPublication;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Notification;
import com.mamadou.scolaire.repository.BulletinPublicationRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.NotificationRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Gestion de la publication des bulletins par semestre.
 *
 * <p>Seuls l'administrateur et la direction peuvent publier ou depublier un semestre.
 * Les eleves et les parents ne recoivent les bulletins d'un semestre qu'apres sa
 * publication, via {@code /api/mon-espace}.</p>
 */
@RestController
@RequestMapping("/api/bulletin-publications")
@Transactional
@PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
public class BulletinPublicationResource {

    private static final Logger LOG = LoggerFactory.getLogger(BulletinPublicationResource.class);

    private final BulletinPublicationRepository repository;
    private final EleveRepository eleveRepository;
    private final NotificationRepository notificationRepository;

    public BulletinPublicationResource(
        BulletinPublicationRepository repository,
        EleveRepository eleveRepository,
        NotificationRepository notificationRepository
    ) {
        this.repository = repository;
        this.eleveRepository = eleveRepository;
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("")
    public List<PublicationDTO> getAll() {
        assurerSemestres();
        return repository.findAllByOrderBySemestreAsc().stream().map(this::toDTO).toList();
    }

    @PutMapping("/{semestre}")
    public PublicationDTO setPublication(@PathVariable("semestre") Integer semestre, @RequestBody PublicationRequest request) {
        if (semestre == null || (semestre != 1 && semestre != 2)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le semestre doit etre 1 ou 2");
        }
        if (request == null || request.publie() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le statut de publication est obligatoire");
        }
        BulletinPublication publication = obtenir(semestre);
        boolean etaitPublie = Boolean.TRUE.equals(publication.getPublie());
        publication.setPublie(request.publie());
        publication.setDatePublication(request.publie() ? LocalDateTime.now() : null);
        publication = repository.save(publication);
        if (request.publie() && !etaitPublie) {
            creerNotifications(semestre);
        }
        LOG.debug("Bulletins du semestre {} : publie={}", semestre, publication.getPublie());
        return toDTO(publication);
    }

    /**
     * Notifie chaque eleve et chaque parent qu'un semestre vient d'etre publie.
     * Les logins sont dedupliques pour eviter plusieurs notifications pour un meme parent.
     */
    private void creerNotifications(Integer semestre) {
        Set<String> destinataires = new LinkedHashSet<>();
        for (Eleve eleve : eleveRepository.findAll()) {
            if (eleve.getUserLogin() != null && !eleve.getUserLogin().isBlank()) {
                destinataires.add(eleve.getUserLogin());
            }
            if (eleve.getParentLogin() != null && !eleve.getParentLogin().isBlank()) {
                destinataires.add(eleve.getParentLogin());
            }
            if (eleve.getParent() != null && eleve.getParent().getTelephone() != null && !eleve.getParent().getTelephone().isBlank()) {
                destinataires.add(eleve.getParent().getTelephone());
            }
        }
        if (destinataires.isEmpty()) {
            return;
        }
        String message = "Les bulletins du semestre " + semestre + " sont désormais disponibles.";
        List<Notification> notifications = new ArrayList<>();
        for (String login : destinataires) {
            notifications.add(new Notification(login, "Bulletins publiés", message, "BULLETIN", "/mon-espace"));
        }
        notificationRepository.saveAll(notifications);
        LOG.debug("{} notification(s) creee(s) pour la publication du semestre {}", notifications.size(), semestre);
    }

    private void assurerSemestres() {
        obtenir(1);
        obtenir(2);
    }

    private BulletinPublication obtenir(Integer semestre) {
        return repository
            .findBySemestre(semestre)
            .orElseGet(() -> {
                BulletinPublication publication = new BulletinPublication();
                publication.setSemestre(semestre);
                publication.setPublie(false);
                return repository.save(publication);
            });
    }

    private PublicationDTO toDTO(BulletinPublication publication) {
        return new PublicationDTO(
            publication.getSemestre(),
            Boolean.TRUE.equals(publication.getPublie()),
            publication.getDatePublication() == null ? null : publication.getDatePublication().toString()
        );
    }

    public record PublicationDTO(Integer semestre, boolean publie, String datePublication) {}

    public record PublicationRequest(Boolean publie) {}
}
