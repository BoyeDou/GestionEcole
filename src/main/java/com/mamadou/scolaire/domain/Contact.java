package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.TenantId;

/**
 * Contact ou demande de contact entre deux utilisateurs.
 */
@Entity
@Table(name = "contact", uniqueConstraints = @UniqueConstraint(columnNames = { "proprietaire_login", "contact_login" }))
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Contact implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Etablissement proprietaire de la donnee. Hibernate renseigne ce champ
     * automatiquement et filtre les requetes sur le tenant courant.
     */
    @TenantId
    @Column(name = "etablissement_id", nullable = false, updatable = false)
    private Long etablissementId;

    public static final String PENDING = "PENDING";

    public static final String ACCEPTED = "ACCEPTED";

    public static final String DECLINED = "DECLINED";

    public static final String BLOCKED = "BLOCKED";

    public static final String REMOVED = "REMOVED";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Column(name = "proprietaire_login", nullable = false, length = 50)
    private String proprietaireLogin;

    @Column(name = "contact_login", nullable = false, length = 50)
    private String contactLogin;

    @Column(name = "statut", nullable = false, length = 20)
    private String statut;

    @Column(name = "date_demande", nullable = false)
    private Instant dateDemande;

    @Column(name = "date_reponse")
    private Instant dateReponse;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProprietaireLogin() {
        return proprietaireLogin;
    }

    public void setProprietaireLogin(String proprietaireLogin) {
        this.proprietaireLogin = proprietaireLogin;
    }

    public String getContactLogin() {
        return contactLogin;
    }

    public void setContactLogin(String contactLogin) {
        this.contactLogin = contactLogin;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Instant getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(Instant dateDemande) {
        this.dateDemande = dateDemande;
    }

    public Instant getDateReponse() {
        return dateReponse;
    }

    public void setDateReponse(Instant dateReponse) {
        this.dateReponse = dateReponse;
    }

    public Long getEtablissementId() {
        return etablissementId;
    }

    public void setEtablissementId(Long etablissementId) {
        this.etablissementId = etablissementId;
    }
}
