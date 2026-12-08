package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mamadou.scolaire.security.StringCryptoConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;

/**
 * A Absence.
 */
@Entity
@Table(name = "absence")
@SQLDelete(sql = "UPDATE absence SET archive = true WHERE id = ?")
@SQLRestriction("archive = false")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Absence extends AbstractArchivableEntity implements Serializable {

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
    @Column(name = "dateabsence", nullable = false)
    private LocalDate dateabsence;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "motif")
    private String motif;

    @Column(name = "nbrheures")
    private Integer nbrheures;

    @Column(name = "justifiee", nullable = false)
    private boolean justifiee = false;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "motif_justification", length = 1000)
    private String motifJustification;

    @Column(name = "date_justification")
    private LocalDateTime dateJustification;

    @Column(name = "justifiee_par", length = 50)
    private String justifieePar;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "absence")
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

    public Absence id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateabsence() {
        return this.dateabsence;
    }

    public Absence dateabsence(LocalDate dateabsence) {
        this.setDateabsence(dateabsence);
        return this;
    }

    public void setDateabsence(LocalDate dateabsence) {
        this.dateabsence = dateabsence;
    }

    public String getMotif() {
        return this.motif;
    }

    public Absence motif(String motif) {
        this.setMotif(motif);
        return this;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Integer getNbrheures() {
        return this.nbrheures;
    }

    public Absence nbrheures(Integer nbrheures) {
        this.setNbrheures(nbrheures);
        return this;
    }

    public void setNbrheures(Integer nbrheures) {
        this.nbrheures = nbrheures;
    }

    public boolean isJustifiee() {
        return justifiee;
    }

    public void setJustifiee(boolean justifiee) {
        this.justifiee = justifiee;
    }

    public String getMotifJustification() {
        return motifJustification;
    }

    public void setMotifJustification(String motifJustification) {
        this.motifJustification = motifJustification;
    }

    public LocalDateTime getDateJustification() {
        return dateJustification;
    }

    public void setDateJustification(LocalDateTime dateJustification) {
        this.dateJustification = dateJustification;
    }

    public String getJustifieePar() {
        return justifieePar;
    }

    public void setJustifieePar(String justifieePar) {
        this.justifieePar = justifieePar;
    }

    public Set<AnneeScolaire> getAnneeScolaires() {
        return this.anneeScolaires;
    }

    public void setAnneeScolaires(Set<AnneeScolaire> anneeScolaires) {
        if (this.anneeScolaires != null) {
            this.anneeScolaires.forEach(i -> i.setAbsence(null));
        }
        if (anneeScolaires != null) {
            anneeScolaires.forEach(i -> i.setAbsence(this));
        }
        this.anneeScolaires = anneeScolaires;
    }

    public Absence anneeScolaires(Set<AnneeScolaire> anneeScolaires) {
        this.setAnneeScolaires(anneeScolaires);
        return this;
    }

    public Absence addAnneeScolaire(AnneeScolaire anneeScolaire) {
        this.anneeScolaires.add(anneeScolaire);
        anneeScolaire.setAbsence(this);
        return this;
    }

    public Absence removeAnneeScolaire(AnneeScolaire anneeScolaire) {
        this.anneeScolaires.remove(anneeScolaire);
        anneeScolaire.setAbsence(null);
        return this;
    }

    public Eleve getEleve() {
        return this.eleve;
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
    }

    public Absence eleve(Eleve eleve) {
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
        if (!(o instanceof Absence)) {
            return false;
        }
        return getId() != null && getId().equals(((Absence) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Absence{" +
            "id=" + getId() +
            ", dateabsence='" + getDateabsence() + "'" +
            ", motif='" + getMotif() + "'" +
            ", nbrheures=" + getNbrheures() +
            "}";
    }
}
