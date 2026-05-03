package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.AbsenceTestSamples.*;
import static com.mamadou.scolaire.domain.AnneeScolaireTestSamples.*;
import static com.mamadou.scolaire.domain.EleveTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AbsenceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Absence.class);
        Absence absence1 = getAbsenceSample1();
        Absence absence2 = new Absence();
        assertThat(absence1).isNotEqualTo(absence2);

        absence2.setId(absence1.getId());
        assertThat(absence1).isEqualTo(absence2);

        absence2 = getAbsenceSample2();
        assertThat(absence1).isNotEqualTo(absence2);
    }

    @Test
    void anneeScolaireTest() {
        Absence absence = getAbsenceRandomSampleGenerator();
        AnneeScolaire anneeScolaireBack = getAnneeScolaireRandomSampleGenerator();

        absence.addAnneeScolaire(anneeScolaireBack);
        assertThat(absence.getAnneeScolaires()).containsOnly(anneeScolaireBack);
        assertThat(anneeScolaireBack.getAbsence()).isEqualTo(absence);

        absence.removeAnneeScolaire(anneeScolaireBack);
        assertThat(absence.getAnneeScolaires()).doesNotContain(anneeScolaireBack);
        assertThat(anneeScolaireBack.getAbsence()).isNull();

        absence.anneeScolaires(new HashSet<>(Set.of(anneeScolaireBack)));
        assertThat(absence.getAnneeScolaires()).containsOnly(anneeScolaireBack);
        assertThat(anneeScolaireBack.getAbsence()).isEqualTo(absence);

        absence.setAnneeScolaires(new HashSet<>());
        assertThat(absence.getAnneeScolaires()).doesNotContain(anneeScolaireBack);
        assertThat(anneeScolaireBack.getAbsence()).isNull();
    }

    @Test
    void eleveTest() {
        Absence absence = getAbsenceRandomSampleGenerator();
        Eleve eleveBack = getEleveRandomSampleGenerator();

        absence.setEleve(eleveBack);
        assertThat(absence.getEleve()).isEqualTo(eleveBack);

        absence.eleve(null);
        assertThat(absence.getEleve()).isNull();
    }
}
