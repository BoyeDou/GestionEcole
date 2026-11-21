package com.mamadou.scolaire.service;

import java.io.Serial;

/**
 * Mot de passe deja present dans l'historique recent.
 */
public class PasswordAlreadyUsedException extends PasswordPolicyException {

    @Serial
    private static final long serialVersionUID = 1L;

    public PasswordAlreadyUsedException() {
        super("Ce mot de passe a deja ete utilise", "passwordalreadyused");
    }
}
