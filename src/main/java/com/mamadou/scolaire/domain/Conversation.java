package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.TenantId;

/**
 * Conversation directe ou de groupe.
 */
@Entity
@Table(name = "conversation")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Conversation implements Serializable {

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

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @Column(name = "nom")
    private String nom;

    @Column(name = "cle", length = 150, unique = true)
    private String cle;

    @Column(name = "cree_par_login", length = 50)
    private String creeParLogin;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ConversationParticipant> participants = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCle() {
        return cle;
    }

    public void setCle(String cle) {
        this.cle = cle;
    }

    public String getCreeParLogin() {
        return creeParLogin;
    }

    public void setCreeParLogin(String creeParLogin) {
        this.creeParLogin = creeParLogin;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Set<ConversationParticipant> getParticipants() {
        return participants;
    }

    public void setParticipants(Set<ConversationParticipant> participants) {
        this.participants = participants;
    }

    public void addParticipant(ConversationParticipant participant) {
        participants.add(participant);
        participant.setConversation(this);
    }

    public Long getEtablissementId() {
        return etablissementId;
    }

    public void setEtablissementId(Long etablissementId) {
        this.etablissementId = etablissementId;
    }
}
