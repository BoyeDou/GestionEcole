package com.mamadou.scolaire.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Cle composite de l'affectation d'une matiere a une classe.
 */
@Embeddable
public class ClasseMatiereId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "classe_id")
    private Long classeId;

    @Column(name = "matiere_id")
    private Long matiereId;

    public ClasseMatiereId() {}

    public ClasseMatiereId(Long classeId, Long matiereId) {
        this.classeId = classeId;
        this.matiereId = matiereId;
    }

    public Long getClasseId() {
        return classeId;
    }

    public void setClasseId(Long classeId) {
        this.classeId = classeId;
    }

    public Long getMatiereId() {
        return matiereId;
    }

    public void setMatiereId(Long matiereId) {
        this.matiereId = matiereId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClasseMatiereId that)) {
            return false;
        }
        return Objects.equals(classeId, that.classeId) && Objects.equals(matiereId, that.matiereId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(classeId, matiereId);
    }
}
