package com.mamadou.scolaire.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

/**
 * Donnees de creation ou de modification d'un etablissement.
 *
 * <p>Le code est l'identifiant fonctionnel utilise au login et pour le
 * sous-domaine ; il est unique, sans tenir compte de la casse.</p>
 */
public record EtablissementDTO(
    Long id,
    @NotBlank @Size(max = 50) String code,
    @NotBlank @Size(max = 150) String nom,
    @Size(max = 255) String adresse,
    @Size(max = 30) String telephone,
    @Size(max = 254) String email,
    @Size(max = 256) String logoUrl,
    Boolean actif
) implements Serializable {}
