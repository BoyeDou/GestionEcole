package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Authority;
import com.mamadou.scolaire.domain.Message;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.MessageRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Messagerie interne entre utilisateurs.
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

    private final UserRepository userRepository;

    public MessageResource(MessageRepository messageRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("")
    public List<ConversationDTO> getConversations() {
        String login = currentLogin();
        List<Message> messages = messageRepository.allForUser(login);
        Map<String, Message> dernierParInterlocuteur = new LinkedHashMap<>();
        Map<String, Long> nonLus = new HashMap<>();
        for (Message message : messages) {
            String autre = message.getExpediteurLogin().equals(login) ? message.getDestinataireLogin() : message.getExpediteurLogin();
            dernierParInterlocuteur.putIfAbsent(autre, message);
            if (message.getDestinataireLogin().equals(login) && !message.isLu()) {
                nonLus.merge(autre, 1L, Long::sum);
            }
        }
        List<ConversationDTO> conversations = new ArrayList<>();
        for (Map.Entry<String, Message> entry : dernierParInterlocuteur.entrySet()) {
            conversations.add(
                new ConversationDTO(
                    entry.getKey(),
                    nomUtilisateur(entry.getKey()),
                    entry.getValue().getContenu(),
                    entry.getValue().getDateEnvoi() == null ? null : entry.getValue().getDateEnvoi().toString(),
                    nonLus.getOrDefault(entry.getKey(), 0L)
                )
            );
        }
        return conversations;
    }

    @GetMapping("/with/{login}")
    public List<MessageDTO> getConversation(@PathVariable("login") String login) {
        String courant = currentLogin();
        String autre = login == null ? "" : login.toLowerCase(Locale.ROOT);
        List<MessageDTO> messages = messageRepository.conversation(courant, autre).stream().map(this::toDTO).toList();
        messageRepository.markConversationRead(courant, autre);
        return messages;
    }

    @PostMapping("")
    public ResponseEntity<MessageDTO> send(@RequestBody MessageRequest request) {
        String expediteur = currentLogin();
        if (request == null || request.destinataireLogin() == null || request.destinataireLogin().isBlank()) {
            throw new BadRequestAlertException("Le destinataire est obligatoire", ENTITY_NAME, "destinataireintrouvable");
        }
        String destinataire = request.destinataireLogin().trim().toLowerCase(Locale.ROOT);
        if (destinataire.equals(expediteur)) {
            throw new BadRequestAlertException("Vous ne pouvez pas vous envoyer un message", ENTITY_NAME, "messageinvalide");
        }
        userRepository
            .findOneByLogin(destinataire)
            .filter(User::isActivated)
            .orElseThrow(() -> new BadRequestAlertException("Destinataire introuvable", ENTITY_NAME, "destinataireintrouvable"));

        String contenu = request.contenu() == null ? "" : request.contenu().trim();
        if (contenu.isBlank()) {
            throw new BadRequestAlertException("Le message est vide", ENTITY_NAME, "messagevide");
        }
        if (contenu.length() > MAX_CONTENU) {
            throw new BadRequestAlertException("Le message est trop long", ENTITY_NAME, "messagetroplong");
        }

        Message message = new Message();
        message.setExpediteurLogin(expediteur);
        message.setDestinataireLogin(destinataire);
        message.setContenu(contenu);
        message.setDateEnvoi(Instant.now());
        message.setLu(false);
        message = messageRepository.save(message);
        LOG.debug("Message {} envoye de {} a {}", message.getId(), expediteur, destinataire);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(message));
    }

    @PutMapping("/with/{login}/read")
    public ResponseEntity<Void> markConversationRead(@PathVariable("login") String login) {
        messageRepository.markConversationRead(currentLogin(), login.toLowerCase(Locale.ROOT));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount() {
        return Map.of("count", messageRepository.countByDestinataireLoginAndLuFalse(currentLogin()));
    }

    @GetMapping("/recipients")
    public List<RecipientDTO> getRecipients(@RequestParam(name = "q", required = false, defaultValue = "") String q) {
        String courant = currentLogin();
        String terme = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return userRepository
            .findAll()
            .stream()
            .filter(User::isActivated)
            .filter(user -> !courant.equals(user.getLogin()))
            .filter(user -> {
                if (terme.isEmpty()) {
                    return true;
                }
                String nom = nomUtilisateur(user);
                return nom.toLowerCase(Locale.ROOT).contains(terme) || user.getLogin().toLowerCase(Locale.ROOT).contains(terme);
            })
            .sorted((a, b) -> nomUtilisateur(a).compareToIgnoreCase(nomUtilisateur(b)))
            .limit(50)
            .map(user ->
                new RecipientDTO(
                    user.getLogin(),
                    nomUtilisateur(user),
                    user.getAuthorities().stream().map(Authority::getName).sorted().toList()
                )
            )
            .toList();
    }

    private String currentLogin() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
    }

    private String nomUtilisateur(String login) {
        return userRepository.findOneByLogin(login).map(this::nomUtilisateur).orElse(login);
    }

    private String nomUtilisateur(User user) {
        String nom = (
            (user.getFirstName() == null ? "" : user.getFirstName() + " ") +
            (user.getLastName() == null ? "" : user.getLastName())
        ).trim();
        return nom.isBlank() ? user.getLogin() : nom;
    }

    private MessageDTO toDTO(Message message) {
        return new MessageDTO(
            message.getId(),
            message.getExpediteurLogin(),
            message.getDestinataireLogin(),
            message.getContenu(),
            message.getDateEnvoi() == null ? null : message.getDateEnvoi().toString(),
            message.isLu()
        );
    }

    public record MessageDTO(Long id, String expediteurLogin, String destinataireLogin, String contenu, String dateEnvoi, boolean lu) {}

    public record ConversationDTO(String otherLogin, String otherName, String lastMessage, String lastDate, long unreadCount) {}

    public record RecipientDTO(String login, String nom, List<String> authorities) {}

    public record MessageRequest(String destinataireLogin, String contenu) {}
}
