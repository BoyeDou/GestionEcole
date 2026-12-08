package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.TenantId;

/**
 * Annonce publiee sur le tableau d'affichage.
 *
 * <p>Une annonce sans role ni classe est visible par tous. Sinon, elle est
 * visible par les roles cibles et par les utilisateurs des classes ciblees.</p>
 */
@Entity
@Table(name = "annonce")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Annonce extends AbstractArchivableEntity implements Serializable {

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

    @Column(name = "titre", nullable = false, length = 150)
    private String titre;

    @Column(name = "contenu", nullable = false, length = 4000)
    private String contenu;

    @Column(name = "auteur_login", nullable = false, length = 50)
    private String auteurLogin;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @Column(name = "date_expiration")
    private Instant dateExpiration;

    @Column(name = "epinglee", nullable = false)
    private boolean epinglee = false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "annonce_role", joinColumns = @JoinColumn(name = "annonce_id"))
    @Column(name = "role_name", nullable = false, length = 50)
    private Set<String> roles = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "annonce_classe",
        joinColumns = @JoinColumn(name = "annonce_id"),
        inverseJoinColumns = @JoinColumn(name = "classe_id")
    )
    private Set<Classe> classes = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getAuteurLogin() {
        return auteurLogin;
    }

    public void setAuteurLogin(String auteurLogin) {
        this.auteurLogin = auteurLogin;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Instant dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Instant getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(Instant dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public boolean isEpinglee() {
        return epinglee;
    }

    public void setEpinglee(boolean epinglee) {
        this.epinglee = epinglee;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public Set<Classe> getClasses() {
        return classes;
    }

    public void setClasses(Set<Classe> classes) {
        this.classes = classes;
    }

    public Long getEtablissementId() {
        return etablissementId;
    }

    public void setEtablissementId(Long etablissementId) {
        this.etablissementId = etablissementId;
    }
}
