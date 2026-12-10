package com.mamadou.scolaire.service;

import java.io.Serial;

/**
 * Erreur metier lors de la gestion d'un etablissement.
 *
 * <p>Le service reste independant de la couche web : la ressource traduit
 * cette exception en reponse HTTP 400 avec une cle d'erreur.</p>
 */
public class EtablissementInvalideException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String errorKey;

    public EtablissementInvalideException(String message, String errorKey) {
        super(message);
        this.errorKey = errorKey;
    }

    public String getErrorKey() {
        return errorKey;
    }
}
