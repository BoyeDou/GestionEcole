package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.security.SecurityUtils.AUTHORITIES_CLAIM;
import static com.mamadou.scolaire.security.SecurityUtils.ETABLISSEMENT_ID_CLAIM;
import static com.mamadou.scolaire.security.SecurityUtils.JWT_ALGORITHM;
import static com.mamadou.scolaire.security.SecurityUtils.USER_ID_CLAIM;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.security.DomainUserDetailsService.UserWithId;
import com.mamadou.scolaire.security.TenantContext;
import com.mamadou.scolaire.security.UserNotActivatedException;
import com.mamadou.scolaire.service.LoginAttemptService;
import com.mamadou.scolaire.service.LoginAttemptService.LoginAttemptResult;
import com.mamadou.scolaire.web.rest.vm.LoginVM;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

/**
 * Controller to authenticate users.
 */
@RestController
@RequestMapping("/api")
public class AuthenticateController {

    private static final Logger LOG = LoggerFactory.getLogger(AuthenticateController.class);
    private static final String ETABLISSEMENT_PAR_DEFAUT = "DOUSCHOOL";

    private final JwtEncoder jwtEncoder;

    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds:0}")
    private long tokenValidityInSeconds;

    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds-for-remember-me:0}")
    private long tokenValidityInSecondsForRememberMe;

    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final LoginAttemptService loginAttemptService;
    private final ObjectProvider<EtablissementRepository> etablissementRepositoryProvider;

    public AuthenticateController(
        JwtEncoder jwtEncoder,
        AuthenticationManagerBuilder authenticationManagerBuilder,
        LoginAttemptService loginAttemptService,
        ObjectProvider<EtablissementRepository> etablissementRepositoryProvider
    ) {
        this.jwtEncoder = jwtEncoder;
        this.authenticationManagerBuilder = authenticationManagerBuilder;
        this.loginAttemptService = loginAttemptService;
        this.etablissementRepositoryProvider = etablissementRepositoryProvider;
    }

    @PostMapping("/authenticate")
    public ResponseEntity<?> authorize(@Valid @RequestBody LoginVM loginVM, HttpServletRequest request) {
        Optional<Long> lockRemaining = loginAttemptService.lockRemainingSeconds(loginVM.getUsername());
        if (lockRemaining.isPresent()) {
            return lockedResponse(lockRemaining.orElseThrow());
        }

        String code = codeEtablissement(loginVM, request);
        Optional<Etablissement> etablissement = resoudreEtablissement(code);
        if (etablissement.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginError("BAD_CREDENTIALS", null, 0, null));
        }

        TenantContext.set(etablissement.orElseThrow().getId());
        try {
            var authenticationToken = new UsernamePasswordAuthenticationToken(loginVM.getUsername(), loginVM.getPassword());

            try {
                var authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
                loginAttemptService.resetAttempts(loginVM.getUsername());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                String jwt = this.createToken(authentication, loginVM.isRememberMe());
                var httpHeaders = new HttpHeaders();
                httpHeaders.setBearerAuth(jwt);
                return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
            } catch (AuthenticationException exception) {
                if (isAccountDeactivated(exception)) {
                    LOG.debug("Tentative de connexion sur un compte desactive : {}", loginVM.getUsername());
                    return deactivatedResponse();
                }

                LoginAttemptResult result = loginAttemptService.registerFailure(loginVM.getUsername());
                if (result.locked()) {
                    return lockedResponse(result.retryAfterSeconds());
                }
                if (result.tracked()) {
                    LOG.debug(
                        "Identifiants invalides pour {} : {} tentative(s) restante(s)",
                        loginVM.getUsername(),
                        result.remainingAttempts()
                    );
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        new LoginError("BAD_CREDENTIALS", result.remainingAttempts(), 0, null)
                    );
                }
                LOG.debug("Identifiants invalides pour un compte inconnu : {}", loginVM.getUsername());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginError("BAD_CREDENTIALS", null, 0, null));
            }
        } finally {
            TenantContext.clear();
        }
    }

    private String codeEtablissement(LoginVM loginVM, HttpServletRequest request) {
        if (loginVM.getEtablissementCode() != null && !loginVM.getEtablissementCode().isBlank()) {
            return loginVM.getEtablissementCode().trim();
        }
        String serveur = request.getServerName();
        if (serveur != null) {
            String premier = serveur.split("\\.")[0];
            if (!premier.isBlank() && !"localhost".equalsIgnoreCase(premier) && !premier.matches("\\d+")) {
                return premier;
            }
        }
        return ETABLISSEMENT_PAR_DEFAUT;
    }

    private Optional<Etablissement> resoudreEtablissement(String code) {
        EtablissementRepository repository = etablissementRepositoryProvider.getIfAvailable();
        if (repository == null) {
            // Contexte de test MVC reduit, sans couche JPA : l'ecole par defaut suffit.
            Etablissement defaut = new Etablissement();
            defaut.setId(1L);
            return Optional.of(defaut);
        }
        return repository.findByCodeIgnoreCase(code).filter(Etablissement::isActif);
    }

    private boolean isAccountDeactivated(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof UserNotActivatedException || current instanceof DisabledException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private ResponseEntity<LoginError> deactivatedResponse() {
        return ResponseEntity.status(HttpStatus.LOCKED).body(
            new LoginError(
                "ACCOUNT_DISABLED",
                0,
                0,
                "Votre compte a ete desactive par l'administration. Contactez l'administrateur ou la direction."
            )
        );
    }

    private ResponseEntity<LoginError> lockedResponse(long retryAfterSeconds) {
        long minutes = Math.max(1, (retryAfterSeconds + 59) / 60);
        return ResponseEntity.status(HttpStatus.LOCKED).body(
            new LoginError(
                "ACCOUNT_TEMPORARILY_LOCKED",
                0,
                retryAfterSeconds,
                "Compte temporairement bloque apres plusieurs echecs. Reessayez dans " + minutes + " minute(s)."
            )
        );
    }

    /**
     * {@code GET /authenticate} : check if the user is authenticated.
     *
     * @return the {@link ResponseEntity} with status {@code 204 (No Content)},
     * or with status {@code 401 (Unauthorized)} if not authenticated.
     */
    @GetMapping("/authenticate")
    public ResponseEntity<Void> isAuthenticated(Principal principal) {
        LOG.debug("REST request to check if the current user is authenticated");
        return ResponseEntity.status(principal == null ? HttpStatus.UNAUTHORIZED : HttpStatus.NO_CONTENT).build();
    }

    public String createToken(Authentication authentication, boolean rememberMe) {
        String authorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(" "));

        var now = Instant.now();
        Instant validity;
        if (rememberMe) {
            validity = now.plus(this.tokenValidityInSecondsForRememberMe, ChronoUnit.SECONDS);
        } else {
            validity = now.plus(this.tokenValidityInSeconds, ChronoUnit.SECONDS);
        }

        // @formatter:off
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
            .issuedAt(now)
            .expiresAt(validity)
            .subject(authentication.getName())
            .claim(AUTHORITIES_CLAIM, authorities);
        if (authentication.getPrincipal() instanceof UserWithId user) {
            builder.claim(USER_ID_CLAIM, user.getId());
            if (user.getEtablissementId() != null) {
                builder.claim(ETABLISSEMENT_ID_CLAIM, user.getEtablissementId());
            }
        }

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, builder.build())).getTokenValue();
    }

    public record LoginError(String code, Integer remainingAttempts, long retryAfterSeconds, String message) {}

    /**
     * Object to return as body in JWT Authentication.
     */
    static class JWTToken {

        private String idToken;

        JWTToken(String idToken) {
            this.idToken = idToken;
        }

        @JsonProperty("id_token")
        String getIdToken() {
            return idToken;
        }

        void setIdToken(String idToken) {
            this.idToken = idToken;
        }
    }
}
