package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.AnneeScolaireTestSamples.*;
import static com.mamadou.scolaire.domain.EleveTestSamples.*;
import static com.mamadou.scolaire.domain.PaiementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PaiementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Paiement.class);
        Paiement paiement1 = getPaiementSample1();
        Paiement paiement2 = new Paiement();
        assertThat(paiement1).isNotEqualTo(paiement2);

        paiement2.setId(paiement1.getId());
        assertThat(paiement1).isEqualTo(paiement2);

        paiement2 = getPaiementSample2();
        assertThat(paiement1).isNotEqualTo(paiement2);
    }

    @Test
    void anneeScolaireTest() {
        Paiement paiement = getPaiementRandomSampleGenerator();
        AnneeScolaire anneeScolaireBack = getAnneeScolaireRandomSampleGenerator();

        paiement.addAnneeScolaire(anneeScolaireBack);
        assertThat(paiement.getAnneeScolaires()).containsOnly(anneeScolaireBack);
        assertThat(anneeScolaireBack.getPaiement()).isEqualTo(paiement);

        paiement.removeAnneeScolaire(anneeScolaireBack);
        assertThat(paiement.getAnneeScolaires()).doesNotContain(anneeScolaireBack);
        assertThat(anneeScolaireBack.getPaiement()).isNull();

        paiement.anneeScolaires(new HashSet<>(Set.of(anneeScolaireBack)));
        assertThat(paiement.getAnneeScolaires()).containsOnly(anneeScolaireBack);
        assertThat(anneeScolaireBack.getPaiement()).isEqualTo(paiement);

        paiement.setAnneeScolaires(new HashSet<>());
        assertThat(paiement.getAnneeScolaires()).doesNotContain(anneeScolaireBack);
        assertThat(anneeScolaireBack.getPaiement()).isNull();
    }

    @Test
    void eleveTest() {
        Paiement paiement = getPaiementRandomSampleGenerator();
        Eleve eleveBack = getEleveRandomSampleGenerator();

        paiement.setEleve(eleveBack);
        assertThat(paiement.getEleve()).isEqualTo(eleveBack);

        paiement.eleve(null);
        assertThat(paiement.getEleve()).isNull();
    }
}
