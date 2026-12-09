package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.domain.User;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.repository.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifie la reinitialisation de mot de passe et l'activation d'un compte
 * appartenant a une ecole autre que l'ecole par defaut.
 */
@IntegrationTest
@AutoConfigureMockMvc
class MultiTenantPasswordResetIT {

    @Autowired
    private MockMvc mockMvc;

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
    void reinitialise_le_mot_de_passe_d_un_compte_d_une_autre_ecole() throws Exception {
        Etablissement ecole = creerEcole();
        String login = "reset-" + UUID.randomUUID().toString().substring(0, 8);
        String email = login + "@example.com";
        creerUtilisateur(ecole, login, email, true, null);

        mockMvc
            .perform(
                post("/api/account/reset-password/init")
                    .param("etablissementCode", ecole.getCode())
                    .contentType(MediaType.TEXT_PLAIN)
                    .content(email)
            )
            .andExpect(status().isOk());

        User reinitialise = lire(ecole, login);
        assertThat(reinitialise.getResetKey()).isNotNull();
        assertThat(reinitialise.getResetDate()).isNotNull();
    }

    @Test
    void retrouve_un_compte_sans_code_etablissement() throws Exception {
        Etablissement ecole = creerEcole();
        String login = "sanscode-" + UUID.randomUUID().toString().substring(0, 8);
        String email = login + "@example.com";
        creerUtilisateur(ecole, login, email, true, null);

        mockMvc.perform(post("/api/account/reset-password/init").content(email)).andExpect(status().isOk());

        assertThat(lire(ecole, login).getResetKey()).isNotNull();
    }

    @Test
    void active_un_compte_d_une_autre_ecole() throws Exception {
        Etablissement ecole = creerEcole();
        String login = "actif-" + UUID.randomUUID().toString().substring(0, 8);
        String cle = UUID.randomUUID().toString().substring(0, 20);
        creerUtilisateur(ecole, login, login + "@example.com", false, cle);

        mockMvc.perform(get("/api/activate?key={cle}", cle)).andExpect(status().isOk());

        User active = lire(ecole, login);
        assertThat(active.isActivated()).isTrue();
        assertThat(active.getActivationKey()).isNull();
    }

    private Etablissement creerEcole() {
        Etablissement ecole = new Etablissement();
        ecole.setCode("PW-" + UUID.randomUUID().toString().substring(0, 8));
        ecole.setNom("Ecole mot de passe");
        ecole.setActif(true);
        return etablissementRepository.saveAndFlush(ecole);
    }

    private void creerUtilisateur(Etablissement ecole, String login, String email, boolean active, String activationKey) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(email);
        user.setActivated(active);
        user.setActivationKey(activationKey);
        user.setLangKey("fr");
        user.setPassword(passwordEncoder.encode("test"));
        TenantContext.set(ecole.getId());
        userRepository.saveAndFlush(user);
        TenantContext.clear();
    }

    private User lire(Etablissement ecole, String login) {
        TenantContext.set(ecole.getId());
        try {
            return userRepository.findOneByLogin(login).orElseThrow();
        } finally {
            TenantContext.clear();
        }
    }
}
