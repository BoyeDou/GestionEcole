package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Authority;
import com.mamadou.scolaire.domain.Contact;
import com.mamadou.scolaire.domain.Conversation;
import com.mamadou.scolaire.domain.ConversationParticipant;
import com.mamadou.scolaire.domain.Message;
import com.mamadou.scolaire.domain.MessageAttachment;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.ContactRepository;
import com.mamadou.scolaire.repository.ConversationParticipantRepository;
import com.mamadou.scolaire.repository.ConversationRepository;
import com.mamadou.scolaire.repository.MessageRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.service.CleConversation;
import com.mamadou.scolaire.service.MessageAttachmentService;
import com.mamadou.scolaire.service.MessagingEventService;
import com.mamadou.scolaire.service.NotificationService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Messagerie interne : conversations directes et de groupe, contacts, demandes et blocage.
 */
@RestController
@RequestMapping("/api/messages")
@Transactional
@PreAuthorize("isAuthenticated()")
public class MessageResource {

    private static final Logger LOG = LoggerFactory.getLogger(MessageResource.class);

    private static final String ENTITY_NAME = "message";

    private static final int MAX_CONTENU = 2000;

    private final MessageRepository messageRepository;

    private final ConversationRepository conversationRepository;

    private final ConversationParticipantRepository participantRepository;

    private final ContactRepository contactRepository;

    private final UserRepository userRepository;

    private final NotificationService notificationService;

    private final MessagingEventService messagingEventService;

    private final MessageAttachmentService attachmentService;

