package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Matiere.
 */
@Entity
@Table(name = "matiere")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Matiere implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "nommatiere", nullable = false)
    private String nommatiere;

    @Column(name = "coefficient")
    private Integer coefficient;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "matieres")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "matieres", "inscriptions" }, allowSetters = true)
    private Set<Classe> classes = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "matieres" }, allowSetters = true)
    private Enseignant enseignant;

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

    public Set<Classe> getClasses() {
        return this.classes;
    }

    public void setClasses(Set<Classe> classes) {
        if (this.classes != null) {
            this.classes.forEach(classe -> classe.getMatieres().remove(this));
        }
        this.classes = classes == null ? new HashSet<>() : classes;
        this.classes.forEach(classe -> classe.getMatieres().add(this));
    }

    public Matiere classes(Set<Classe> classes) {
        this.setClasses(classes);
        return this;
    }

    public Matiere addClasse(Classe classe) {
        this.classes.add(classe);
        classe.getMatieres().add(this);
        return this;
    }

    public Matiere removeClasse(Classe classe) {
        this.classes.remove(classe);
        classe.getMatieres().remove(this);
        return this;
    }

    public Enseignant getEnseignant() {
        return this.enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Matiere enseignant(Enseignant enseignant) {
        this.setEnseignant(enseignant);
        return this;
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
