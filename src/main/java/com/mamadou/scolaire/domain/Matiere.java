package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.TenantId;

/**
 * A Matiere.
 */
@Entity
@Table(name = "matiere")
@SQLDelete(sql = "UPDATE matiere SET archive = true WHERE id = ?")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Matiere extends AbstractArchivableEntity implements Serializable {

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
    @Column(name = "nommatiere", nullable = false)
    private String nommatiere;

    @NotNull
    @Min(value = 1, message = "Le coefficient doit etre compris entre 1 et 6")
    @Max(value = 6, message = "Le coefficient doit etre compris entre 1 et 6")
    @Column(name = "coefficient")
    private Integer coefficient;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "matiere", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<ClasseMatiere> affectations = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Matiere id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNommatiere() {
        return this.nommatiere;
    }

    public Matiere nommatiere(String nommatiere) {
        this.setNommatiere(nommatiere);
        return this;
    }

    public void setNommatiere(String nommatiere) {
        this.nommatiere = nommatiere;
    }

    public Integer getCoefficient() {
        return this.coefficient;
    }

    public Matiere coefficient(Integer coefficient) {
        this.setCoefficient(coefficient);
        return this;
    }

    public void setCoefficient(Integer coefficient) {
        this.coefficient = coefficient;
    }

    public Set<ClasseMatiere> getAffectations() {
        return this.affectations;
    }

    public void setAffectations(Set<ClasseMatiere> affectations) {
        if (this.affectations != null) {
            this.affectations.forEach(affectation -> affectation.setMatiere(null));
        }
        this.affectations = affectations == null ? new HashSet<>() : affectations;
        this.affectations.forEach(affectation -> affectation.setMatiere(this));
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
        if (!(o instanceof Matiere)) {
            return false;
        }
        return getId() != null && getId().equals(((Matiere) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Matiere{" +
            "id=" + getId() +
            ", nommatiere='" + getNommatiere() + "'" +
            ", coefficient=" + getCoefficient() +
            "}";
    }
}
