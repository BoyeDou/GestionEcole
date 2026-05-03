package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Note.
 */
@Entity
@Table(name = "note")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Note implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "valeur", nullable = false)
    private Double valeur;

    @Column(name = "typenote")
    private String typenote;

    @Column(name = "datenote")
    private LocalDate datenote;

    @Column(name = "semestre")
    private Integer semestre;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "note")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "matiere", "note", "inscription" }, allowSetters = true)
    private Set<Classe> classes = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "inscriptions", "bulletins", "paiements", "absences", "notes" }, allowSetters = true)
    private Eleve eleve;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Note id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getValeur() {
        return this.valeur;
    }

    public Note valeur(Double valeur) {
        this.setValeur(valeur);
        return this;
    }

    public void setValeur(Double valeur) {
        this.valeur = valeur;
    }

    public String getTypenote() {
        return this.typenote;
    }

    public Note typenote(String typenote) {
        this.setTypenote(typenote);
        return this;
    }

    public void setTypenote(String typenote) {
        this.typenote = typenote;
    }

    public LocalDate getDatenote() {
        return this.datenote;
    }

    public Note datenote(LocalDate datenote) {
        this.setDatenote(datenote);
        return this;
    }

    public void setDatenote(LocalDate datenote) {
        this.datenote = datenote;
    }

    public Integer getSemestre() {
        return this.semestre;
    }

    public Note semestre(Integer semestre) {
        this.setSemestre(semestre);
        return this;
    }

    public void setSemestre(Integer semestre) {
        this.semestre = semestre;
    }

    public Set<Classe> getClasses() {
        return this.classes;
    }

    public void setClasses(Set<Classe> classes) {
        if (this.classes != null) {
            this.classes.forEach(i -> i.setNote(null));
        }
        if (classes != null) {
            classes.forEach(i -> i.setNote(this));
        }
        this.classes = classes;
    }

    public Note classes(Set<Classe> classes) {
        this.setClasses(classes);
        return this;
    }

    public Note addClasse(Classe classe) {
        this.classes.add(classe);
        classe.setNote(this);
        return this;
    }

    public Note removeClasse(Classe classe) {
        this.classes.remove(classe);
        classe.setNote(null);
        return this;
    }

    public Eleve getEleve() {
        return this.eleve;
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
    }

    public Note eleve(Eleve eleve) {
        this.setEleve(eleve);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Note)) {
            return false;
        }
        return getId() != null && getId().equals(((Note) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Note{" +
            "id=" + getId() +
            ", valeur=" + getValeur() +
            ", typenote='" + getTypenote() + "'" +
            ", datenote='" + getDatenote() + "'" +
            ", semestre=" + getSemestre() +
            "}";
    }
}
