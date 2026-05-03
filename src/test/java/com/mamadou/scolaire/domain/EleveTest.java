package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.AbsenceTestSamples.*;
import static com.mamadou.scolaire.domain.BulletinTestSamples.*;
import static com.mamadou.scolaire.domain.EleveTestSamples.*;
import static com.mamadou.scolaire.domain.InscriptionTestSamples.*;
import static com.mamadou.scolaire.domain.NoteTestSamples.*;
import static com.mamadou.scolaire.domain.PaiementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EleveTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Eleve.class);
        Eleve eleve1 = getEleveSample1();
        Eleve eleve2 = new Eleve();
        assertThat(eleve1).isNotEqualTo(eleve2);

        eleve2.setId(eleve1.getId());
        assertThat(eleve1).isEqualTo(eleve2);

        eleve2 = getEleveSample2();
        assertThat(eleve1).isNotEqualTo(eleve2);
    }

    @Test
    void inscriptionTest() {
        Eleve eleve = getEleveRandomSampleGenerator();
        Inscription inscriptionBack = getInscriptionRandomSampleGenerator();

        eleve.addInscription(inscriptionBack);
        assertThat(eleve.getInscriptions()).containsOnly(inscriptionBack);
        assertThat(inscriptionBack.getEleve()).isEqualTo(eleve);

        eleve.removeInscription(inscriptionBack);
        assertThat(eleve.getInscriptions()).doesNotContain(inscriptionBack);
        assertThat(inscriptionBack.getEleve()).isNull();

        eleve.inscriptions(new HashSet<>(Set.of(inscriptionBack)));
        assertThat(eleve.getInscriptions()).containsOnly(inscriptionBack);
        assertThat(inscriptionBack.getEleve()).isEqualTo(eleve);

        eleve.setInscriptions(new HashSet<>());
        assertThat(eleve.getInscriptions()).doesNotContain(inscriptionBack);
        assertThat(inscriptionBack.getEleve()).isNull();
    }

    @Test
    void bulletinTest() {
        Eleve eleve = getEleveRandomSampleGenerator();
        Bulletin bulletinBack = getBulletinRandomSampleGenerator();

        eleve.addBulletin(bulletinBack);
        assertThat(eleve.getBulletins()).containsOnly(bulletinBack);
        assertThat(bulletinBack.getEleve()).isEqualTo(eleve);

        eleve.removeBulletin(bulletinBack);
        assertThat(eleve.getBulletins()).doesNotContain(bulletinBack);
        assertThat(bulletinBack.getEleve()).isNull();

        eleve.bulletins(new HashSet<>(Set.of(bulletinBack)));
        assertThat(eleve.getBulletins()).containsOnly(bulletinBack);
        assertThat(bulletinBack.getEleve()).isEqualTo(eleve);

        eleve.setBulletins(new HashSet<>());
        assertThat(eleve.getBulletins()).doesNotContain(bulletinBack);
        assertThat(bulletinBack.getEleve()).isNull();
    }

    @Test
    void paiementTest() {
        Eleve eleve = getEleveRandomSampleGenerator();
        Paiement paiementBack = getPaiementRandomSampleGenerator();

        eleve.addPaiement(paiementBack);
        assertThat(eleve.getPaiements()).containsOnly(paiementBack);
        assertThat(paiementBack.getEleve()).isEqualTo(eleve);

        eleve.removePaiement(paiementBack);
        assertThat(eleve.getPaiements()).doesNotContain(paiementBack);
        assertThat(paiementBack.getEleve()).isNull();

        eleve.paiements(new HashSet<>(Set.of(paiementBack)));
        assertThat(eleve.getPaiements()).containsOnly(paiementBack);
        assertThat(paiementBack.getEleve()).isEqualTo(eleve);

        eleve.setPaiements(new HashSet<>());
        assertThat(eleve.getPaiements()).doesNotContain(paiementBack);
        assertThat(paiementBack.getEleve()).isNull();
    }

    @Test
    void absenceTest() {
        Eleve eleve = getEleveRandomSampleGenerator();
        Absence absenceBack = getAbsenceRandomSampleGenerator();

        eleve.addAbsence(absenceBack);
        assertThat(eleve.getAbsences()).containsOnly(absenceBack);
        assertThat(absenceBack.getEleve()).isEqualTo(eleve);

        eleve.removeAbsence(absenceBack);
        assertThat(eleve.getAbsences()).doesNotContain(absenceBack);
        assertThat(absenceBack.getEleve()).isNull();

        eleve.absences(new HashSet<>(Set.of(absenceBack)));
        assertThat(eleve.getAbsences()).containsOnly(absenceBack);
        assertThat(absenceBack.getEleve()).isEqualTo(eleve);

        eleve.setAbsences(new HashSet<>());
        assertThat(eleve.getAbsences()).doesNotContain(absenceBack);
        assertThat(absenceBack.getEleve()).isNull();
    }

    @Test
    void noteTest() {
        Eleve eleve = getEleveRandomSampleGenerator();
        Note noteBack = getNoteRandomSampleGenerator();

        eleve.addNote(noteBack);
        assertThat(eleve.getNotes()).containsOnly(noteBack);
        assertThat(noteBack.getEleve()).isEqualTo(eleve);

        eleve.removeNote(noteBack);
        assertThat(eleve.getNotes()).doesNotContain(noteBack);
        assertThat(noteBack.getEleve()).isNull();

        eleve.notes(new HashSet<>(Set.of(noteBack)));
        assertThat(eleve.getNotes()).containsOnly(noteBack);
        assertThat(noteBack.getEleve()).isEqualTo(eleve);

        eleve.setNotes(new HashSet<>());
        assertThat(eleve.getNotes()).doesNotContain(noteBack);
        assertThat(noteBack.getEleve()).isNull();
    }
}
