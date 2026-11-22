package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Notification;
import com.mamadou.scolaire.repository.NotificationRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.service.sms.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creation des notifications internes et envoi d'un e-mail de courtoisie.
 *
 * <p>L'e-mail reste facultatif : il n'est envoye que si le destinataire possede
 * une adresse connue. Une erreur d'envoi ne remet jamais en cause l'operation
 * metier, car {@link MailService} journalise les echecs sans les propager.</p>
 */
@Service
public class NotificationService {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    private final UserRepository userRepository;

    private final MailService mailService;

    private final SmsService smsService;

    public NotificationService(
        NotificationRepository notificationRepository,
        UserRepository userRepository,
        MailService mailService,
        SmsService smsService
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.mailService = mailService;
        this.smsService = smsService;
    }

    @Transactional
    public void notifier(String login, String titre, String message, String type, String lien) {
        if (login == null || login.isBlank()) {
            return;
        }
        notificationRepository.save(new Notification(login, titre, message, type, lien));
        envoyerEmail(login, titre, message);
        envoyerSms(login, titre, message);
    }

    /**
     * Notifie l'eleve puis son parent (compte de connexion ou numero de telephone).
     */
    @Transactional
    public void notifierEleveEtParent(Eleve eleve, String titre, String message, String type, String lien) {
        if (eleve == null) {
            return;
        }
        notifier(eleve.getUserLogin(), titre, message, type, lien);
        String telephoneParent = eleve.getParent() == null ? null : eleve.getParent().getTelephone();
        if (eleve.getParentLogin() != null && !eleve.getParentLogin().isBlank()) {
            notifier(eleve.getParentLogin(), titre, message, type, lien);
        } else if (telephoneParent != null && !telephoneParent.isBlank()) {
            notifier(telephoneParent, titre, message, type, lien);
        }
        if (telephoneParent != null && !telephoneParent.isBlank() && !telephoneParent.equals(eleve.getParentLogin())) {
            smsService.send(telephoneParent, titre + " : " + message);
        }
    }

    private void envoyerSms(String login, String sujet, String message) {
        if (login != null && login.matches("\\d{9}")) {
            smsService.send(login, sujet + " : " + message);
        }
    }

    private void envoyerEmail(String login, String sujet, String message) {
        userRepository
            .findOneByLogin(login)
            .filter(user -> user.getEmail() != null && !user.getEmail().isBlank())
            .ifPresentOrElse(
                user -> mailService.sendEmail(user.getEmail(), sujet, message, false, false),
                () -> LOG.debug("Aucune adresse e-mail pour le destinataire {}", login)
            );
    }
}
