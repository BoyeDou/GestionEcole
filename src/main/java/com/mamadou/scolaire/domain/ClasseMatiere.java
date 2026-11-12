package com.mamadou.scolaire.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Affectation d'une matiere a une classe avec l'enseignant charge de la matiere.
 *
 * <p>Une meme matiere peut etre enseignee dans plusieurs classes par des enseignants
 * differents. Le coefficient reste porte par la matiere.</p>
 */
@Entity
@Table(name = "classe_matiere")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClasseMatiere implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private ClasseMatiereId id = new ClasseMatiereId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("classeId")
    @JoinColumn(name = "classe_id")
    @JsonIgnore
    private Classe classe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("matiereId")
    @JoinColumn(name = "matiere_id")
    @JsonIgnoreProperties(value = { "affectations" }, allowSetters = true)
    private Matiere matiere;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    @JsonIgnoreProperties(value = { "affectations" }, allowSetters = true)
    private Enseignant enseignant;

    public ClasseMatiere() {}

    public ClasseMatiere(Classe classe, Matiere matiere, Enseignant enseignant) {
        this.classe = classe;
        this.matiere = matiere;
        this.enseignant = enseignant;
        if (classe != null && classe.getId() != null && matiere != null && matiere.getId() != null) {
            this.id = new ClasseMatiereId(classe.getId(), matiere.getId());
        }
    }

    public ClasseMatiereId getId() {
        return id;
    }

    public void setId(ClasseMatiereId id) {
        this.id = id;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
        synchroniserId();
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
        synchroniserId();
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    private void synchroniserId() {
        if (classe != null && classe.getId() != null && matiere != null && matiere.getId() != null) {
            this.id = new ClasseMatiereId(classe.getId(), matiere.getId());
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClasseMatiere that)) {
            return false;
        }
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