    public MessageResource(
        MessageRepository messageRepository,
        ConversationRepository conversationRepository,
        ConversationParticipantRepository participantRepository,
        ContactRepository contactRepository,
        UserRepository userRepository,
        NotificationService notificationService,
        MessagingEventService messagingEventService,
        MessageAttachmentService attachmentService
    ) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.messagingEventService = messagingEventService;
        this.attachmentService = attachmentService;
    }

    // ------------------------------------------------------------------
    // Conversations
    // ------------------------------------------------------------------

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return messagingEventService.subscribe(currentLogin());
    }

    @PostMapping(value = "/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentDTO> deposerPieceJointe(
        @RequestParam("conversationId") Long conversationId,
        @RequestParam("file") MultipartFile fichier
    ) {
        String login = currentLogin();
        participant(conversationId, login);
        try {
            MessageAttachment attachment = attachmentService.stocker(conversationId, login, fichier);
            return ResponseEntity.status(HttpStatus.CREATED).body(toAttachmentDTO(attachment));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestAlertException(exception.getMessage(), ENTITY_NAME, "piecejointeinvalide");
        } catch (IllegalStateException exception) {
            throw new BadRequestAlertException("Impossible d'enregistrer la piece jointe", ENTITY_NAME, "piecejointeinvalide");
        }
    }

    @GetMapping("/attachments/{id}")
    public ResponseEntity<Resource> telechargerPieceJointe(@PathVariable("id") Long id) {
        try {
            MessageAttachment attachment = attachmentService.trouverAccessible(id, currentLogin());
            Resource resource = attachmentService.ressource(attachment);
            ContentDisposition disposition = ContentDisposition.builder(attachmentService.estImage(attachment) ? "inline" : "attachment")
                .filename(attachment.getNomOriginal(), StandardCharsets.UTF_8)
                .build();
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header(HttpHeaders.CONTENT_TYPE, attachment.getTypeMime())
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .header("X-Content-Type-Options", "nosniff")
                .contentLength(attachment.getTaille())
                .body(resource);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestAlertException(exception.getMessage(), ENTITY_NAME, "piecejointeintrouvable");
        }
    }

    @GetMapping("/conversations")
    public List<ConversationDTO> getConversations() {
        String login = currentLogin();
        List<ConversationDTO> conversations = conversationRepository
            .findVisibleForUser(login)
            .stream()
            .map(conversation -> toConversationDTO(conversation, login))
            .collect(Collectors.toCollection(ArrayList::new));
        conversations.sort(Comparator.comparing(ConversationDTO::lastDate, Comparator.nullsLast(Comparator.reverseOrder())));
        return conversations;
    }

    @PostMapping("/conversations/direct")
    public ResponseEntity<ConversationDTO> creerConversationDirecte(@RequestBody DirectRequest request) {
        String login = currentLogin();
        String autre = normaliserLogin(request == null ? null : request.login());
        if (autre == null || autre.equals(login)) {
            throw new BadRequestAlertException("Destinataire invalide", ENTITY_NAME, "destinataireintrouvable");
        }
        utilisateurActif(autre);
        verifierNonBloque(login, autre);

        String cle = CleConversation.directe(login, autre);
        Conversation conversation = conversationRepository
            .findFirstByCle(cle)
            .orElseGet(() -> {
                Conversation nouvelle = new Conversation();
                nouvelle.setType("DIRECT");
                nouvelle.setCle(cle);
                nouvelle.setCreeParLogin(login);
                nouvelle.setDateCreation(Instant.now());
                return conversationRepository.save(nouvelle);
            });
        ajouterParticipant(conversation, login);
        ajouterParticipant(conversation, autre);
        participantRepository.unhideAll(conversation.getId());
        publierConversation(conversation);
        return ResponseEntity.ok(toConversationDTO(conversation, login));
    }

    @PostMapping("/conversations/group")
    public ResponseEntity<ConversationDTO> creerGroupe(@RequestBody GroupRequest request) {
        String login = currentLogin();
        if (request == null || request.nom() == null || request.nom().isBlank()) {
            throw new BadRequestAlertException("Le nom du groupe est obligatoire", ENTITY_NAME, "messageinvalide");
        }
        Set<String> membres = new HashSet<>();
        if (request.membres() != null) {
            for (String membre : request.membres()) {
                String normalise = normaliserLogin(membre);
                if (normalise != null && !normalise.equals(login)) {
                    membres.add(normalise);
                }
            }
        }
        if (membres.isEmpty()) {
            throw new BadRequestAlertException("Ajoutez au moins un membre", ENTITY_NAME, "messageinvalide");
        }
        for (String membre : membres) {
            utilisateurActif(membre);
            verifierNonBloque(login, membre);
        }

        Conversation conversation = new Conversation();
        conversation.setType("GROUP");
        conversation.setNom(request.nom().trim());
        conversation.setCreeParLogin(login);
        conversation.setDateCreation(Instant.now());
        conversation = conversationRepository.save(conversation);
        ajouterParticipant(conversation, login);
        for (String membre : membres) {
            ajouterParticipant(conversation, membre);
        }
        publierConversation(conversation);
        return ResponseEntity.status(HttpStatus.CREATED).body(toConversationDTO(conversation, login));
    }

    @GetMapping("/conversations/{id}")
    public ResponseEntity<MessagePageDTO> getConversation(
        @PathVariable("id") Long id,
        @RequestParam(name = "before", required = false) Long before,
        @RequestParam(name = "size", required = false, defaultValue = "30") int size
    ) {
        String login = currentLogin();
        participant(id, login);
        int taille = Math.min(Math.max(size, 1), 100);
        List<Message> page = new ArrayList<>(messageRepository.findPageForConversation(id, before, PageRequest.of(0, taille + 1)));
        boolean hasMore = page.size() > taille;
        if (hasMore) {
            page = page.subList(0, taille);
        }
        List<MessageDTO> messages = page.stream().map(this::toMessageDTO).collect(Collectors.toCollection(ArrayList::new));
        Collections.reverse(messages);
        participantRepository.markRead(id, login, Instant.now());
        return ResponseEntity.ok(new MessagePageDTO(messages, hasMore));
    }

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity<MessageDTO> envoyerMessage(@PathVariable("id") Long id, @RequestBody MessageRequest request) {
        String login = currentLogin();
        Conversation conversation = conversationRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Conversation introuvable", ENTITY_NAME, "messageinvalide"));
        participant(id, login);
        if ("DIRECT".equals(conversation.getType())) {
            String autre = autreParticipant(conversation, login);
            if (autre != null) {
                verifierNonBloque(login, autre);
            }
        }
        String contenu = request == null || request.contenu() == null ? "" : request.contenu().trim();
        MessageAttachment attachment = null;
        if (request != null && request.attachmentId() != null) {
            try {
                attachment = attachmentService.trouverPourMessage(request.attachmentId(), id, login);
            } catch (IllegalArgumentException exception) {
                throw new BadRequestAlertException(exception.getMessage(), ENTITY_NAME, "piecejointeinvalide");
            }
        }
        if (contenu.isBlank() && attachment == null) {
            throw new BadRequestAlertException("Le message est vide", ENTITY_NAME, "messagevide");
        }
        if (contenu.length() > MAX_CONTENU) {
            throw new BadRequestAlertException("Le message est trop long", ENTITY_NAME, "messagetroplong");
        }

        Message message = new Message();
        message.setConversation(conversation);
        message.setExpediteurLogin(login);
        message.setContenu(contenu);
        message.setDateEnvoi(Instant.now());
        message.setLu(false);
        if ("DIRECT".equals(conversation.getType())) {
            message.setDestinataireLogin(autreParticipant(conversation, login));
        }
        message = messageRepository.save(message);
        if (attachment != null) {
            attachmentService.rattacher(attachment, message);
            message.setAttachment(attachment);
        }
        participantRepository.unhideAll(id);
        messagingEventService.publish(
            loginsParticipants(id),
            MessagingEventService.MESSAGE,
            new RealtimeMessageDTO(id, toMessageDTO(message))
        );
        LOG.debug("Message {} envoye dans la conversation {}", message.getId(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(toMessageDTO(message));
    }

    @PutMapping("/conversations/{id}/read")
    public ResponseEntity<Void> marquerLu(@PathVariable("id") Long id) {
        String login = currentLogin();
        participant(id, login);
        participantRepository.markRead(id, login, Instant.now());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/conversations/{id}")
    public ResponseEntity<Void> supprimerConversation(@PathVariable("id") Long id) {
        String login = currentLogin();
        ConversationParticipant participant = participant(id, login);
        participant.setMasquee(true);
        participantRepository.save(participant);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount() {
        String login = currentLogin();
        long total = conversationRepository
            .findVisibleForUser(login)
            .stream()
            .mapToLong(conversation -> unreadCount(conversation, login))
            .sum();
        return Map.of("count", total);
    }

    @GetMapping("/recipients")
    public List<RecipientDTO> getRecipients(@RequestParam(name = "q", required = false, defaultValue = "") String q) {
        String courant = currentLogin();
        String terme = q == null ? "" : q.trim();
        return userRepository
            .searchRecipients(courant, terme, PageRequest.of(0, 50))
            .stream()
            .map(user -> new RecipientDTO(user.getLogin(), nomUtilisateur(user), roleUtilisateur(user)))
            .toList();
    }

    // ------------------------------------------------------------------
    // Contacts
    // ------------------------------------------------------------------

    @GetMapping("/contacts")
    public List<ContactDTO> getContacts() {
        String login = currentLogin();
        return contactRepository
            .findByProprietaireLoginAndStatutOrderByContactLogin(login, Contact.ACCEPTED)
            .stream()
            .map(this::toContactDTO)
            .toList();
    }

    @GetMapping("/contacts/requests")
    public List<ContactDTO> getIncomingRequests() {
        String login = currentLogin();
        return contactRepository
            .findByContactLoginAndStatutOrderByDateDemandeDesc(login, Contact.PENDING)
            .stream()
            .map(this::toContactDTO)
            .toList();
    }

    @GetMapping("/contacts/requests/sent")
    public List<ContactDTO> getSentRequests() {
        String login = currentLogin();
        return contactRepository
            .findByProprietaireLoginAndStatutOrderByDateDemandeDesc(login, Contact.PENDING)
            .stream()
            .map(this::toContactDTO)
            .toList();
    }

    @PostMapping("/contacts/requests")
    public ResponseEntity<ContactDTO> demanderContact(@RequestBody ContactRequest request) {
        String login = currentLogin();
        String cible = normaliserLogin(request == null ? null : request.login());
        if (cible == null || cible.equals(login)) {
            throw new BadRequestAlertException("Destinataire invalide", ENTITY_NAME, "destinataireintrouvable");
        }
        utilisateurActif(cible);
        if (estBloque(login, cible)) {
            throw new BadRequestAlertException("Cet utilisateur vous a bloque", ENTITY_NAME, "messageinvalide");
        }
        Contact contact = contactRepository.findByProprietaireLoginAndContactLogin(login, cible).orElse(null);
        if (contact != null) {
            if (Contact.ACCEPTED.equals(contact.getStatut())) {
                throw new BadRequestAlertException("Vous etes deja en contact", ENTITY_NAME, "messageinvalide");
            }
            if (Contact.PENDING.equals(contact.getStatut())) {
                throw new BadRequestAlertException("Une demande est deja en attente", ENTITY_NAME, "messageinvalide");
            }
            contact.setStatut(Contact.PENDING);
            contact.setDateDemande(Instant.now());
            contact.setDateReponse(null);
        } else {
            contact = new Contact();
            contact.setProprietaireLogin(login);
            contact.setContactLogin(cible);
            contact.setStatut(Contact.PENDING);
            contact.setDateDemande(Instant.now());
        }
        contactRepository.save(contact);
        notificationService.notifier(
            cible,
            "Nouvelle demande de contact",
            nomUtilisateur(login) + " souhaite vous ajouter a ses contacts.",
            "CONTACT",
            "/messagerie"
        );
        messagingEventService.publish(cible, MessagingEventService.CONTACTS, Map.of("login", login));
        return ResponseEntity.status(HttpStatus.CREATED).body(toContactDTO(contact));
    }

    @PutMapping("/contacts/requests/{id}/accept")
    public ResponseEntity<Void> accepterDemande(@PathVariable("id") Long id) {
        String login = currentLogin();
        Contact demande = contactRepository
            .findById(id)
            .filter(contact -> login.equals(contact.getContactLogin()) && Contact.PENDING.equals(contact.getStatut()))
            .orElseThrow(() -> new BadRequestAlertException("Demande introuvable", ENTITY_NAME, "messageinvalide"));
        demande.setStatut(Contact.ACCEPTED);
        demande.setDateReponse(Instant.now());
        contactRepository.save(demande);

        Contact reciproque = contactRepository
            .findByProprietaireLoginAndContactLogin(login, demande.getProprietaireLogin())
            .orElseGet(() -> {
                Contact nouveau = new Contact();
                nouveau.setProprietaireLogin(login);
                nouveau.setContactLogin(demande.getProprietaireLogin());
                nouveau.setDateDemande(Instant.now());
                return nouveau;
            });
        reciproque.setStatut(Contact.ACCEPTED);
        reciproque.setDateReponse(Instant.now());
        contactRepository.save(reciproque);

        notificationService.notifier(
            demande.getProprietaireLogin(),
            "Demande de contact acceptee",
            nomUtilisateur(login) + " a accepte votre demande de contact.",
            "CONTACT",
            "/messagerie"
        );
        messagingEventService.publish(demande.getProprietaireLogin(), MessagingEventService.CONTACTS, Map.of("login", login));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/contacts/requests/{id}/decline")
    public ResponseEntity<Void> refuserDemande(@PathVariable("id") Long id) {
        String login = currentLogin();
        Contact demande = contactRepository
            .findById(id)
            .filter(contact -> login.equals(contact.getContactLogin()) && Contact.PENDING.equals(contact.getStatut()))
            .orElseThrow(() -> new BadRequestAlertException("Demande introuvable", ENTITY_NAME, "messageinvalide"));
        demande.setStatut(Contact.DECLINED);
        demande.setDateReponse(Instant.now());
        contactRepository.save(demande);
        messagingEventService.publish(demande.getProprietaireLogin(), MessagingEventService.CONTACTS, Map.of("login", login));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/contacts/{login}/block")
    public ResponseEntity<Void> bloquer(@PathVariable("login") String login) {
        String courant = currentLogin();
        String cible = normaliserLogin(login);
        if (cible == null || cible.equals(courant)) {
            throw new BadRequestAlertException("Utilisateur invalide", ENTITY_NAME, "messageinvalide");
        }
        utilisateurActif(cible);
        Contact contact = contactRepository
            .findByProprietaireLoginAndContactLogin(courant, cible)
            .orElseGet(() -> {
                Contact nouveau = new Contact();
                nouveau.setProprietaireLogin(courant);
                nouveau.setContactLogin(cible);
                nouveau.setDateDemande(Instant.now());
                return nouveau;
            });
        contact.setStatut(Contact.BLOCKED);
        contact.setDateReponse(Instant.now());
        contactRepository.save(contact);
        messagingEventService.publish(cible, MessagingEventService.CONTACTS, Map.of("login", courant));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/contacts/{login}")
    public ResponseEntity<Void> retirerContact(@PathVariable("login") String login) {
        String courant = currentLogin();
        String cible = normaliserLogin(login);
        if (cible == null) {
            return ResponseEntity.noContent().build();
        }
        contactRepository
            .findByProprietaireLoginAndContactLogin(courant, cible)
            .ifPresent(contact -> {
                contact.setStatut(Contact.REMOVED);
                contact.setDateReponse(Instant.now());
                contactRepository.save(contact);
            });
        contactRepository
            .findByProprietaireLoginAndContactLogin(cible, courant)
            .ifPresent(contact -> {
                contact.setStatut(Contact.REMOVED);
                contact.setDateReponse(Instant.now());
                contactRepository.save(contact);
            });
        messagingEventService.publish(List.of(courant, cible), MessagingEventService.CONTACTS, Map.of("login", courant));
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private List<String> loginsParticipants(Long conversationId) {
        return participantRepository.findByConversationId(conversationId).stream().map(ConversationParticipant::getLogin).toList();
    }

    private void publierConversation(Conversation conversation) {
        messagingEventService.publish(
            loginsParticipants(conversation.getId()),
            MessagingEventService.CONVERSATION,
            new ConversationEventDTO(conversation.getId())
        );
    }

    private String currentLogin() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
    }

    private String normaliserLogin(String login) {
        return login == null || login.isBlank() ? null : login.trim().toLowerCase(Locale.ROOT);
    }

    private User utilisateurActif(String login) {
        return userRepository
            .findOneByLogin(login)
            .filter(User::isActivated)
            .orElseThrow(() -> new BadRequestAlertException("Destinataire introuvable", ENTITY_NAME, "destinataireintrouvable"));
    }

    private void verifierNonBloque(String premier, String second) {
        if (estBloque(premier, second)) {
            throw new BadRequestAlertException("La conversation est bloquee", ENTITY_NAME, "messageinvalide");
        }
    }

    private boolean estBloque(String premier, String second) {
        return (
            contactRepository.existsByProprietaireLoginAndContactLoginAndStatut(premier, second, Contact.BLOCKED) ||
            contactRepository.existsByProprietaireLoginAndContactLoginAndStatut(second, premier, Contact.BLOCKED)
        );
    }

    private ConversationParticipant participant(Long conversationId, String login) {
        return participantRepository
            .findByConversationIdAndLogin(conversationId, login)
            .orElseThrow(() -> new AccessDeniedException("Conversation non accessible"));
    }

    private void ajouterParticipant(Conversation conversation, String login) {
        if (participantRepository.findByConversationIdAndLogin(conversation.getId(), login).isPresent()) {
            return;
        }
        ConversationParticipant participant = new ConversationParticipant();
        participant.setConversation(conversation);
        participant.setLogin(login);
        participant.setDateAjout(Instant.now());
        participant.setMasquee(false);
        participantRepository.save(participant);
    }

    private String autreParticipant(Conversation conversation, String login) {
        return participantRepository
            .findByConversationId(conversation.getId())
            .stream()
            .map(ConversationParticipant::getLogin)
            .filter(autre -> !login.equals(autre))
            .findFirst()
            .orElse(null);
    }

    private long unreadCount(Conversation conversation, String login) {
        ConversationParticipant participant = participantRepository.findByConversationIdAndLogin(conversation.getId(), login).orElse(null);
        Instant apres = participant == null || participant.getLastReadAt() == null ? Instant.EPOCH : participant.getLastReadAt();
        return messageRepository.countByConversationIdAndDateEnvoiAfterAndExpediteurLoginNot(conversation.getId(), apres, login);
    }

    private ConversationDTO toConversationDTO(Conversation conversation, String login) {
        String nom;
        if ("GROUP".equals(conversation.getType())) {
            nom = conversation.getNom() == null ? "Groupe" : conversation.getNom();
        } else {
            String autre = autreParticipant(conversation, login);
            nom = autre == null ? "Conversation" : nomUtilisateur(autre);
        }
        List<ParticipantDTO> participants = participantRepository
            .findByConversationId(conversation.getId())
            .stream()
            .map(participant -> new ParticipantDTO(participant.getLogin(), nomUtilisateur(participant.getLogin())))
            .sorted(Comparator.comparing(ParticipantDTO::nom, Comparator.nullsLast(String::compareToIgnoreCase)))
            .toList();
        Message dernier = messageRepository.findFirstByConversationIdOrderByDateEnvoiDescIdDesc(conversation.getId()).orElse(null);
        return new ConversationDTO(
            conversation.getId(),
            conversation.getType(),
            nom,
            participants,
            dernier == null ? null : dernier.getContenu(),
            dernier == null ? null : dernier.getDateEnvoi().toString(),
            unreadCount(conversation, login)
        );
    }

    private MessageDTO toMessageDTO(Message message) {
        return new MessageDTO(
            message.getId(),
            message.getConversation() == null ? null : message.getConversation().getId(),
            message.getExpediteurLogin(),
            nomUtilisateur(message.getExpediteurLogin()),
            message.getContenu(),
            message.getDateEnvoi() == null ? null : message.getDateEnvoi().toString(),
            toAttachmentDTO(message.getAttachment())
        );
    }

    private AttachmentDTO toAttachmentDTO(MessageAttachment attachment) {
        if (attachment == null) {
            return null;
        }
        return new AttachmentDTO(
            attachment.getId(),
            attachment.getNomOriginal(),
            attachment.getTypeMime(),
            attachment.getTaille(),
            "/api/messages/attachments/" + attachment.getId()
        );
    }

    private ContactDTO toContactDTO(Contact contact) {
        String interlocuteur = contact.getProprietaireLogin();
        if (interlocuteur != null && interlocuteur.equals(currentLogin())) {
            interlocuteur = contact.getContactLogin();
        }
        return new ContactDTO(
            contact.getId(),
            interlocuteur,
            nomUtilisateur(interlocuteur),
            contact.getStatut(),
            contact.getDateDemande() == null ? null : contact.getDateDemande().toString()
        );
    }

    private String nomUtilisateur(String login) {
        if (login == null) {
            return "—";
        }
        return userRepository.findOneByLogin(login).map(this::nomUtilisateur).orElse(login);
    }

    private String roleUtilisateur(User user) {
        Set<String> roles = user.getAuthorities().stream().map(Authority::getName).collect(Collectors.toSet());
        for (String role : List.of(
            AuthoritiesConstants.ADMIN,
            AuthoritiesConstants.DIRECTION,
            AuthoritiesConstants.PROFESSEUR,
            AuthoritiesConstants.PARENT,
            AuthoritiesConstants.ELEVE,
            AuthoritiesConstants.USER
        )) {
            if (roles.contains(role)) {
                return role;
            }
        }
        return null;
    }

    private String nomUtilisateur(User user) {
        String nom = (
            (user.getFirstName() == null ? "" : user.getFirstName() + " ") +
            (user.getLastName() == null ? "" : user.getLastName())
        ).trim();
        return nom.isBlank() ? user.getLogin() : nom;
    }

    public record MessageDTO(
        Long id,
        Long conversationId,
        String expediteurLogin,
        String expediteurNom,
        String contenu,
        String dateEnvoi,
        AttachmentDTO attachment
    ) {}

    public record AttachmentDTO(Long id, String nom, String type, long taille, String url) {}

    public record MessagePageDTO(List<MessageDTO> messages, boolean hasMore) {}

    public record ConversationDTO(
        Long id,
        String type,
        String nom,
        List<ParticipantDTO> participants,
        String lastMessage,
        String lastDate,
        long unreadCount
    ) {}

    public record ParticipantDTO(String login, String nom) {}

    public record RecipientDTO(String login, String nom, String role) {}

    public record RealtimeMessageDTO(Long conversationId, MessageDTO message) {}

    public record ConversationEventDTO(Long conversationId) {}

    public record ContactDTO(Long id, String login, String nom, String statut, String dateDemande) {}

    public record DirectRequest(String login) {}

    public record GroupRequest(String nom, List<String> membres) {}

    public record MessageRequest(String contenu, Long attachmentId) {}

    public record ContactRequest(String login) {}
}
