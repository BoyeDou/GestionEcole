package com.mamadou.scolaire.security.jwt;

import com.mamadou.scolaire.service.LoginAttemptService;
import java.util.Optional;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Fournit un service de tentatives de connexion simule pour le contexte minimal
 * des tests JWT (qui ne charge ni la couche repository ni le cache).
 */
@TestConfiguration
public class LoginAttemptTestConfiguration {

    @Bean
    public LoginAttemptService loginAttemptService() {
        LoginAttemptService service = Mockito.mock(LoginAttemptService.class);
        Mockito.when(service.lockRemainingSeconds(Mockito.anyString())).thenReturn(Optional.empty());
        Mockito.when(service.registerFailure(Mockito.anyString())).thenReturn(LoginAttemptService.LoginAttemptResult.untracked());
        return service;
    }
}
