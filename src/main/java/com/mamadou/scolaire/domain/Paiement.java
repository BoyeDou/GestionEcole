package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mamadou.scolaire.security.StringCryptoConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.TenantId;

/**
 * A Paiement.
 */
@Entity
@Table(name = "paiement")
@SQLDelete(
    sql = "UPDATE paiement SET annule = true, date_annulation = CURRENT_TIMESTAMP, motif_annulation = 'Suppression logique' WHERE id = ?"
)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Paiement implements Serializable {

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
    @Column(name = "montant", nullable = false)
    private Double montant;

    @NotNull
    @Column(name = "datepaiement", nullable = false)
    private LocalDate datepaiement;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "modepaiement")
    private String modepaiement;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "libelle")
    private String libelle;

    /** Code de la facture payee (INSCRIPTION, MENSUALITE_10, ...). */
    @Column(name = "facture", length = 50)
    private String facture;

    /** Le paiement est conserve mais n'est plus compte dans les totaux. */
    @Column(name = "annule", nullable = false)
    private boolean annule = false;

    @Column(name = "motif_annulation", length = 500)
    private String motifAnnulation;

    @Column(name = "date_annulation")
    private Instant dateAnnulation;

    @Column(name = "annule_par", length = 50)
    private String annulePar;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "paiement")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "bulletin", "paiement", "absence" }, allowSetters = true)
    private Set<AnneeScolaire> anneeScolaires = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "inscriptions", "bulletins", "paiements", "absences", "notes" }, allowSetters = true)
    private Eleve eleve;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Paiement id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getMontant() {
        return this.montant;
    }

    public Paiement montant(Double montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(Double montant) {
        this.montant = montant;
    }

    public LocalDate getDatepaiement() {
        return this.datepaiement;
    }

    public Paiement datepaiement(LocalDate datepaiement) {
        this.setDatepaiement(datepaiement);
        return this;
    }

    public void setDatepaiement(LocalDate datepaiement) {
        this.datepaiement = datepaiement;
    }

    public String getModepaiement() {
        return this.modepaiement;
    }

    public Paiement modepaiement(String modepaiement) {
        this.setModepaiement(modepaiement);
        return this;
    }

    public void setModepaiement(String modepaiement) {
        this.modepaiement = modepaiement;
    }

    public String getLibelle() {
        return this.libelle;
    }

    public Paiement libelle(String libelle) {
        this.setLibelle(libelle);
        return this;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getFacture() {
        return this.facture;
    }

    public Paiement facture(String facture) {
        this.setFacture(facture);
        return this;
    }

    public void setFacture(String facture) {
        this.facture = facture;
    }

    public boolean isAnnule() {
        return this.annule;
    }

    public void setAnnule(boolean annule) {
        this.annule = annule;
    }

    public Paiement annule(boolean annule) {
        this.setAnnule(annule);
        return this;
    }

    public String getMotifAnnulation() {
        return this.motifAnnulation;
    }

    public void setMotifAnnulation(String motifAnnulation) {
        this.motifAnnulation = motifAnnulation;
    }

    public Instant getDateAnnulation() {
        return this.dateAnnulation;
    }

    public void setDateAnnulation(Instant dateAnnulation) {
        this.dateAnnulation = dateAnnulation;
    }

    public String getAnnulePar() {
        return this.annulePar;
    }

    public void setAnnulePar(String annulePar) {
        this.annulePar = annulePar;
    }

    public Set<AnneeScolaire> getAnneeScolaires() {
        return this.anneeScolaires;
    }

    public void setAnneeScolaires(Set<AnneeScolaire> anneeScolaires) {
        if (this.anneeScolaires != null) {
            this.anneeScolaires.forEach(i -> i.setPaiement(null));
        }
        if (anneeScolaires != null) {
            anneeScolaires.forEach(i -> i.setPaiement(this));
        }
        this.anneeScolaires = anneeScolaires;
    }

    public Paiement anneeScolaires(Set<AnneeScolaire> anneeScolaires) {
        this.setAnneeScolaires(anneeScolaires);
        return this;
    }

    public Paiement addAnneeScolaire(AnneeScolaire anneeScolaire) {
        this.anneeScolaires.add(anneeScolaire);
        anneeScolaire.setPaiement(this);
        return this;
    }

    public Paiement removeAnneeScolaire(AnneeScolaire anneeScolaire) {
        this.anneeScolaires.remove(anneeScolaire);
        anneeScolaire.setPaiement(null);
        return this;
    }

    public Eleve getEleve() {
        return this.eleve;
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
    }

    public Paiement eleve(Eleve eleve) {
        this.setEleve(eleve);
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
        if (!(o instanceof Paiement)) {
            return false;
        }
        return getId() != null && getId().equals(((Paiement) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Paiement{" +
            "id=" + getId() +
            ", montant=" + getMontant() +
            ", datepaiement='" + getDatepaiement() + "'" +
            ", modepaiement='" + getModepaiement() + "'" +
            ", libelle='" + getLibelle() + "'" +
            ", facture='" + getFacture() + "'" +
            ", annule='" + isAnnule() + "'" +
            "}";
    }
}
