package com.mamadou.scolaire.service;

import java.io.Serial;

/**
 * Mot de passe refuse par la politique de securite.
 */
public class WeakPasswordException extends PasswordPolicyException {

    @Serial
    private static final long serialVersionUID = 1L;

    public WeakPasswordException() {
        super(
            "Le mot de passe doit contenir au moins 12 caracteres, une lettre et un chiffre, sans votre identifiant ou votre nom",
            "weakpassword"
        );
    }
}
