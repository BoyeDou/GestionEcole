package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.User;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Politique de mot de passe de la plateforme.
 *
 * <p>Exigences : au moins 12 caracteres, au moins une lettre et un chiffre,
 * pas de mot de passe courant, pas de reference a l'identifiant ou au nom.
 * Les trois derniers mots de passe sont refuses par {@link UserService}.</p>
 */
@Service
public class PasswordPolicyService {

    public static final int MIN_LENGTH = 12;

    private static final Set<String> COMMON_PASSWORDS = Set.of(
        "passer123",
        "password",
        "password123",
        "123456789012",
        "1234567890123",
        "azertyuiop",
        "qwertyuiop",
        "motdepasse",
        "motdepasse123",
        "douschool",
        "douschool123",
        "admin123",
        "administrateur"
    );

    public void validate(String password, User user) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw weakPassword();
        }
        if (password.chars().noneMatch(Character::isLetter) || password.chars().noneMatch(Character::isDigit)) {
            throw weakPassword();
        }

        String lowerPassword = password.toLowerCase(Locale.ROOT);
        if (COMMON_PASSWORDS.contains(lowerPassword)) {
            throw weakPassword();
        }

        for (String value : List.of(nullToEmpty(user.getLogin()), nullToEmpty(user.getFirstName()), nullToEmpty(user.getLastName()))) {
            String lowerValue = value.toLowerCase(Locale.ROOT);
            if (lowerValue.length() >= 3 && lowerPassword.contains(lowerValue)) {
                throw weakPassword();
            }
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private WeakPasswordException weakPassword() {
        return new WeakPasswordException();
    }
}
