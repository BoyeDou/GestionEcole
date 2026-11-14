package com.mamadou.scolaire.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Etat de publication des bulletins pour un semestre donne.
 *
 * <p>Les bulletins d'un semestre ne sont visibles par les eleves et les parents
 * qu'apres publication par la direction ou l'administrateur.</p>
 */
@Entity
@Table(name = "bulletin_publication")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class BulletinPublication implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(1)
    @Max(2)
    @Column(name = "semestre", nullable = false, unique = true)
    private Integer semestre;

    @NotNull
    @Column(name = "publie", nullable = false)
    private Boolean publie = false;

    @Column(name = "date_publication")
    private LocalDateTime datePublication;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getSemestre() {
        return semestre;
    }

    public void setSemestre(Integer semestre) {
        this.semestre = semestre;
    }

    public Boolean getPublie() {
        return publie;
    }

    public void setPublie(Boolean publie) {
        this.publie = publie == null ? false : publie;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(LocalDateTime datePublication) {
        this.datePublication = datePublication;
    }
}
