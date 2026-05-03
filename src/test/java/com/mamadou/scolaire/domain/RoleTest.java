package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.RoleTestSamples.*;
import static com.mamadou.scolaire.domain.UtilisateurTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RoleTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Role.class);
        Role role1 = getRoleSample1();
        Role role2 = new Role();
        assertThat(role1).isNotEqualTo(role2);

        role2.setId(role1.getId());
        assertThat(role1).isEqualTo(role2);

        role2 = getRoleSample2();
        assertThat(role1).isNotEqualTo(role2);
    }

    @Test
    void utilisateurTest() {
        Role role = getRoleRandomSampleGenerator();
        Utilisateur utilisateurBack = getUtilisateurRandomSampleGenerator();

        role.addUtilisateur(utilisateurBack);
        assertThat(role.getUtilisateurs()).containsOnly(utilisateurBack);
        assertThat(utilisateurBack.getRole()).isEqualTo(role);

        role.removeUtilisateur(utilisateurBack);
        assertThat(role.getUtilisateurs()).doesNotContain(utilisateurBack);
        assertThat(utilisateurBack.getRole()).isNull();

        role.utilisateurs(new HashSet<>(Set.of(utilisateurBack)));
        assertThat(role.getUtilisateurs()).containsOnly(utilisateurBack);
        assertThat(utilisateurBack.getRole()).isEqualTo(role);

        role.setUtilisateurs(new HashSet<>());
        assertThat(role.getUtilisateurs()).doesNotContain(utilisateurBack);
        assertThat(utilisateurBack.getRole()).isNull();
    }
}
