package com.mamadou.scolaire.web.filter;

import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.security.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Alimente le contexte multi-etablissement a partir du jeton JWT.
 *
 * <p>Le filtre s'execute apres la chaine Spring Security (ordre 0, apres -100)
 * afin que le principal JWT soit disponible. Le contexte est systematiquement
 * nettoye pour eviter toute fuite entre deux requetes d'un meme thread.</p>
 */
@Component
@Order(0)
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException
    {
        TenantContext.clear();
        SecurityUtils.getCurrentEtablissementId().ifPresent(TenantContext::set);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (estSuperAdmin(authentication)) {
            String entete = request.getHeader(TenantContext.HEADER_ETABLISSEMENT);
            if (entete != null && !entete.isBlank()) {
                try {
                    long etablissement = Long.parseLong(entete.trim());
                    if (etablissement > 0) {
                        TenantContext.set(etablissement);
                    }
                } catch (NumberFormatException exception) {
                    // En-tete invalide : on conserve l'etablissement du jeton.
                }
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private boolean estSuperAdmin(Authentication authentication) {
        return (
            authentication != null &&
            authentication
                .getAuthorities()
                .stream()
                .anyMatch(authority -> AuthoritiesConstants.SUPER_ADMIN.equals(authority.getAuthority()))
        );
    }
}
