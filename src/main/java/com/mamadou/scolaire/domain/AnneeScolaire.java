package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.TenantId;

/**
 * A AnneeScolaire.
 */
@Entity
@Table(name = "annee_scolaire")
@SQLDelete(sql = "UPDATE annee_scolaire SET archive = true WHERE id = ?")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AnneeScolaire extends AbstractArchivableEntity implements Serializable {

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
    @Column(name = "datedebut", nullable = false)
    private LocalDate datedebut;

    @NotNull
    @Column(name = "datefin", nullable = false)
    private LocalDate datefin;

    @Column(name = "libelle")
    private String libelle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "anneeScolaires", "eleve" }, allowSetters = true)
    private Bulletin bulletin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "anneeScolaires", "eleve" }, allowSetters = true)
    private Paiement paiement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "anneeScolaires", "eleve" }, allowSetters = true)
    private Absence absence;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public AnneeScolaire id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDatedebut() {
        return this.datedebut;
    }

    public AnneeScolaire datedebut(LocalDate datedebut) {
        this.setDatedebut(datedebut);
        return this;
    }

    public void setDatedebut(LocalDate datedebut) {
        this.datedebut = datedebut;
    }

    public LocalDate getDatefin() {
        return this.datefin;
    }

    public AnneeScolaire datefin(LocalDate datefin) {
        this.setDatefin(datefin);
        return this;
    }

    public void setDatefin(LocalDate datefin) {
        this.datefin = datefin;
    }

    public String getLibelle() {
        return this.libelle;
    }

    public AnneeScolaire libelle(String libelle) {
        this.setLibelle(libelle);
        return this;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public Bulletin getBulletin() {
        return this.bulletin;
    }

    public void setBulletin(Bulletin bulletin) {
        this.bulletin = bulletin;
    }

    public AnneeScolaire bulletin(Bulletin bulletin) {
        this.setBulletin(bulletin);
        return this;
    }

    public Paiement getPaiement() {
        return this.paiement;
    }

    public void setPaiement(Paiement paiement) {
        this.paiement = paiement;
    }

    public AnneeScolaire paiement(Paiement paiement) {
        this.setPaiement(paiement);
        return this;
    }

    public Absence getAbsence() {
        return this.absence;
    }

    public void setAbsence(Absence absence) {
        this.absence = absence;
    }

    public AnneeScolaire absence(Absence absence) {
        this.setAbsence(absence);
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
        if (!(o instanceof AnneeScolaire)) {
            return false;
        }
        return getId() != null && getId().equals(((AnneeScolaire) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AnneeScolaire{" +
            "id=" + getId() +
            ", datedebut='" + getDatedebut() + "'" +
            ", datefin='" + getDatefin() + "'" +
            ", libelle='" + getLibelle() + "'" +
            "}";
    }
}
