package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import org.hibernate.annotations.TenantId;

/**
 * Notification interne destinee a un utilisateur.
 */
@Entity
@Table(name = "notification")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Notification implements Serializable {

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

    @NotNull
    @Size(max = 50)
    @Column(name = "destinataire_login", nullable = false, length = 50)
    private String destinataireLogin;

    @NotNull
    @Size(max = 255)
    @Column(name = "titre", nullable = false)
    private String titre;

    @Size(max = 1000)
    @Column(name = "message", length = 1000)
    private String message;

    @Size(max = 50)
    @Column(name = "type", length = 50)
    private String type;

    @NotNull
    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @NotNull
    @Column(name = "lue", nullable = false)
    private Boolean lue = false;

    @Size(max = 255)
    @Column(name = "lien", length = 255)
    private String lien;

    public Notification() {}

    public Notification(String destinataireLogin, String titre, String message, String type, String lien) {
        this.destinataireLogin = destinataireLogin;
        this.titre = titre;
        this.message = message;
        this.type = type;
        this.lien = lien;
        this.dateCreation = LocalDateTime.now();
        this.lue = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDestinataireLogin() {
        return destinataireLogin;
    }

    public void setDestinataireLogin(String destinataireLogin) {
        this.destinataireLogin = destinataireLogin;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Boolean getLue() {
        return lue;
    }

    public void setLue(Boolean lue) {
        this.lue = lue == null ? false : lue;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public Long getEtablissementId() {
        return etablissementId;
    }

    public void setEtablissementId(Long etablissementId) {
        this.etablissementId = etablissementId;
    }
}
