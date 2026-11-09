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
 * A Classe.
 */
@Entity
@Table(name = "classe")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Classe implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "nomclasse", nullable = false)
    private String nomclasse;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "classe_matiere",
        joinColumns = @JoinColumn(name = "classe_id"),
        inverseJoinColumns = @JoinColumn(name = "matiere_id")
    )
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "classes", "enseignant" }, allowSetters = true)
    private Set<Matiere> matieres = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "classe")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "classe", "eleve" }, allowSetters = true)
    private Set<Inscription> inscriptions = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Classe id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomclasse() {
        return this.nomclasse;
    }

    public Classe nomclasse(String nomclasse) {
        this.setNomclasse(nomclasse);
        return this;
    }

    public void setNomclasse(String nomclasse) {
        this.nomclasse = nomclasse;
    }

    public Set<Matiere> getMatieres() {
        return this.matieres;
    }

    public void setMatieres(Set<Matiere> matieres) {
        if (this.matieres != null) {
            this.matieres.forEach(matiere -> matiere.getClasses().remove(this));
        }
        this.matieres = matieres == null ? new HashSet<>() : matieres;
        this.matieres.forEach(matiere -> matiere.getClasses().add(this));
    }

    public Classe matieres(Set<Matiere> matieres) {
        this.setMatieres(matieres);
        return this;
    }

    public Classe addMatiere(Matiere matiere) {
        this.matieres.add(matiere);
        matiere.getClasses().add(this);
        return this;
    }

    public Classe removeMatiere(Matiere matiere) {
        this.matieres.remove(matiere);
        matiere.getClasses().remove(this);
        return this;
    }

    public Set<Inscription> getInscriptions() {
        return this.inscriptions;
    }

    public void setInscriptions(Set<Inscription> inscriptions) {
        if (this.inscriptions != null) {
            this.inscriptions.forEach(inscription -> inscription.setClasse(null));
        }
        this.inscriptions = inscriptions == null ? new HashSet<>() : inscriptions;
        this.inscriptions.forEach(inscription -> inscription.setClasse(this));
    }

    public Classe inscriptions(Set<Inscription> inscriptions) {
        this.setInscriptions(inscriptions);
        return this;
    }

    public Classe addInscription(Inscription inscription) {
        this.inscriptions.add(inscription);
        inscription.setClasse(this);
        return this;
    }

    public Classe removeInscription(Inscription inscription) {
        this.inscriptions.remove(inscription);
        inscription.setClasse(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Classe)) {
            return false;
        }
        return getId() != null && getId().equals(((Classe) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Classe{" +
            "id=" + getId() +
            ", nomclasse='" + getNomclasse() + "'" +
            "}";
    }
}
