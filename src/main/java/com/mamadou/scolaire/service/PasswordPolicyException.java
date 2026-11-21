package com.mamadou.scolaire.service;

import java.io.Serial;

/**
 * Exception de base des regles de mot de passe. Elle porte la cle de traduction
 * utilisee par la couche web pour construire la reponse d'erreur.
 */
public class PasswordPolicyException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String errorKey;

    protected PasswordPolicyException(String message, String errorKey) {
        super(message);
        this.errorKey = errorKey;
    }

    public String getErrorKey() {
        return errorKey;
    }
}
