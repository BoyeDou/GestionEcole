package com.mamadou.scolaire.security;

/**
 * Constants for Spring Security authorities.
 */
public final class AuthoritiesConstants {

    public static final String ADMIN = "ROLE_ADMIN";
    public static final String SUPER_ADMIN = "ROLE_SUPER_ADMIN";

    /**
     * Profil direction : memes droits que l'administrateur sur la gestion scolaire et la
     * gestion des comptes (hors comptes administrateur et attribution de ce role),
     * sans acces aux menus Entites et Administration.
     */
    public static final String DIRECTION = "ROLE_DIRECTION";

    public static final String PROFESSEUR = "ROLE_PROFESSEUR";

    public static final String ELEVE = "ROLE_ELEVE";

    public static final String PARENT = "ROLE_PARENT";

    public static final String USER = "ROLE_USER";

    public static final String ANONYMOUS = "ROLE_ANONYMOUS";

    private AuthoritiesConstants() {}
}
