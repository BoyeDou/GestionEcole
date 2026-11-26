package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Participation d'un utilisateur a une conversation.
 */
@Entity
@Table(name = "conversation_participant", uniqueConstraints = @UniqueConstraint(columnNames = { "conversation_id", "login" }))
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ConversationParticipant implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Column(name = "login", nullable = false, length = 50)
    private String login;

    @Column(name = "date_ajout", nullable = false)
    private Instant dateAjout;

    @Column(name = "last_read_at")
    private Instant lastReadAt;

    @Column(name = "masquee", nullable = false)
    private boolean masquee = false;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public Instant getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(Instant dateAjout) {
        this.dateAjout = dateAjout;
    }

    public Instant getLastReadAt() {
        return lastReadAt;
    }

    public void setLastReadAt(Instant lastReadAt) {
        this.lastReadAt = lastReadAt;
    }

    public boolean isMasquee() {
        return masquee;
    }

    public void setMasquee(boolean masquee) {
        this.masquee = masquee;
    }
}
