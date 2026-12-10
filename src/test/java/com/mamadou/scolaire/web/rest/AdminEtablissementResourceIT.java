package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.TenantContext;
import com.mamadou.scolaire.security.TenantIdentifierResolver;
import com.mamadou.scolaire.web.rest.vm.LoginVM;
import java.util.Map;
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
 * Verifie l'administration des etablissements par le super-administrateur.
 */
@IntegrationTest
@AutoConfigureMockMvc
class AdminEtablissementResourceIT {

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
    void le_super_admin_cree_puis_modifie_une_ecole() throws Exception {
        String token = tokenSuperAdmin();
        String code = "NEW-" + UUID.randomUUID().toString().substring(0, 8);

        MvcResult creation = mockMvc
            .perform(
                post("/api/admin/etablissements")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(dto(code, "Nouvelle ecole", true))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.code").value(code.toUpperCase()))
            .andExpect(jsonPath("$.actif").value(true))
            .andReturn();

        long id = objectMapper.readTree(creation.getResponse().getContentAsString()).get("id").asLong();

        mockMvc
            .perform(
                put("/api/admin/etablissements/" + id)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(dto(code, "Ecole renommee", true))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nom").value("Ecole renommee"))
            .andExpect(jsonPath("$.adresse").value("Dakar"));

        MvcResult liste = mockMvc
            .perform(get("/api/admin/etablissements").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
        assertThat(liste.getResponse().getContentAsString()).contains("Ecole renommee");
    }

    @Test
    void refuse_un_code_deja_utilise_meme_avec_une_casse_differente() throws Exception {
        String token = tokenSuperAdmin();
        String code = "DUP-" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc
            .perform(
                post("/api/admin/etablissements")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(dto(code, "Ecole A", true))
            )
            .andExpect(status().isCreated());

        mockMvc
            .perform(
                post("/api/admin/etablissements")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(dto(code.toLowerCase(), "Ecole B", true))
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    void desactive_une_ecole_et_bloque_ses_connexions() throws Exception {
        String token = tokenSuperAdmin();
        Etablissement ecole = creerEcole("OFF-" + UUID.randomUUID().toString().substring(0, 8));
        String login = "off-" + UUID.randomUUID().toString().substring(0, 8);
        creerUtilisateur(ecole, login);

        mockMvc.perform(authentifier(login, ecole.getCode())).andExpect(status().isOk());

        mockMvc
            .perform(
                put("/api/admin/etablissements/" + ecole.getId())
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(dto(ecole.getCode(), ecole.getNom(), false))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.actif").value(false));

        mockMvc.perform(authentifier(login, ecole.getCode())).andExpect(status().isUnauthorized());
    }

    @Test
    void refuse_de_desactiver_lecole_par_defaut() throws Exception {
        String token = tokenSuperAdmin();

        mockMvc
            .perform(
                put("/api/admin/etablissements/1")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(dto("DOUSCHOOL", "Dou School", false))
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    void refuse_un_utilisateur_ordinaire() throws Exception {
        String login = "ordinaire-" + UUID.randomUUID().toString().substring(0, 8);
        creerUtilisateur(null, login);
        String token = connecter(login, null);

        mockMvc.perform(get("/api/admin/etablissements").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
    }

    @Test
    void refuse_un_administrateur_qui_nest_pas_super_admin() throws Exception {
        String login = "admin-" + UUID.randomUUID().toString().substring(0, 8);
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setActivated(true);
        user.setLangKey("fr");
        user.setPassword(passwordEncoder.encode("test"));
        user.setAuthorities(
            Set.of(
                authorityRepository.findById(AuthoritiesConstants.ADMIN).orElseThrow(),
                authorityRepository.findById(AuthoritiesConstants.USER).orElseThrow()
            )
        );
        TenantContext.set(TenantIdentifierResolver.ETABLISSEMENT_PAR_DEFAUT);
        userRepository.saveAndFlush(user);
        TenantContext.clear();
        String token = connecter(login, null);

        mockMvc.perform(get("/api/admin/etablissements").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
    }

    private String dto(String code, String nom, boolean actif) throws Exception {
        return objectMapper.writeValueAsString(Map.of("code", code, "nom", nom, "adresse", "Dakar", "actif", actif));
    }

    private Etablissement creerEcole(String code) {
        Etablissement ecole = new Etablissement();
        ecole.setCode(code);
        ecole.setNom("Ecole " + code);
        ecole.setActif(true);
        return etablissementRepository.saveAndFlush(ecole);
    }

    private void creerUtilisateur(Etablissement ecole, String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setActivated(true);
        user.setLangKey("fr");
        user.setPassword(passwordEncoder.encode("test"));
        TenantContext.set(ecole == null ? TenantIdentifierResolver.ETABLISSEMENT_PAR_DEFAUT : ecole.getId());
        userRepository.saveAndFlush(user);
        TenantContext.clear();
    }

    private String tokenSuperAdmin() throws Exception {
        String login = "super-" + UUID.randomUUID().toString().substring(0, 8);
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setActivated(true);
        user.setLangKey("fr");
        user.setPassword(passwordEncoder.encode("test"));
        Set<Authority> authorities = Set.of(
            authorityRepository.findById(AuthoritiesConstants.ADMIN).orElseThrow(),
            authorityRepository.findById(AuthoritiesConstants.SUPER_ADMIN).orElseThrow(),
            authorityRepository.findById(AuthoritiesConstants.USER).orElseThrow()
        );
        user.setAuthorities(authorities);
        TenantContext.set(TenantIdentifierResolver.ETABLISSEMENT_PAR_DEFAUT);
        userRepository.saveAndFlush(user);
        TenantContext.clear();
        return connecter(login, null);
    }

    private String connecter(String login, String code) throws Exception {
        MvcResult result = mockMvc.perform(authentifier(login, code)).andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id_token").asText();
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder authentifier(
        String login,
        String code
    ) throws Exception {
        LoginVM loginVM = new LoginVM();
        loginVM.setUsername(login);
        loginVM.setPassword("test");
        loginVM.setEtablissementCode(code);
        return post("/api/authenticate").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsBytes(loginVM));
    }
}
