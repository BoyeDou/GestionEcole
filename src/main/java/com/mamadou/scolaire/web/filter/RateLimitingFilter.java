package com.mamadou.scolaire.web.filter;

import com.mamadou.scolaire.service.RateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Applique une limitation de debit aux endpoints sensibles accessibles sans authentification.
 */
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(RateLimitingFilter.class);

    private static final String VERIFICATION_PREFIX = "/api/public/verification";

    private static final String AUTHENTICATION_PATH = "/api/authenticate";

    private static final String RESET_PASSWORD_PATH = "/api/account/reset-password/init";

    private final RateLimiterService rateLimiter;

    private final int verificationParMinute;

    private final int authentificationParMinute;

    private final int reinitialisationParHeure;

    public RateLimitingFilter(
        RateLimiterService rateLimiter,
        int verificationParMinute,
        int authentificationParMinute,
        int reinitialisationParHeure
    ) {
        this.rateLimiter = rateLimiter;
        this.verificationParMinute = verificationParMinute;
        this.authentificationParMinute = authentificationParMinute;
        this.reinitialisationParHeure = reinitialisationParHeure;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String chemin = request.getRequestURI().substring(request.getContextPath().length());
        Politique politique = politique(chemin);
        if (politique != null) {
            String ip = adresseIp(request);
            RateLimiterService.Resultat resultat = rateLimiter.autoriser(
                politique.cle() + ":" + ip,
                politique.maximum(),
                politique.fenetre()
            );
            if (!resultat.autorise()) {
                LOG.debug("Limite de debit atteinte pour {} ({})", politique.cle(), ip);
                response.setStatus(429);
                response.setCharacterEncoding("UTF-8");
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setHeader("Retry-After", String.valueOf(resultat.retryAfterSeconds()));
                response
                    .getWriter()
                    .write(
                        "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Trop de requetes. Reessayez dans quelques instants.\"}"
                    );
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private Politique politique(String chemin) {
        if (verificationParMinute > 0 && chemin.startsWith(VERIFICATION_PREFIX)) {
            return new Politique("verification", verificationParMinute, Duration.ofMinutes(1));
        }
        if (authentificationParMinute > 0 && AUTHENTICATION_PATH.equals(chemin)) {
            return new Politique("authentification", authentificationParMinute, Duration.ofMinutes(1));
        }
        if (reinitialisationParHeure > 0 && RESET_PASSWORD_PATH.equals(chemin)) {
            return new Politique("reinitialisation", reinitialisationParHeure, Duration.ofHours(1));
        }
        return null;
    }

    private String adresseIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private record Politique(String cle, int maximum, Duration fenetre) {}
}
