package com.mamadou.scolaire.config;

import static org.springframework.security.config.Customizer.withDefaults;

import com.mamadou.scolaire.security.*;
import com.mamadou.scolaire.web.filter.PasswordChangeRequiredFilter;
import com.mamadou.scolaire.web.filter.SpaWebFilter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import tech.jhipster.config.JHipsterConstants;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfiguration {

    private final Environment env;

    private final JHipsterProperties jHipsterProperties;

    private final PasswordChangeRequiredFilter passwordChangeRequiredFilter;

    public SecurityConfiguration(
        Environment env,
        JHipsterProperties jHipsterProperties,
        ObjectProvider<PasswordChangeRequiredFilter> passwordChangeRequiredFilterProvider
    ) {
        this.env = env;
        this.jHipsterProperties = jHipsterProperties;
        this.passwordChangeRequiredFilter = passwordChangeRequiredFilterProvider.getIfAvailable();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http.cors(withDefaults())
            .csrf(csrf -> csrf.disable())
            .addFilterAfter(new SpaWebFilter(jHipsterProperties.getSecurity().getContentSecurityPolicy()), BasicAuthenticationFilter.class)
            .headers(headers -> {
                headers
                    .contentSecurityPolicy(csp -> csp.policyDirectives(jHipsterProperties.getSecurity().getContentSecurityPolicy()))
                    .frameOptions(FrameOptionsConfig::deny)
                    .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                    .permissionsPolicyHeader(permissions ->
                        permissions.policy(
                            "camera=(), fullscreen=(self), geolocation=(), gyroscope=(), magnetometer=(), microphone=(), midi=(), payment=(), sync-xhr=()"
                        )
                    );
                if (env.acceptsProfiles(Profiles.of("prod"))) {
                    headers.httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000));
                }
            })
            .authorizeHttpRequests(authz ->
                // prettier-ignore
                authz
                    .requestMatchers("/index.html", "/*.js", "/*.txt", "/*.json", "/*.map", "/*.css").permitAll()
                    .requestMatchers("/*.ico", "/*.png", "/*.svg", "/*.webapp").permitAll()
                    .requestMatchers("/content/**").permitAll()
                    .requestMatchers("/resources/**").permitAll()
                    .requestMatchers("/swagger-ui/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/authenticate").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/authenticate").permitAll()
                    // Les comptes sont crees uniquement par un administrateur ou la direction.
                    .requestMatchers("/api/register")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers("/api/activate").permitAll()
                    .requestMatchers("/api/account/reset-password/init").permitAll()
                    .requestMatchers("/api/account/reset-password/finish").permitAll()
                    // Gestion des comptes : ouverte a l'administrateur et a la direction
                    // (la direction ne peut ni gerer les comptes admin ni attribuer ce role).
                    .requestMatchers("/api/admin/users/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers("/api/admin/**").hasAuthority(AuthoritiesConstants.ADMIN)
                    // Chaque utilisateur connecte gere son propre compte (profil, mot de passe).
                    .requestMatchers("/api/account/**").authenticated()
                    // Tout utilisateur authentifie peut consulter son etablissement courant.
                    .requestMatchers(HttpMethod.GET, "/api/etablissements/current").authenticated()
                    // La liste des etablissements est reservee au super-administrateur.
                    .requestMatchers(HttpMethod.GET, "/api/etablissements").hasAuthority(AuthoritiesConstants.SUPER_ADMIN)
                    // Les notifications internes sont accessibles a tout utilisateur authentifie.
                    .requestMatchers("/api/notifications/**").authenticated()
                    // Les annonces sont accessibles a tout utilisateur authentifie (lecture).
                    .requestMatchers(HttpMethod.GET, "/api/annonces/**").authenticated()
                    // La verification publique des documents est accessible sans authentification.
                    .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()
                    // La messagerie interne est accessible a tout utilisateur authentifie.
                    .requestMatchers("/api/messages/**").authenticated()
                    // Le professeur, l'admin et la direction peuvent saisir une note depuis leur espace.
                    .requestMatchers(HttpMethod.POST, "/api/mon-espace/notes")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION, AuthoritiesConstants.PROFESSEUR)
                    // Le professeur, l'admin et la direction peuvent saisir ou supprimer une absence.
                    .requestMatchers(HttpMethod.POST, "/api/mon-espace/absences")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION, AuthoritiesConstants.PROFESSEUR)
                    .requestMatchers(HttpMethod.DELETE, "/api/mon-espace/absences/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION, AuthoritiesConstants.PROFESSEUR)
                    .requestMatchers("/api/mon-espace/**")
                        .hasAnyAuthority(
                            AuthoritiesConstants.ADMIN,
                            AuthoritiesConstants.DIRECTION,
                            AuthoritiesConstants.PROFESSEUR,
                            AuthoritiesConstants.ELEVE,
                            AuthoritiesConstants.PARENT
                        )
                    // Gestion scolaire : l'administrateur et la direction.
                    // Les eleves, parents et professeurs passent par /api/mon-espace qui filtre les donnees.
                    .requestMatchers(HttpMethod.GET, "/api/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers(HttpMethod.POST, "/api/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers(HttpMethod.PUT, "/api/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers(HttpMethod.PATCH, "/api/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers(HttpMethod.DELETE, "/api/**")
                        .hasAnyAuthority(AuthoritiesConstants.ADMIN, AuthoritiesConstants.DIRECTION)
                    .requestMatchers("/api/**").authenticated()
                    .requestMatchers("/v3/api-docs/**").hasAuthority(AuthoritiesConstants.ADMIN)
                    .requestMatchers("/management/health").permitAll()
                    .requestMatchers("/management/health/**").permitAll()
                    .requestMatchers("/management/info").permitAll()
                    .requestMatchers("/management/prometheus").permitAll()
                    .requestMatchers("/management/**").hasAuthority(AuthoritiesConstants.ADMIN)
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions ->
                exceptions
                    .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                    .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()));
        if (env.acceptsProfiles(Profiles.of(JHipsterConstants.SPRING_PROFILE_DEVELOPMENT))) {
            http.authorizeHttpRequests(authz -> authz.requestMatchers("/h2-console/**").permitAll());
        }
        if (passwordChangeRequiredFilter != null) {
            http.addFilterAfter(passwordChangeRequiredFilter, BearerTokenAuthenticationFilter.class);
        }
        return http.build();
    }
}
