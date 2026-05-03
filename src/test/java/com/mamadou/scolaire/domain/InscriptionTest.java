package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.ClasseTestSamples.*;
import static com.mamadou.scolaire.domain.EleveTestSamples.*;
import static com.mamadou.scolaire.domain.InscriptionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InscriptionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Inscription.class);
        Inscription inscription1 = getInscriptionSample1();
        Inscription inscription2 = new Inscription();
        assertThat(inscription1).isNotEqualTo(inscription2);

        inscription2.setId(inscription1.getId());
        assertThat(inscription1).isEqualTo(inscription2);

        inscription2 = getInscriptionSample2();
        assertThat(inscription1).isNotEqualTo(inscription2);
    }

    @Test
    void classeTest() {
        Inscription inscription = getInscriptionRandomSampleGenerator();
        Classe classeBack = getClasseRandomSampleGenerator();

        inscription.addClasse(classeBack);
        assertThat(inscription.getClasses()).containsOnly(classeBack);
        assertThat(classeBack.getInscription()).isEqualTo(inscription);

        inscription.removeClasse(classeBack);
        assertThat(inscription.getClasses()).doesNotContain(classeBack);
        assertThat(classeBack.getInscription()).isNull();

        inscription.classes(new HashSet<>(Set.of(classeBack)));
        assertThat(inscription.getClasses()).containsOnly(classeBack);
        assertThat(classeBack.getInscription()).isEqualTo(inscription);

        inscription.setClasses(new HashSet<>());
        assertThat(inscription.getClasses()).doesNotContain(classeBack);
        assertThat(classeBack.getInscription()).isNull();
    }

    @Test
    void eleveTest() {
        Inscription inscription = getInscriptionRandomSampleGenerator();
        Eleve eleveBack = getEleveRandomSampleGenerator();

        inscription.setEleve(eleveBack);
        assertThat(inscription.getEleve()).isEqualTo(eleveBack);

        inscription.eleve(null);
        assertThat(inscription.getEleve()).isNull();
    }
}
