package com.mamadou.scolaire.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.io.Serializable;

/**
 * Base commune aux entites archivable.
 *
 * <p>La suppression logique positionne {@code archive = true} : la ligne reste
 * en base pour la tracabilite, mais elle est masquee des listes et des
 * traitements courants.</p>
 */
@MappedSuperclass
public abstract class AbstractArchivableEntity implements Serializable {

    @Column(name = "archive", nullable = false)
    private boolean archive = false;

    public boolean isArchive() {
        return archive;
    }

    public void setArchive(boolean archive) {
        this.archive = archive;
    }
}
