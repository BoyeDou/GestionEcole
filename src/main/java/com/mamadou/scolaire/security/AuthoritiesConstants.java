package com.mamadou.scolaire.security;

/**
 * Constants for Spring Security authorities.
 */
public final class AuthoritiesConstants {

    public static final String ADMIN = "ROLE_ADMIN";

    public static final String PROFESSEUR = "ROLE_PROFESSEUR";

    public static final String ELEVE = "ROLE_ELEVE";

    public static final String PARENT = "ROLE_PARENT";

    public static final String USER = "ROLE_USER";

    public static final String ANONYMOUS = "ROLE_ANONYMOUS";

    private AuthoritiesConstants() {}
}
