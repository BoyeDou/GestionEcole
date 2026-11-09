package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.ClasseTestSamples.*;
import static com.mamadou.scolaire.domain.EnseignantTestSamples.*;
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
    void classeTest() {
        Matiere matiere = getMatiereRandomSampleGenerator();
        Classe classeBack = getClasseRandomSampleGenerator();

        matiere.addClasse(classeBack);
        assertThat(matiere.getClasses()).containsOnly(classeBack);
        assertThat(classeBack.getMatieres()).containsOnly(matiere);

        matiere.removeClasse(classeBack);
        assertThat(matiere.getClasses()).doesNotContain(classeBack);
        assertThat(classeBack.getMatieres()).doesNotContain(matiere);

        matiere.classes(new HashSet<>(Set.of(classeBack)));
        assertThat(matiere.getClasses()).containsOnly(classeBack);
        assertThat(classeBack.getMatieres()).containsOnly(matiere);

        matiere.setClasses(new HashSet<>());
        assertThat(matiere.getClasses()).doesNotContain(classeBack);
        assertThat(classeBack.getMatieres()).doesNotContain(matiere);
    }

    @Test
    void enseignantTest() {
        Matiere matiere = getMatiereRandomSampleGenerator();
        Enseignant enseignantBack = getEnseignantRandomSampleGenerator();

        matiere.setEnseignant(enseignantBack);
        assertThat(matiere.getEnseignant()).isEqualTo(enseignantBack);

        matiere.enseignant(null);
        assertThat(matiere.getEnseignant()).isNull();
    }
}
