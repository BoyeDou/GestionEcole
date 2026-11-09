package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.RoleTestSamples.*;
import static com.mamadou.scolaire.domain.UtilisateurTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class UtilisateurTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Utilisateur.class);
        Utilisateur utilisateur1 = getUtilisateurSample1();
        Utilisateur utilisateur2 = new Utilisateur();
        assertThat(utilisateur1).isNotEqualTo(utilisateur2);

        utilisateur2.setId(utilisateur1.getId());
        assertThat(utilisateur1).isEqualTo(utilisateur2);

        utilisateur2 = getUtilisateurSample2();
        assertThat(utilisateur1).isNotEqualTo(utilisateur2);
    }

    @Test
    void roleTest() {
        Utilisateur utilisateur = getUtilisateurRandomSampleGenerator();
        Role roleBack = getRoleRandomSampleGenerator();

        utilisateur.setRole(roleBack);
        assertThat(utilisateur.getRole()).isEqualTo(roleBack);

        utilisateur.role(null);
        assertThat(utilisateur.getRole()).isNull();
    }
}
