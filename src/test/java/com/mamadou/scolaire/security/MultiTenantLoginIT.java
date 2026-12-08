package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.web.rest.vm.LoginVM;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Verifie la connexion par code etablissement.
 */
@IntegrationTest
@AutoConfigureMockMvc
class MultiTenantLoginIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void nettoyerContexte() {
        TenantContext.clear();
    }

    @Test
    void connecte_un_utilisateur_de_lecole_demandee() throws Exception {
        Etablissement ecole = new Etablissement();
        ecole.setCode("LOGIN-" + UUID.randomUUID().toString().substring(0, 8));
        ecole.setNom("Ecole login");
        ecole.setActif(true);
        ecole = etablissementRepository.saveAndFlush(ecole);

        String login = "login-" + UUID.randomUUID().toString().substring(0, 8);
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setActivated(true);
        user.setPassword(passwordEncoder.encode("test"));
        TenantContext.set(ecole.getId());
        userRepository.saveAndFlush(user);
        TenantContext.clear();

        LoginVM sansCode = new LoginVM();
        sansCode.setUsername(login);
        sansCode.setPassword("test");
        mockMvc
            .perform(post("/api/authenticate").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(sansCode)))
            .andExpect(status().isUnauthorized());

        LoginVM avecCode = new LoginVM();
        avecCode.setUsername(login);
        avecCode.setPassword("test");
        avecCode.setEtablissementCode(ecole.getCode());
        MvcResult result = mockMvc
            .perform(post("/api/authenticate").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(avecCode)))
            .andExpect(status().isOk())
            .andReturn();

        String token = objectMapper.readTree(result.getResponse().getContentAsString()).get("id_token").asText();
        Jwt jwt = jwtDecoder.decode(token);
        assertThat(((Number) jwt.getClaim("etablissementId")).longValue()).isEqualTo(ecole.getId());
    }
}
