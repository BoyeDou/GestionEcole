package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.ClasseTestSamples.*;
import static com.mamadou.scolaire.domain.InscriptionTestSamples.*;
import static com.mamadou.scolaire.domain.MatiereTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ClasseTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Classe.class);
        Classe classe1 = getClasseSample1();
        Classe classe2 = new Classe();
        assertThat(classe1).isNotEqualTo(classe2);

        classe2.setId(classe1.getId());
        assertThat(classe1).isEqualTo(classe2);

        classe2 = getClasseSample2();
        assertThat(classe1).isNotEqualTo(classe2);
    }

    @Test
    void matieresTest() {
        Classe classe = getClasseRandomSampleGenerator();
        Matiere matiereBack = getMatiereRandomSampleGenerator();

        classe.addMatiere(matiereBack);
        assertThat(classe.getMatieres()).containsOnly(matiereBack);
        assertThat(matiereBack.getClasses()).containsOnly(classe);

        classe.removeMatiere(matiereBack);
        assertThat(classe.getMatieres()).doesNotContain(matiereBack);
        assertThat(matiereBack.getClasses()).doesNotContain(classe);

        classe.matieres(new HashSet<>(Set.of(matiereBack)));
        assertThat(classe.getMatieres()).containsOnly(matiereBack);
        assertThat(matiereBack.getClasses()).containsOnly(classe);

        classe.setMatieres(new HashSet<>());
        assertThat(classe.getMatieres()).doesNotContain(matiereBack);
        assertThat(matiereBack.getClasses()).doesNotContain(classe);
    }

    @Test
    void inscriptionsTest() {
        Classe classe = getClasseRandomSampleGenerator();
        Inscription inscriptionBack = getInscriptionRandomSampleGenerator();

        classe.addInscription(inscriptionBack);
        assertThat(classe.getInscriptions()).containsOnly(inscriptionBack);
        assertThat(inscriptionBack.getClasse()).isEqualTo(classe);

        classe.removeInscription(inscriptionBack);
        assertThat(classe.getInscriptions()).doesNotContain(inscriptionBack);
        assertThat(inscriptionBack.getClasse()).isNull();

        classe.inscriptions(new HashSet<>(Set.of(inscriptionBack)));
        assertThat(classe.getInscriptions()).containsOnly(inscriptionBack);
        assertThat(inscriptionBack.getClasse()).isEqualTo(classe);

        classe.setInscriptions(new HashSet<>());
        assertThat(classe.getInscriptions()).doesNotContain(inscriptionBack);
        assertThat(inscriptionBack.getClasse()).isNull();
    }
}
