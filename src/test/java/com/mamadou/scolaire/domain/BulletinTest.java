package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.AnneeScolaireTestSamples.*;
import static com.mamadou.scolaire.domain.BulletinTestSamples.*;
import static com.mamadou.scolaire.domain.EleveTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BulletinTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Bulletin.class);
        Bulletin bulletin1 = getBulletinSample1();
        Bulletin bulletin2 = new Bulletin();
        assertThat(bulletin1).isNotEqualTo(bulletin2);

        bulletin2.setId(bulletin1.getId());
        assertThat(bulletin1).isEqualTo(bulletin2);

        bulletin2 = getBulletinSample2();
        assertThat(bulletin1).isNotEqualTo(bulletin2);
    }

    @Test
    void anneeScolaireTest() {
        Bulletin bulletin = getBulletinRandomSampleGenerator();
        AnneeScolaire anneeScolaireBack = getAnneeScolaireRandomSampleGenerator();

        bulletin.addAnneeScolaire(anneeScolaireBack);
        assertThat(bulletin.getAnneeScolaires()).containsOnly(anneeScolaireBack);
        assertThat(anneeScolaireBack.getBulletin()).isEqualTo(bulletin);

        bulletin.removeAnneeScolaire(anneeScolaireBack);
        assertThat(bulletin.getAnneeScolaires()).doesNotContain(anneeScolaireBack);
        assertThat(anneeScolaireBack.getBulletin()).isNull();

        bulletin.anneeScolaires(new HashSet<>(Set.of(anneeScolaireBack)));
        assertThat(bulletin.getAnneeScolaires()).containsOnly(anneeScolaireBack);
        assertThat(anneeScolaireBack.getBulletin()).isEqualTo(bulletin);

        bulletin.setAnneeScolaires(new HashSet<>());
        assertThat(bulletin.getAnneeScolaires()).doesNotContain(anneeScolaireBack);
        assertThat(anneeScolaireBack.getBulletin()).isNull();
    }

    @Test
    void eleveTest() {
        Bulletin bulletin = getBulletinRandomSampleGenerator();
        Eleve eleveBack = getEleveRandomSampleGenerator();

        bulletin.setEleve(eleveBack);
        assertThat(bulletin.getEleve()).isEqualTo(eleveBack);

        bulletin.eleve(null);
        assertThat(bulletin.getEleve()).isNull();
    }
}
