package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Authority;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.AuthorityRepository;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.web.rest.vm.LoginVM;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Verifie la bascule d'etablissement du super-administrateur.
 */
@IntegrationTest
@AutoConfigureMockMvc
class SuperAdminIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void nettoyerContexte() {
        TenantContext.clear();
    }

    @Test
    void le_super_admin_peut_choisir_un_etablissement() throws Exception {
        Etablissement ecoleB = new Etablissement();
        ecoleB.setCode("SUPER-" + UUID.randomUUID().toString().substring(0, 8));
        ecoleB.setNom("Ecole super");
        ecoleB.setActif(true);
        ecoleB = etablissementRepository.saveAndFlush(ecoleB);

        String loginSuper = "super-" + UUID.randomUUID().toString().substring(0, 8);
        creerUtilisateur(loginSuper, Set.of(AuthoritiesConstants.SUPER_ADMIN, AuthoritiesConstants.USER));

        String token = connecter(loginSuper, null);

        MvcResult liste = mockMvc
            .perform(get("/api/etablissements").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
        List<?> etablissements = objectMapper.readValue(liste.getResponse().getContentAsString(), List.class);
        assertThat(etablissements).isNotEmpty();

        mockMvc
            .perform(
                get("/api/etablissements/current")
                    .header("Authorization", "Bearer " + token)
                    .header(TenantContext.HEADER_ETABLISSEMENT, ecoleB.getId())
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(ecoleB.getCode()));

        mockMvc
            .perform(get("/api/etablissements/current").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("DOUSCHOOL"));
    }

    @Test
    void un_utilisateur_ordinaire_ne_peut_pas_changer_detablissement() throws Exception {
        String login = "normal-" + UUID.randomUUID().toString().substring(0, 8);
        creerUtilisateur(login, Set.of(AuthoritiesConstants.USER));
        String token = connecter(login, null);

        mockMvc.perform(get("/api/etablissements").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());

        mockMvc
            .perform(
                get("/api/etablissements/current")
                    .header("Authorization", "Bearer " + token)
                    .header(TenantContext.HEADER_ETABLISSEMENT, 999L)
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("DOUSCHOOL"));
    }

    private void creerUtilisateur(String login, Set<String> autorites) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setActivated(true);
        user.setPassword(passwordEncoder.encode("test"));
        Set<Authority> authorities = new java.util.HashSet<>();
        for (String autorite : autorites) {
            authorities.add(authorityRepository.findById(autorite).orElseThrow());
        }
        user.setAuthorities(authorities);
        TenantContext.set(TenantIdentifierResolver.ETABLISSEMENT_PAR_DEFAUT);
        userRepository.saveAndFlush(user);
        TenantContext.clear();
    }

    private String connecter(String login, String code) throws Exception {
        LoginVM loginVM = new LoginVM();
        loginVM.setUsername(login);
        loginVM.setPassword("test");
        loginVM.setEtablissementCode(code);
        MvcResult result = mockMvc
            .perform(post("/api/authenticate").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(loginVM)))
            .andExpect(status().isOk())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id_token").asText();
    }
}
