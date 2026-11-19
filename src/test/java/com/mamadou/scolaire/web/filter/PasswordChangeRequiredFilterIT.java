package com.mamadou.scolaire.web.filter;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifie que le changement de mot de passe initial est réellement obligatoire
 * cote serveur : les appels metier sont refuses tant qu'il n'a pas eu lieu.
 */
@IntegrationTest
@AutoConfigureMockMvc
class PasswordChangeRequiredFilterIT {

    private static final String LOGIN = "forced-password-user";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void businessApiIsBlockedUntilPasswordIsChanged() throws Exception {
        User user = new User();
        user.setLogin(LOGIN);
        user.setEmail(LOGIN + "@example.com");
        user.setActivated(true);
        user.setMustChangePassword(true);
        user.setPassword(passwordEncoder.encode("test"));
        userRepository.saveAndFlush(user);

        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "none").subject(LOGIN).claim("auth", "ROLE_ADMIN").build();
        Authentication auth = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        mockMvc
            .perform(get("/api/eleves").with(authentication(auth)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error").value("PASSWORD_CHANGE_REQUIRED"));

        // La consultation de son compte et le changement de mot de passe restent ouverts.
        mockMvc.perform(get("/api/account").with(authentication(auth))).andExpect(status().isOk());
    }
}
