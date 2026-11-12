package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.ClasseTestSamples.*;
import static com.mamadou.scolaire.domain.EnseignantTestSamples.*;
import static com.mamadou.scolaire.domain.MatiereTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EnseignantTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Enseignant.class);
        Enseignant enseignant1 = getEnseignantSample1();
        Enseignant enseignant2 = new Enseignant();
        assertThat(enseignant1).isNotEqualTo(enseignant2);

        enseignant2.setId(enseignant1.getId());
        assertThat(enseignant1).isEqualTo(enseignant2);

        enseignant2 = getEnseignantSample2();
        assertThat(enseignant1).isNotEqualTo(enseignant2);
    }

    @Test
    void affectationsTest() {
        Enseignant enseignant = getEnseignantRandomSampleGenerator();
        Classe classe = getClasseRandomSampleGenerator();
        Matiere matiere = getMatiereRandomSampleGenerator();
        ClasseMatiere affectation = new ClasseMatiere(classe, matiere, enseignant);

        enseignant.setAffectations(new HashSet<>(Set.of(affectation)));
        assertThat(enseignant.getAffectations()).containsOnly(affectation);
        assertThat(affectation.getEnseignant()).isEqualTo(enseignant);

        enseignant.setAffectations(new HashSet<>());
        assertThat(enseignant.getAffectations()).isEmpty();
    }
}
