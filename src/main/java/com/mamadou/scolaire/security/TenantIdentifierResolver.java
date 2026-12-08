package com.mamadou.scolaire.security;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Resout l'etablissement courant pour Hibernate.
 *
 * <p>Le contexte est alimente par le JWT. En l'absence de contexte (appels
 * publics, taches systeme, tests), l'ecole par defaut est utilisee afin de
 * conserver le fonctionnement des QR codes et des jeux de donnees existants.
 * La gestion du super-administrateur multi-ecoles sera ajoutee en phase 3.</p>
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<Long> {

    public static final Long ETABLISSEMENT_PAR_DEFAUT = 1L;

    @Override
    public Long resolveCurrentTenantIdentifier() {
        return TenantContext.get().orElse(ETABLISSEMENT_PAR_DEFAUT);
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return false;
    }
}
