package com.mamadou.scolaire.config;

import com.mamadou.scolaire.domain.Conversation;
import com.mamadou.scolaire.domain.ConversationParticipant;
import com.mamadou.scolaire.repository.ConversationParticipantRepository;
import com.mamadou.scolaire.repository.ConversationRepository;
import com.mamadou.scolaire.repository.MessageRepository;
import com.mamadou.scolaire.service.CleConversation;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Migre les anciens messages directs (expediteur/destinataire) vers des conversations.
 *
 * <p>Operation idempotente : seuls les messages dont {@code conversation_id} est nul
 * sont traites.</p>
 */
@Component
public class MessagingMigrationRunner implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(MessagingMigrationRunner.class);

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;

    public MessagingMigrationRunner(
        MessageRepository messageRepository,
        ConversationRepository conversationRepository,
        ConversationParticipantRepository participantRepository
    ) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.participantRepository = participantRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Object[]> legacyMessages = messageRepository.findLegacyMessages();
        if (legacyMessages.isEmpty()) {
            return;
        }
        int migres = 0;
        for (Object[] row : legacyMessages) {
            Long messageId = ((Number) row[0]).longValue();
            String expediteur = row[1] == null ? null : row[1].toString().toLowerCase(Locale.ROOT);
            String destinataire = row[2] == null ? null : row[2].toString().toLowerCase(Locale.ROOT);
            if (expediteur == null || destinataire == null || expediteur.isBlank() || destinataire.isBlank()) {
                continue;
            }
            String cle = CleConversation.directe(expediteur, destinataire);
            Conversation conversation = conversationRepository
                .findFirstByCle(cle)
                .orElseGet(() -> {
                    Conversation nouvelle = new Conversation();
                    nouvelle.setType("DIRECT");
                    nouvelle.setCle(cle);
                    nouvelle.setCreeParLogin(expediteur);
                    nouvelle.setDateCreation(Instant.now());
                    return conversationRepository.save(nouvelle);
                });
            ajouterParticipant(conversation, expediteur);
            ajouterParticipant(conversation, destinataire);
            messageRepository.assignConversation(messageId, conversation.getId());
            migres++;
        }
        LOG.info("{} message(s) ancien(s) migre(s) vers des conversations", migres);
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
}
