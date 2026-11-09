package com.mamadou.scolaire.domain;

import static com.mamadou.scolaire.domain.EleveTestSamples.*;
import static com.mamadou.scolaire.domain.NoteTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class NoteTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Note.class);
        Note note1 = getNoteSample1();
        Note note2 = new Note();
        assertThat(note1).isNotEqualTo(note2);

        note2.setId(note1.getId());
        assertThat(note1).isEqualTo(note2);

        note2 = getNoteSample2();
        assertThat(note1).isNotEqualTo(note2);
    }

    @Test
    void eleveTest() {
        Note note = getNoteRandomSampleGenerator();
        Eleve eleveBack = getEleveRandomSampleGenerator();

        note.setEleve(eleveBack);
        assertThat(note.getEleve()).isEqualTo(eleveBack);

        note.eleve(null);
        assertThat(note.getEleve()).isNull();
    }
}
