package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.TenantId;

/**
 * Message interne echange entre deux utilisateurs.
 */
@Entity
@Table(name = "message")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Message implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Etablissement proprietaire de la donnee. Hibernate renseigne ce champ
     * automatiquement et filtre les requetes sur le tenant courant.
     */
    @TenantId
    @Column(name = "etablissement_id", nullable = false, updatable = false)
    private Long etablissementId;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;

    @OneToOne(fetch = FetchType.LAZY, mappedBy = "message")
    private MessageAttachment attachment;

    @NotNull
    @Size(max = 50)
    @Column(name = "expediteur_login", nullable = false, length = 50)
    private String expediteurLogin;

    @Size(max = 50)
    @Column(name = "destinataire_login", length = 50)
    private String destinataireLogin;

    @NotNull
    @Size(max = 2000)
    @Column(name = "contenu", nullable = false, length = 2000)
    private String contenu;

    @NotNull
    @Column(name = "date_envoi", nullable = false)
    private Instant dateEnvoi;

    @NotNull
    @Column(name = "lu", nullable = false)
    private boolean lu = false;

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

    public MessageAttachment getAttachment() {
        return attachment;
    }

    public void setAttachment(MessageAttachment attachment) {
        this.attachment = attachment;
    }

    public String getExpediteurLogin() {
        return expediteurLogin;
    }

    public void setExpediteurLogin(String expediteurLogin) {
        this.expediteurLogin = expediteurLogin;
    }

    public String getDestinataireLogin() {
        return destinataireLogin;
    }

    public void setDestinataireLogin(String destinataireLogin) {
        this.destinataireLogin = destinataireLogin;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Instant getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(Instant dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    public boolean isLu() {
        return lu;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }

    public Long getEtablissementId() {
        return etablissementId;
    }

    public void setEtablissementId(Long etablissementId) {
        this.etablissementId = etablissementId;
    }
}
