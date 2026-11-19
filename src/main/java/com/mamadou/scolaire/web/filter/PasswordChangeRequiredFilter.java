package com.mamadou.scolaire.web.filter;

import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Bloque les appels a l'API tant que l'utilisateur n'a pas change le mot de passe
 * initial genere par l'administration.
 *
 * <p>Seuls l'authentification, la consultation de son compte, le changement de mot
 * de passe et la reinitialisation restent accessibles. Le controle est fait cote
 * serveur : il ne peut pas etre contourne en modifiant le client Angular.</p>
 */
@Component
public class PasswordChangeRequiredFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED_PATHS = Set.of(
        "/api/authenticate",
        "/api/account",
        "/api/account/change-password",
        "/api/account/reset-password/init",
        "/api/account/reset-password/finish",
        "/api/activate"
    );

    private final UserRepository userRepository;

    public PasswordChangeRequiredFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = resolvePath(request);
        return path == null || !path.startsWith("/api");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String path = resolvePath(request);

        if (
            authentication != null &&
            authentication.isAuthenticated() &&
            !(authentication instanceof AnonymousAuthenticationToken) &&
            !ALLOWED_PATHS.contains(path)
        ) {
            boolean mustChangePassword = userRepository
                .findOneByLogin(authentication.getName())
                .map(User::isMustChangePassword)
                .orElse(false);

            if (mustChangePassword) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response
                    .getWriter()
                    .write(
                        "{\"error\":\"PASSWORD_CHANGE_REQUIRED\"," +
                            "\"message\":\"Vous devez changer votre mot de passe avant d'acceder a la plateforme.\"}"
                    );
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private String resolvePath(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        if (servletPath != null && !servletPath.isEmpty()) {
            return servletPath;
        }
        String uri = request.getRequestURI();
        if (uri == null) {
            return null;
        }
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }
}
