package com.mamadou.scolaire.web.rest;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@Transactional
class MessageResourceIT {

    private static final String SENDER = "e2e_msg_sender";

    private static final String RECIPIENT = "e2e_msg_recipient";

    @Autowired
    private MockMvc restMessageMockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void initUsers() {
        createUser(SENDER, "Awa", "Expeditrice");
        createUser(RECIPIENT, "Moussa", "Destinataire");
    }

    @Test
    @Transactional
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldSendAndReadMessage() throws Exception {
        restMessageMockMvc
            .perform(
                post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"destinataireLogin\":\"" + RECIPIENT + "\",\"contenu\":\"Bonjour Moussa\"}")
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.expediteurLogin").value(SENDER))
            .andExpect(jsonPath("$.destinataireLogin").value(RECIPIENT))
            .andExpect(jsonPath("$.contenu").value("Bonjour Moussa"))
            .andExpect(jsonPath("$.lu").value(false));
    }

    @Test
    @Transactional
    @WithMockUser(username = RECIPIENT, authorities = { "ROLE_PROFESSEUR" })
    void recipientShouldSeeConversationAndUnread() throws Exception {
        sendAs(SENDER, RECIPIENT, "Message non lu");

        restMessageMockMvc
            .perform(get("/api/messages"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].otherLogin", hasItem(SENDER)))
            .andExpect(jsonPath("$[*].unreadCount", hasItem(1)));

        restMessageMockMvc.perform(get("/api/messages/unread-count")).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(1));

        restMessageMockMvc
            .perform(get("/api/messages/with/" + SENDER))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].contenu", hasItem("Message non lu")));

        restMessageMockMvc.perform(get("/api/messages/unread-count")).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
    }

    @Test
    @Transactional
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldRejectSelfMessage() throws Exception {
        restMessageMockMvc
            .perform(
                post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"destinataireLogin\":\"" + SENDER + "\",\"contenu\":\"Test\"}")
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldRejectUnknownRecipient() throws Exception {
        restMessageMockMvc
            .perform(
                post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"destinataireLogin\":\"inconnu_message\",\"contenu\":\"Test\"}")
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = SENDER, authorities = { "ROLE_PROFESSEUR" })
    void shouldSearchRecipients() throws Exception {
        restMessageMockMvc
            .perform(get("/api/messages/recipients").param("q", "Moussa"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].login", hasItem(RECIPIENT)));
    }

    private void sendAs(String expediteur, String destinataire, String contenu) throws Exception {
        // Les messages sont crees directement en base pour eviter de dependre du contexte de securite.
        com.mamadou.scolaire.domain.Message message = new com.mamadou.scolaire.domain.Message();
        message.setExpediteurLogin(expediteur);
        message.setDestinataireLogin(destinataire);
        message.setContenu(contenu);
        message.setDateEnvoi(java.time.Instant.now());
        message.setLu(false);
        // Le repository est autowired plus bas.
        messageRepository.saveAndFlush(message);
    }

    @Autowired
    private com.mamadou.scolaire.repository.MessageRepository messageRepository;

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
        userRepository.saveAndFlush(user);
    }
}
