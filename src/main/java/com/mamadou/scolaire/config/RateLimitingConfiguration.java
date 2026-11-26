package com.mamadou.scolaire.config;

import com.mamadou.scolaire.service.RateLimiterService;
import com.mamadou.scolaire.web.filter.RateLimitingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Enregistre le filtre de limitation de debit avant la chaine de securite.
 */
@Configuration
public class RateLimitingConfiguration {

    @Bean
    public FilterRegistrationBean<RateLimitingFilter> rateLimitingRegistration(
        RateLimiterService rateLimiter,
        @Value("${douschool.rate-limit.verification-per-minute:30}") int verificationParMinute,
        @Value("${douschool.rate-limit.authentication-per-minute:30}") int authentificationParMinute,
        @Value("${douschool.rate-limit.password-reset-per-hour:5}") int reinitialisationParHeure
    ) {
        RateLimitingFilter filtre = new RateLimitingFilter(
            rateLimiter,
            verificationParMinute,
            authentificationParMinute,
            reinitialisationParHeure
        );
        FilterRegistrationBean<RateLimitingFilter> registration = new FilterRegistrationBean<>(filtre);
        registration.addUrlPatterns("/api/public/verification/*", "/api/authenticate", "/api/account/reset-password/init");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
        return registration;
    }
}
