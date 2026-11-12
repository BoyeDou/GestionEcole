package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.ClasseTestSamples.*;
import static com.mamadou.scolaire.domain.MatiereTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MatiereTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Matiere.class);
        Matiere matiere1 = getMatiereSample1();
        Matiere matiere2 = new Matiere();
        assertThat(matiere1).isNotEqualTo(matiere2);

        matiere2.setId(matiere1.getId());
        assertThat(matiere1).isEqualTo(matiere2);

        matiere2 = getMatiereSample2();
        assertThat(matiere1).isNotEqualTo(matiere2);
    }

    @Test
    void affectationsTest() {
        Matiere matiere = getMatiereRandomSampleGenerator();
        Classe classe = getClasseRandomSampleGenerator();
        ClasseMatiere affectation = new ClasseMatiere(classe, matiere, null);

        matiere.setAffectations(new HashSet<>(Set.of(affectation)));
        assertThat(matiere.getAffectations()).containsOnly(affectation);
        assertThat(affectation.getMatiere()).isEqualTo(matiere);

        matiere.setAffectations(new HashSet<>());
        assertThat(matiere.getAffectations()).isEmpty();
    }
}
