package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Annonce;
import com.mamadou.scolaire.domain.Contact;
import com.mamadou.scolaire.domain.Conversation;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.domain.Message;
import com.mamadou.scolaire.domain.Notification;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.AnnonceRepository;
import com.mamadou.scolaire.repository.AuditEventRepository;
import com.mamadou.scolaire.repository.ContactRepository;
import com.mamadou.scolaire.repository.ConversationRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.repository.MessageRepository;
import com.mamadou.scolaire.repository.NotificationRepository;
import com.mamadou.scolaire.repository.ParentRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.service.AuditService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/**
 * Verifie l'isolation des entites de la phase 2 : comptes, parents,
 * enseignants, annonces, notifications, messagerie et audit.
 */
@IntegrationTest
class MultiTenantPhase2IT {

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private AnnonceRepository annonceRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Autowired
    private AuditService auditService;

    @AfterEach
    void nettoyerContexte() {
        TenantContext.clear();
    }

    @Test
    void isole_les_donnees_de_la_phase_2() {
        Etablissement ecoleA = creerEcole("A");
        Etablissement ecoleB = creerEcole("B");
        String suffixe = UUID.randomUUID().toString().substring(0, 8);

        TenantContext.set(ecoleA.getId());
        Parent parentA = creerParent(suffixe);
        Enseignant enseignantA = creerEnseignant(suffixe);
        Annonce annonceA = creerAnnonce(suffixe);
        Notification notificationA = creerNotification(suffixe);
        Conversation conversationA = creerConversation(suffixe);
        Message messageA = creerMessage(conversationA, suffixe);
        Contact contactA = creerContact(suffixe);
        User userA = creerUtilisateur(suffixe);
        auditService.recordAs("phase2-" + suffixe, "PHASE2_TEST", "TEST", 1, "isolation");

        TenantContext.set(ecoleB.getId());
        assertThat(parentRepository.findById(parentA.getId())).isEmpty();
        assertThat(enseignantRepository.findById(enseignantA.getId())).isEmpty();
        assertThat(annonceRepository.findById(annonceA.getId())).isEmpty();
        assertThat(notificationRepository.findById(notificationA.getId())).isEmpty();
        assertThat(conversationRepository.findById(conversationA.getId())).isEmpty();
        assertThat(messageRepository.count()).isZero();
        assertThat(contactRepository.findById(contactA.getId())).isEmpty();
        assertThat(userRepository.findById(userA.getId())).isEmpty();
        Page<?> auditB = auditEventRepository.search(null, "PHASE2_TEST", "TEST", PageRequest.of(0, 10));
        assertThat(auditB.getTotalElements()).isZero();

        TenantContext.set(ecoleA.getId());
        assertThat(parentRepository.findById(parentA.getId())).isPresent();
        assertThat(enseignantRepository.findById(enseignantA.getId())).isPresent();
        assertThat(annonceRepository.findById(annonceA.getId())).isPresent();
        assertThat(notificationRepository.findById(notificationA.getId())).isPresent();
        assertThat(conversationRepository.findById(conversationA.getId())).isPresent();
        assertThat(messageRepository.count()).isPositive();
        assertThat(contactRepository.findById(contactA.getId())).isPresent();
        assertThat(userRepository.findById(userA.getId())).isPresent();
        Page<?> auditA = auditEventRepository.search(null, "PHASE2_TEST", "TEST", PageRequest.of(0, 10));
        assertThat(auditA.getTotalElements()).isEqualTo(1);
    }

    private Etablissement creerEcole(String suffixe) {
        Etablissement etablissement = new Etablissement();
        etablissement.setCode("P2-" + suffixe + "-" + UUID.randomUUID().toString().substring(0, 8));
        etablissement.setNom("Ecole " + suffixe);
        etablissement.setActif(true);
        return etablissementRepository.saveAndFlush(etablissement);
    }

    private Parent creerParent(String suffixe) {
        Parent parent = new Parent();
        parent.setPrenom("Parent" + suffixe);
        parent.setNom("Nom" + suffixe);
        parent.setTelephone("77" + String.format("%07d", Math.abs(UUID.randomUUID().hashCode()) % 10_000_000));
        return parentRepository.saveAndFlush(parent);
    }

    private Enseignant creerEnseignant(String suffixe) {
        Enseignant enseignant = new Enseignant();
        enseignant.setMatricule("ENS-" + suffixe);
        enseignant.setPrenom("Ens" + suffixe);
        enseignant.setNom("Nom" + suffixe);
        enseignant.setDatnaiss(java.time.LocalDate.of(1985, 4, 10));
        return enseignantRepository.saveAndFlush(enseignant);
    }

    private Annonce creerAnnonce(String suffixe) {
        Annonce annonce = new Annonce();
        annonce.setTitre("Annonce " + suffixe);
        annonce.setContenu("Contenu " + suffixe);
        annonce.setAuteurLogin("admin-" + suffixe);
        annonce.setDateCreation(Instant.now());
        return annonceRepository.saveAndFlush(annonce);
    }

    private Notification creerNotification(String suffixe) {
        Notification notification = new Notification();
        notification.setDestinataireLogin("dest-" + suffixe);
        notification.setTitre("Notification " + suffixe);
        notification.setDateCreation(LocalDateTime.now());
        notification.setLue(false);
        return notificationRepository.saveAndFlush(notification);
    }

    private Conversation creerConversation(String suffixe) {
        Conversation conversation = new Conversation();
        conversation.setType("DIRECT");
        conversation.setCle("DIRECT:" + suffixe);
        conversation.setCreeParLogin("admin-" + suffixe);
        conversation.setDateCreation(Instant.now());
        return conversationRepository.saveAndFlush(conversation);
    }

    private Message creerMessage(Conversation conversation, String suffixe) {
        Message message = new Message();
        message.setConversation(conversation);
        message.setExpediteurLogin("admin-" + suffixe);
        message.setContenu("Message " + suffixe);
        message.setDateEnvoi(Instant.now());
        return messageRepository.saveAndFlush(message);
    }

    private Contact creerContact(String suffixe) {
        Contact contact = new Contact();
        contact.setProprietaireLogin("proprietaire-" + suffixe);
        contact.setContactLogin("contact-" + suffixe);
        contact.setStatut("ACCEPTE");
        contact.setDateDemande(Instant.now());
        return contactRepository.saveAndFlush(contact);
    }

    private User creerUtilisateur(String suffixe) {
        User user = new User();
        user.setLogin("phase2-" + suffixe);
        user.setEmail("phase2-" + suffixe + "@example.com");
        user.setActivated(true);
        user.setPassword("x".repeat(60));
        return userRepository.saveAndFlush(user);
    }
}
