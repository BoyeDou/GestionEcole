package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mamadou.scolaire.security.StringCryptoConverter;
import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;

/**
 * A Bulletin.
 */
@Entity
@Table(name = "bulletin")
@SQLDelete(sql = "UPDATE bulletin SET archive = true WHERE id = ?")
@SQLRestriction("archive = false")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Bulletin extends AbstractArchivableEntity implements Serializable {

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

    @Column(name = "semestre")
    private Integer semestre;

    @Column(name = "moyenne")
    private Double moyenne;

    @Column(name = "rang")
    private Integer rang;

    @Convert(converter = StringCryptoConverter.class)
    @Column(name = "appreciation")
    private String appreciation;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "bulletin")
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

    public Bulletin id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getSemestre() {
        return this.semestre;
    }

    public Bulletin semestre(Integer semestre) {
        this.setSemestre(semestre);
        return this;
    }

    public void setSemestre(Integer semestre) {
        this.semestre = semestre;
    }

    public Double getMoyenne() {
        return this.moyenne;
    }

    public Bulletin moyenne(Double moyenne) {
        this.setMoyenne(moyenne);
        return this;
    }

    public void setMoyenne(Double moyenne) {
        this.moyenne = moyenne;
    }

    public Integer getRang() {
        return this.rang;
    }

    public Bulletin rang(Integer rang) {
        this.setRang(rang);
        return this;
    }

    public void setRang(Integer rang) {
        this.rang = rang;
    }

    public String getAppreciation() {
        return this.appreciation;
    }

    public Bulletin appreciation(String appreciation) {
        this.setAppreciation(appreciation);
        return this;
    }

    public void setAppreciation(String appreciation) {
        this.appreciation = appreciation;
    }

    public Set<AnneeScolaire> getAnneeScolaires() {
        return this.anneeScolaires;
    }

    public void setAnneeScolaires(Set<AnneeScolaire> anneeScolaires) {
        if (this.anneeScolaires != null) {
            this.anneeScolaires.forEach(i -> i.setBulletin(null));
        }
        if (anneeScolaires != null) {
            anneeScolaires.forEach(i -> i.setBulletin(this));
        }
        this.anneeScolaires = anneeScolaires;
    }

    public Bulletin anneeScolaires(Set<AnneeScolaire> anneeScolaires) {
        this.setAnneeScolaires(anneeScolaires);
        return this;
    }

    public Bulletin addAnneeScolaire(AnneeScolaire anneeScolaire) {
        this.anneeScolaires.add(anneeScolaire);
        anneeScolaire.setBulletin(this);
        return this;
    }

    public Bulletin removeAnneeScolaire(AnneeScolaire anneeScolaire) {
        this.anneeScolaires.remove(anneeScolaire);
        anneeScolaire.setBulletin(null);
        return this;
    }

    public Eleve getEleve() {
        return this.eleve;
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
    }

    public Bulletin eleve(Eleve eleve) {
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
        if (!(o instanceof Bulletin)) {
            return false;
        }
        return getId() != null && getId().equals(((Bulletin) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Bulletin{" +
            "id=" + getId() +
            ", semestre=" + getSemestre() +
            ", moyenne=" + getMoyenne() +
            ", rang=" + getRang() +
            ", appreciation='" + getAppreciation() + "'" +
            "}";
    }
}
