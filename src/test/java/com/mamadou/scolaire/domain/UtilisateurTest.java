package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.EnseignantTestSamples.*;
import static com.mamadou.scolaire.domain.RoleTestSamples.*;
import static com.mamadou.scolaire.domain.UtilisateurTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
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
    void enseignantTest() {
        Utilisateur utilisateur = getUtilisateurRandomSampleGenerator();
        Enseignant enseignantBack = getEnseignantRandomSampleGenerator();

        utilisateur.addEnseignant(enseignantBack);
        assertThat(utilisateur.getEnseignants()).containsOnly(enseignantBack);
        assertThat(enseignantBack.getUtilisateur()).isEqualTo(utilisateur);

        utilisateur.removeEnseignant(enseignantBack);
        assertThat(utilisateur.getEnseignants()).doesNotContain(enseignantBack);
        assertThat(enseignantBack.getUtilisateur()).isNull();

        utilisateur.enseignants(new HashSet<>(Set.of(enseignantBack)));
        assertThat(utilisateur.getEnseignants()).containsOnly(enseignantBack);
        assertThat(enseignantBack.getUtilisateur()).isEqualTo(utilisateur);

        utilisateur.setEnseignants(new HashSet<>());
        assertThat(utilisateur.getEnseignants()).doesNotContain(enseignantBack);
        assertThat(enseignantBack.getUtilisateur()).isNull();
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
