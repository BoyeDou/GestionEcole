package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.AbsenceTestSamples.*;
import static com.mamadou.scolaire.domain.AnneeScolaireTestSamples.*;
import static com.mamadou.scolaire.domain.BulletinTestSamples.*;
import static com.mamadou.scolaire.domain.PaiementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AnneeScolaireTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AnneeScolaire.class);
        AnneeScolaire anneeScolaire1 = getAnneeScolaireSample1();
        AnneeScolaire anneeScolaire2 = new AnneeScolaire();
        assertThat(anneeScolaire1).isNotEqualTo(anneeScolaire2);

        anneeScolaire2.setId(anneeScolaire1.getId());
        assertThat(anneeScolaire1).isEqualTo(anneeScolaire2);

        anneeScolaire2 = getAnneeScolaireSample2();
        assertThat(anneeScolaire1).isNotEqualTo(anneeScolaire2);
    }

    @Test
    void bulletinTest() {
        AnneeScolaire anneeScolaire = getAnneeScolaireRandomSampleGenerator();
        Bulletin bulletinBack = getBulletinRandomSampleGenerator();

        anneeScolaire.setBulletin(bulletinBack);
        assertThat(anneeScolaire.getBulletin()).isEqualTo(bulletinBack);

        anneeScolaire.bulletin(null);
        assertThat(anneeScolaire.getBulletin()).isNull();
    }

    @Test
    void paiementTest() {
        AnneeScolaire anneeScolaire = getAnneeScolaireRandomSampleGenerator();
        Paiement paiementBack = getPaiementRandomSampleGenerator();

        anneeScolaire.setPaiement(paiementBack);
        assertThat(anneeScolaire.getPaiement()).isEqualTo(paiementBack);

        anneeScolaire.paiement(null);
        assertThat(anneeScolaire.getPaiement()).isNull();
    }

    @Test
    void absenceTest() {
        AnneeScolaire anneeScolaire = getAnneeScolaireRandomSampleGenerator();
        Absence absenceBack = getAbsenceRandomSampleGenerator();

        anneeScolaire.setAbsence(absenceBack);
        assertThat(anneeScolaire.getAbsence()).isEqualTo(absenceBack);

        anneeScolaire.absence(null);
        assertThat(anneeScolaire.getAbsence()).isNull();
    }
}
