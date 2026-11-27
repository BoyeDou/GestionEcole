package com.mamadou.scolaire.web.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Conversation;
import com.mamadou.scolaire.domain.ConversationParticipant;
import com.mamadou.scolaire.domain.Message;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.AuthorityRepository;
import com.mamadou.scolaire.repository.ConversationParticipantRepository;
import com.mamadou.scolaire.repository.ConversationRepository;
import com.mamadou.scolaire.repository.MessageRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.service.CleConversation;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = "douschool.messaging.attachments-dir=target/test-attachments")
class MessageResourceIT {

    private static final String SENDER = "e2e_msg_sender";

    private static final String RECIPIENT = "e2e_msg_recipient";

    private static final String THIRD = "e2e_msg_third";

    @Autowired
    private MockMvc restMessageMockMvc;

    @Autowired
    private ObjectMapper om;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private ConversationParticipantRepository participantRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @BeforeEach
    void initUsers() {
        createUser(SENDER, "Awa", "Expeditrice");
        createUser(RECIPIENT, "Moussa", "Destinataire");
        createUser(THIRD, "Fatou", "Troisieme");
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldSendDirectMessageAndRecipientShouldReadIt() throws Exception {
        long conversationId = createDirect(RECIPIENT);

        restMessageMockMvc
            .perform(
                post("/api/messages/conversations/" + conversationId + "/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"contenu\":\"Bonjour Moussa\"}")
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.expediteurLogin").value(SENDER))
            .andExpect(jsonPath("$.contenu").value("Bonjour Moussa"));
    }

    @Test
    @WithMockUser(username = RECIPIENT, authorities = { "ROLE_PROFESSEUR" })
    void recipientShouldSeeUnreadConversation() throws Exception {
        long conversationId = seedDirectConversation(SENDER, RECIPIENT, "Message non lu");

        restMessageMockMvc
            .perform(get("/api/messages/conversations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].unreadCount", hasItem(1)));

        restMessageMockMvc
            .perform(get("/api/messages/conversations/" + conversationId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.messages[*].contenu", hasItem("Message non lu")));

        restMessageMockMvc.perform(get("/api/messages/unread-count")).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldCreateGroupAndSendMessage() throws Exception {
        String body = om.writeValueAsString(Map.of("nom", "Groupe test", "membres", List.of(RECIPIENT, THIRD)));
        String response = restMessageMockMvc
            .perform(post("/api/messages/conversations/group").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.type").value("GROUP"))
            .andExpect(jsonPath("$.nom").value("Groupe test"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        long conversationId = om.readTree(response).get("id").asLong();

        restMessageMockMvc
            .perform(
                post("/api/messages/conversations/" + conversationId + "/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"contenu\":\"Bonjour le groupe\"}")
            )
            .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldRequestAcceptAndBlockContact() throws Exception {
        restMessageMockMvc
            .perform(
                post("/api/messages/contacts/requests").contentType(MediaType.APPLICATION_JSON).content("{\"login\":\"" + RECIPIENT + "\"}")
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.statut").value("PENDING"));

        restMessageMockMvc
            .perform(get("/api/messages/contacts/requests/sent"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].login", hasItem(RECIPIENT)));

        restMessageMockMvc.perform(put("/api/messages/contacts/" + RECIPIENT + "/block")).andExpect(status().isNoContent());

        restMessageMockMvc
            .perform(
                post("/api/messages/conversations/direct")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"login\":\"" + RECIPIENT + "\"}")
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldDeleteConversationForCurrentUser() throws Exception {
        long conversationId = createDirect(RECIPIENT);

        restMessageMockMvc.perform(delete("/api/messages/conversations/" + conversationId)).andExpect(status().isNoContent());

        restMessageMockMvc
            .perform(get("/api/messages/conversations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].id", org.hamcrest.Matchers.not(hasItem((int) conversationId))));
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldSearchRecipientsByName() throws Exception {
        restMessageMockMvc
            .perform(get("/api/messages/recipients").param("q", "Moussa"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].nom", hasItem("Moussa Destinataire")))
            .andExpect(jsonPath("$[*].login", hasItem(RECIPIENT)))
            .andExpect(jsonPath("$[*].role", hasItem(AuthoritiesConstants.PROFESSEUR)));
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldUploadAndDownloadAttachment() throws Exception {
        long conversationId = createDirect(RECIPIENT);
        byte[] contenu = "preuve".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile fichier = new MockMultipartFile("file", "note.txt", "text/plain", contenu);

        String upload = restMessageMockMvc
            .perform(multipart("/api/messages/attachments").file(fichier).param("conversationId", String.valueOf(conversationId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nom").value("note.txt"))
            .andExpect(jsonPath("$.type").value("text/plain"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        long attachmentId = om.readTree(upload).get("id").asLong();

        restMessageMockMvc
            .perform(
                post("/api/messages/conversations/" + conversationId + "/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"contenu\":\"\",\"attachmentId\":" + attachmentId + "}")
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.attachment.id").value(attachmentId))
            .andExpect(jsonPath("$.attachment.nom").value("note.txt"));

        restMessageMockMvc
            .perform(get("/api/messages/attachments/" + attachmentId))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("note.txt")))
            .andExpect(content().bytes(contenu));
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldRejectAttachmentDownloadForNonParticipant() throws Exception {
        long conversationId = createDirect(RECIPIENT);
        MockMultipartFile fichier = new MockMultipartFile("file", "note.txt", "text/plain", "secret".getBytes(StandardCharsets.UTF_8));
        String upload = restMessageMockMvc
            .perform(multipart("/api/messages/attachments").file(fichier).param("conversationId", String.valueOf(conversationId)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
        long attachmentId = om.readTree(upload).get("id").asLong();

        restMessageMockMvc
            .perform(
                get("/api/messages/attachments/" + attachmentId).with(
                    user(THIRD).authorities(new SimpleGrantedAuthority("ROLE_PROFESSEUR"))
                )
            )
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldRejectForbiddenAttachmentType() throws Exception {
        long conversationId = createDirect(RECIPIENT);
        MockMultipartFile fichier = new MockMultipartFile(
            "file",
            "virus.exe",
            "application/octet-stream",
            "x".getBytes(StandardCharsets.UTF_8)
        );

        restMessageMockMvc
            .perform(multipart("/api/messages/attachments").file(fichier).param("conversationId", String.valueOf(conversationId)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldPaginateConversationMessages() throws Exception {
        long conversationId = createDirect(RECIPIENT);
        Conversation conversation = conversationRepository.findById(conversationId).orElseThrow();
        for (int i = 1; i <= 5; i++) {
            Message message = new Message();
            message.setConversation(conversation);
            message.setExpediteurLogin(SENDER);
            message.setDestinataireLogin(RECIPIENT);
            message.setContenu("Pagine " + i);
            message.setDateEnvoi(Instant.now().plusSeconds(i));
            message.setLu(false);
            messageRepository.saveAndFlush(message);
        }

        String premiere = restMessageMockMvc
            .perform(get("/api/messages/conversations/" + conversationId).param("size", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.messages.length()").value(2))
            .andExpect(jsonPath("$.hasMore").value(true))
            .andExpect(jsonPath("$.messages[0].contenu").value("Pagine 4"))
            .andExpect(jsonPath("$.messages[1].contenu").value("Pagine 5"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        long plusAncien = om.readTree(premiere).get("messages").get(0).get("id").asLong();

        String deuxieme = restMessageMockMvc
            .perform(get("/api/messages/conversations/" + conversationId).param("size", "2").param("before", String.valueOf(plusAncien)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.messages.length()").value(2))
            .andExpect(jsonPath("$.hasMore").value(true))
            .andExpect(jsonPath("$.messages[0].contenu").value("Pagine 2"))
            .andExpect(jsonPath("$.messages[1].contenu").value("Pagine 3"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        long encorePlusAncien = om.readTree(deuxieme).get("messages").get(0).get("id").asLong();

        restMessageMockMvc
            .perform(
                get("/api/messages/conversations/" + conversationId).param("size", "2").param("before", String.valueOf(encorePlusAncien))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.messages.length()").value(1))
            .andExpect(jsonPath("$.hasMore").value(false))
            .andExpect(jsonPath("$.messages[0].contenu").value("Pagine 1"));
    }

    @Test
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldOpenRealtimeStream() throws Exception {
        restMessageMockMvc.perform(get("/api/messages/stream")).andExpect(status().isOk()).andExpect(request().asyncStarted());
    }

    @Test
    void shouldRejectRealtimeStreamWithoutAuthentication() throws Exception {
        restMessageMockMvc.perform(get("/api/messages/stream")).andExpect(status().isUnauthorized());
    }

    private long createDirect(String destinataire) throws Exception {
        return createDirectAs(SENDER, destinataire);
    }

    private long createDirectAs(String expediteur, String destinataire) throws Exception {
        // La conversation directe est creee par l'utilisateur courant ; pour le test, on utilise le service via l'API.
        // L'appel est effectue dans le contexte du test courant, donc expediteur est le login mocke.
        String response = restMessageMockMvc
            .perform(
                post("/api/messages/conversations/direct")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"login\":\"" + destinataire + "\"}")
            )
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return om.readTree(response).get("id").asLong();
    }

    private long seedDirectConversation(String expediteur, String destinataire, String contenu) {
        Conversation conversation = new Conversation();
        conversation.setType("DIRECT");
        conversation.setCle(CleConversation.directe(expediteur, destinataire));
        conversation.setCreeParLogin(expediteur);
        conversation.setDateCreation(Instant.now());
        conversation = conversationRepository.saveAndFlush(conversation);
        for (String login : List.of(expediteur, destinataire)) {
            ConversationParticipant participant = new ConversationParticipant();
            participant.setConversation(conversation);
            participant.setLogin(login);
            participant.setDateAjout(Instant.now());
            participant.setMasquee(false);
            participantRepository.saveAndFlush(participant);
        }
        Message message = new Message();
        message.setConversation(conversation);
        message.setExpediteurLogin(expediteur);
        message.setDestinataireLogin(destinataire);
        message.setContenu(contenu);
        message.setDateEnvoi(Instant.now());
        message.setLu(false);
        messageRepository.saveAndFlush(message);
        return conversation.getId();
    }

    private void createUser(String login, String prenom, String nom) {
        if (userRepository.findOneByLogin(login).isPresent()) {
            return;
        }
        User user = new User();
        user.setLogin(login);
        user.setPassword("012345678901234567890123456789012345678901234567890123456789");
        user.setFirstName(prenom);
        user.setLastName(nom);
        user.setEmail(login + "@example.com");
        user.setActivated(true);
        user.setLangKey("fr");
        user.setAuthorities(Set.of(authorityRepository.findById(AuthoritiesConstants.PROFESSEUR).orElseThrow()));
        userRepository.saveAndFlush(user);
    }
}
