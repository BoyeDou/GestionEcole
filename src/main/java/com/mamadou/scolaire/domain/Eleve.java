package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
 * A Eleve.
 */
@Entity
@Table(name = "eleve")
@SQLDelete(sql = "UPDATE eleve SET archive = true WHERE id = ?")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Eleve implements Serializable {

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

    @Column(name = "matricule", nullable = false)
    private String matricule;

    @NotNull
    @Column(name = "prenom")
    private String prenom;

    @NotNull
    @Column(name = "nom")
    private String nom;

    @Column(name = "sexe")
    private String sexe;

    @NotNull
    @Column(name = "datnaiss")
    private LocalDate datnaiss;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "adresse")
    private String adresse;

    /** Login du compte eleve rattache (relation avec l'utilisateur JHipster). */
    @Column(name = "user_login", length = 50)
    private String userLogin;

    /** Login du compte parent rattache a cet eleve. */
    @Column(name = "parent_login", length = 50)
    private String parentLogin;

    /** Parent rattache a cet eleve (compte cree via le module Parents). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_id")
    private Parent parent;

    /**
     * Indique que l'eleve est archive (sorti de l'etablissement) sans que ses
     * donnees scolaires et financieres soient effacees.
     */
    @Column(name = "archive", nullable = false)
    private boolean archive = false;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "eleve")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "classe", "eleve" }, allowSetters = true)
    private Set<Inscription> inscriptions = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "eleve")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "anneeScolaires", "eleve" }, allowSetters = true)
    private Set<Bulletin> bulletins = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "eleve")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "anneeScolaires", "eleve" }, allowSetters = true)
    private Set<Paiement> paiements = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "eleve")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "anneeScolaires", "eleve" }, allowSetters = true)
    private Set<Absence> absences = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "eleve")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "eleve" }, allowSetters = true)
    private Set<Note> notes = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Eleve id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return this.matricule;
    }

    public Eleve matricule(String matricule) {
        this.setMatricule(matricule);
        return this;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getPrenom() {
        return this.prenom;
    }

    public Eleve prenom(String prenom) {
        this.setPrenom(prenom);
        return this;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return this.nom;
    }

    public Eleve nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSexe() {
        return this.sexe;
    }

    public Eleve sexe(String sexe) {
        this.setSexe(sexe);
        return this;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public LocalDate getDatnaiss() {
        return this.datnaiss;
    }

    public Eleve datnaiss(LocalDate datnaiss) {
        this.setDatnaiss(datnaiss);
        return this;
    }

    public void setDatnaiss(LocalDate datnaiss) {
        this.datnaiss = datnaiss;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public Eleve adresse(String adresse) {
        this.setAdresse(adresse);
        return this;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getUserLogin() {
        return this.userLogin;
    }

    public Eleve userLogin(String userLogin) {
        this.setUserLogin(userLogin);
        return this;
    }

    public void setUserLogin(String userLogin) {
        this.userLogin = userLogin;
    }

    public String getParentLogin() {
        return this.parentLogin;
    }

    public Eleve parentLogin(String parentLogin) {
        this.setParentLogin(parentLogin);
        return this;
    }

    public void setParentLogin(String parentLogin) {
        this.parentLogin = parentLogin;
    }

    public Parent getParent() {
        return this.parent;
    }

    public void setParent(Parent parent) {
        this.parent = parent;
    }

    public Eleve parent(Parent parent) {
        this.setParent(parent);
        return this;
    }

    public boolean isArchive() {
        return this.archive;
    }

    public void setArchive(boolean archive) {
        this.archive = archive;
    }

    public Eleve archive(boolean archive) {
        this.setArchive(archive);
        return this;
    }

    public Set<Inscription> getInscriptions() {
        return this.inscriptions;
    }

    public void setInscriptions(Set<Inscription> inscriptions) {
        if (this.inscriptions != null) {
            this.inscriptions.forEach(i -> i.setEleve(null));
        }
        if (inscriptions != null) {
            inscriptions.forEach(i -> i.setEleve(this));
        }
        this.inscriptions = inscriptions;
    }

    public Eleve inscriptions(Set<Inscription> inscriptions) {
        this.setInscriptions(inscriptions);
        return this;
    }

    public Eleve addInscription(Inscription inscription) {
        this.inscriptions.add(inscription);
        inscription.setEleve(this);
        return this;
    }

    public Eleve removeInscription(Inscription inscription) {
        this.inscriptions.remove(inscription);
        inscription.setEleve(null);
        return this;
    }

    public Set<Bulletin> getBulletins() {
        return this.bulletins;
    }

    public void setBulletins(Set<Bulletin> bulletins) {
        if (this.bulletins != null) {
            this.bulletins.forEach(i -> i.setEleve(null));
        }
        if (bulletins != null) {
            bulletins.forEach(i -> i.setEleve(this));
        }
        this.bulletins = bulletins;
    }

    public Eleve bulletins(Set<Bulletin> bulletins) {
        this.setBulletins(bulletins);
        return this;
    }

    public Eleve addBulletin(Bulletin bulletin) {
        this.bulletins.add(bulletin);
        bulletin.setEleve(this);
        return this;
    }

    public Eleve removeBulletin(Bulletin bulletin) {
        this.bulletins.remove(bulletin);
        bulletin.setEleve(null);
        return this;
    }

    public Set<Paiement> getPaiements() {
        return this.paiements;
    }

    public void setPaiements(Set<Paiement> paiements) {
        if (this.paiements != null) {
            this.paiements.forEach(i -> i.setEleve(null));
        }
        if (paiements != null) {
            paiements.forEach(i -> i.setEleve(this));
        }
        this.paiements = paiements;
    }

    public Eleve paiements(Set<Paiement> paiements) {
        this.setPaiements(paiements);
        return this;
    }

    public Eleve addPaiement(Paiement paiement) {
        this.paiements.add(paiement);
        paiement.setEleve(this);
        return this;
    }

    public Eleve removePaiement(Paiement paiement) {
        this.paiements.remove(paiement);
        paiement.setEleve(null);
        return this;
    }

    public Set<Absence> getAbsences() {
        return this.absences;
    }

    public void setAbsences(Set<Absence> absences) {
        if (this.absences != null) {
            this.absences.forEach(i -> i.setEleve(null));
        }
        if (absences != null) {
            absences.forEach(i -> i.setEleve(this));
        }
        this.absences = absences;
    }

    public Eleve absences(Set<Absence> absences) {
        this.setAbsences(absences);
        return this;
    }

    public Eleve addAbsence(Absence absence) {
        this.absences.add(absence);
        absence.setEleve(this);
        return this;
    }

    public Eleve removeAbsence(Absence absence) {
        this.absences.remove(absence);
        absence.setEleve(null);
        return this;
    }

    public Set<Note> getNotes() {
        return this.notes;
    }

    public void setNotes(Set<Note> notes) {
        if (this.notes != null) {
            this.notes.forEach(i -> i.setEleve(null));
        }
        if (notes != null) {
            notes.forEach(i -> i.setEleve(this));
        }
        this.notes = notes;
    }

    public Eleve notes(Set<Note> notes) {
        this.setNotes(notes);
        return this;
    }

    public Eleve addNote(Note note) {
        this.notes.add(note);
        note.setEleve(this);
        return this;
    }

    public Eleve removeNote(Note note) {
        this.notes.remove(note);
        note.setEleve(null);
        return this;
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
        if (!(o instanceof Eleve)) {
            return false;
        }
        return getId() != null && getId().equals(((Eleve) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Eleve{" +
            "id=" + getId() +
            ", matricule='" + getMatricule() + "'" +
            ", prenom='" + getPrenom() + "'" +
            ", nom='" + getNom() + "'" +
            ", sexe='" + getSexe() + "'" +
            ", datnaiss='" + getDatnaiss() + "'" +
            ", adresse='" + getAdresse() + "'" +
            ", archive='" + isArchive() + "'" +
            "}";
    }
}
