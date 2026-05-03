package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.ClasseTestSamples.*;
import static com.mamadou.scolaire.domain.InscriptionTestSamples.*;
import static com.mamadou.scolaire.domain.MatiereTestSamples.*;
import static com.mamadou.scolaire.domain.NoteTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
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
    void matiereTest() {
        Classe classe = getClasseRandomSampleGenerator();
        Matiere matiereBack = getMatiereRandomSampleGenerator();

        classe.setMatiere(matiereBack);
        assertThat(classe.getMatiere()).isEqualTo(matiereBack);

        classe.matiere(null);
        assertThat(classe.getMatiere()).isNull();
    }

    @Test
    void noteTest() {
        Classe classe = getClasseRandomSampleGenerator();
        Note noteBack = getNoteRandomSampleGenerator();

        classe.setNote(noteBack);
        assertThat(classe.getNote()).isEqualTo(noteBack);

        classe.note(null);
        assertThat(classe.getNote()).isNull();
    }

    @Test
    void inscriptionTest() {
        Classe classe = getClasseRandomSampleGenerator();
        Inscription inscriptionBack = getInscriptionRandomSampleGenerator();

        classe.setInscription(inscriptionBack);
        assertThat(classe.getInscription()).isEqualTo(inscriptionBack);

        classe.inscription(null);
        assertThat(classe.getInscription()).isNull();
    }
}
