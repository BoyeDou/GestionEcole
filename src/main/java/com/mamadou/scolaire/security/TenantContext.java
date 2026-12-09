package com.mamadou.scolaire.security;

import java.util.Optional;

/**
 * Contexte de l'etablissement courant pour la requete en cours.
 *
 * <p>Le filtre {@link com.mamadou.scolaire.web.filter.TenantFilter} alimente ce
 * contexte a partir du claim JWT, puis le nettoie systematiquement afin de ne
 * jamais reutiliser un tenant sur le thread suivant d'un pool.</p>
 */
public final class TenantContext {

    public static final String HEADER_ETABLISSEMENT = "X-Etablissement-Id";

    private static final ThreadLocal<Long> ETABLISSEMENT = new ThreadLocal<>();

    private TenantContext() {}

    public static void set(Long etablissementId) {
        ETABLISSEMENT.set(etablissementId);
    }

    public static Optional<Long> get() {
        return Optional.ofNullable(ETABLISSEMENT.get());
    }

    public static Long require() {
        return get().orElseThrow(() -> new IllegalStateException("Aucun etablissement dans le contexte de la requete"));
    }

    public static void clear() {
        ETABLISSEMENT.remove();
    }
}
