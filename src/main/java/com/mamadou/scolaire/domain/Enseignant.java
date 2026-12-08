package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mamadou.scolaire.security.StringCryptoConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.TenantId;

/**
 * A Enseignant.
 */
@Entity
@Table(name = "enseignant")
@SQLDelete(sql = "UPDATE enseignant SET archive = true WHERE id = ?")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Enseignant extends AbstractArchivableEntity implements Serializable {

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

    @Column(name = "matricule")
    private String matricule;

    @NotNull
    @Column(name = "prenom")
    private String prenom;

    @NotNull
    @Column(name = "nom")
    private String nom;

    @NotNull
    @Column(name = "datnaiss")
    private LocalDate datnaiss;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "cin")
    private String cin;

    @Column(name = "specialite")
    private String specialite;

    /** Login du compte professeur rattache (relation avec l'utilisateur JHipster). */
    @Column(name = "user_login", length = 50)
    private String userLogin;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "enseignant")
    @JsonIgnore
    private Set<ClasseMatiere> affectations = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Enseignant id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return this.matricule;
    }

    public Enseignant matricule(String matricule) {
        this.setMatricule(matricule);
        return this;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getPrenom() {
        return this.prenom;
    }

    public Enseignant prenom(String prenom) {
        this.setPrenom(prenom);
        return this;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return this.nom;
    }

    public Enseignant nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public LocalDate getDatnaiss() {
        return this.datnaiss;
    }

    public Enseignant datnaiss(LocalDate datnaiss) {
        this.setDatnaiss(datnaiss);
        return this;
    }

    public void setDatnaiss(LocalDate datnaiss) {
        this.datnaiss = datnaiss;
    }

    public String getCin() {
        return this.cin;
    }

    public Enseignant cin(String cin) {
        this.setCin(cin);
        return this;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getSpecialite() {
        return this.specialite;
    }

    public Enseignant specialite(String specialite) {
        this.setSpecialite(specialite);
        return this;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getUserLogin() {
        return this.userLogin;
    }

    public Enseignant userLogin(String userLogin) {
        this.setUserLogin(userLogin);
        return this;
    }

    public void setUserLogin(String userLogin) {
        this.userLogin = userLogin;
    }

    public Set<ClasseMatiere> getAffectations() {
        return this.affectations;
    }

    public void setAffectations(Set<ClasseMatiere> affectations) {
        if (this.affectations != null) {
            this.affectations.forEach(affectation -> affectation.setEnseignant(null));
        }
        this.affectations = affectations == null ? new HashSet<>() : affectations;
        this.affectations.forEach(affectation -> affectation.setEnseignant(this));
    }

    public Long getEtablissementId() {
        return etablissementId;
    }

    public void setEtablissementId(Long etablissementId) {
        this.etablissementId = etablissementId;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Enseignant)) {
            return false;
        }
        return getId() != null && getId().equals(((Enseignant) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Enseignant{" +
            "id=" + getId() +
            ", matricule='" + getMatricule() + "'" +
            ", prenom='" + getPrenom() + "'" +
            ", nom='" + getNom() + "'" +
            ", datnaiss='" + getDatnaiss() + "'" +
            ", cin='" + getCin() + "'" +
            ", specialite='" + getSpecialite() + "'" +
            "}";
    }
}
