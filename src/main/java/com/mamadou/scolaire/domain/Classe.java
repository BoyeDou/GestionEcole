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
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.TenantId;

/**
 * A Classe.
 */
@Entity
@Table(name = "classe")
@SQLDelete(sql = "UPDATE classe SET archive = true WHERE id = ?")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Classe extends AbstractArchivableEntity implements Serializable {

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
    @Column(name = "nomclasse", nullable = false)
    private String nomclasse;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "classe", cascade = CascadeType.ALL, orphanRemoval = true)
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Set<ClasseMatiere> matieres = new HashSet<>();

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

    public Set<ClasseMatiere> getMatieres() {
        return this.matieres;
    }

    public void setMatieres(Set<ClasseMatiere> matieres) {
        if (this.matieres != null) {
            this.matieres.forEach(affectation -> affectation.setClasse(null));
        }
        this.matieres = matieres == null ? new HashSet<>() : matieres;
        this.matieres.forEach(affectation -> affectation.setClasse(this));
    }

    public Classe matieres(Set<ClasseMatiere> matieres) {
        this.setMatieres(matieres);
        return this;
    }

    public Classe addMatiere(ClasseMatiere affectation) {
        this.matieres.add(affectation);
        affectation.setClasse(this);
        return this;
    }

    public Classe removeMatiere(ClasseMatiere affectation) {
        this.matieres.remove(affectation);
        affectation.setClasse(null);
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
