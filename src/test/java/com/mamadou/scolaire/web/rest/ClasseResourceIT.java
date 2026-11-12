package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Matiere;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.MatiereRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ClasseResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class ClasseResourceIT {

    private static final String DEFAULT_NOMCLASSE = "AAAAAAAAAA";
    private static final String UPDATED_NOMCLASSE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/classes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ClasseRepository classeRepository;

    @Autowired
    private MatiereRepository matiereRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private MockMvc restClasseMockMvc;

    private Classe insertedClasse;

    private Matiere insertedMatiere;

    private Enseignant insertedEnseignant;

    @BeforeEach
    void initTest() {
        insertedClasse = null;
        insertedMatiere = null;
        insertedEnseignant = null;
    }

    @AfterEach
    void cleanup() {
        if (insertedClasse != null) {
            classeRepository.deleteById(insertedClasse.getId());
            insertedClasse = null;
        }
        if (insertedMatiere != null) {
            matiereRepository.deleteById(insertedMatiere.getId());
            insertedMatiere = null;
        }
        if (insertedEnseignant != null) {
            enseignantRepository.deleteById(insertedEnseignant.getId());
            insertedEnseignant = null;
        }
    }

    @Test
    @Transactional
    void createClasse() throws Exception {
        long databaseSizeBeforeCreate = classeRepository.count();

        restClasseMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(Map.of("nomclasse", DEFAULT_NOMCLASSE)))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nomclasse").value(DEFAULT_NOMCLASSE))
            .andExpect(jsonPath("$.effectif").value(0));

        assertThat(classeRepository.count()).isEqualTo(databaseSizeBeforeCreate + 1);
        insertedClasse = classeRepository
            .findAll()
            .stream()
            .filter(classe -> DEFAULT_NOMCLASSE.equals(classe.getNomclasse()))
            .findFirst()
            .orElseThrow();
    }

    @Test
    @Transactional
    void createClasseWithExistingId() throws Exception {
        long databaseSizeBeforeCreate = classeRepository.count();

        restClasseMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(Map.of("id", 1L, "nomclasse", DEFAULT_NOMCLASSE)))
            )
            .andExpect(status().isBadRequest());

        assertThat(classeRepository.count()).isEqualTo(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomclasseIsRequired() throws Exception {
        long databaseSizeBeforeTest = classeRepository.count();

        restClasseMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content("{\"nomclasse\":null}"))
            .andExpect(status().isBadRequest());

        assertThat(classeRepository.count()).isEqualTo(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllClasses() throws Exception {
        insertedClasse = classeRepository.saveAndFlush(new Classe().nomclasse(DEFAULT_NOMCLASSE));

        restClasseMockMvc
            .perform(get(ENTITY_API_URL))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(insertedClasse.getId().intValue())))
            .andExpect(jsonPath("$.[*].nomclasse").value(hasItem(DEFAULT_NOMCLASSE)));
    }

    @Test
    @Transactional
    void getClasse() throws Exception {
        insertedClasse = classeRepository.saveAndFlush(new Classe().nomclasse(DEFAULT_NOMCLASSE));

        restClasseMockMvc
            .perform(get(ENTITY_API_URL_ID, insertedClasse.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(insertedClasse.getId().intValue()))
            .andExpect(jsonPath("$.nomclasse").value(DEFAULT_NOMCLASSE))
            .andExpect(jsonPath("$.effectif").value(0));
    }

    @Test
    @Transactional
    void getNonExistingClasse() throws Exception {
        restClasseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingClasse() throws Exception {
        insertedClasse = classeRepository.saveAndFlush(new Classe().nomclasse(DEFAULT_NOMCLASSE));
        long databaseSizeBeforeUpdate = classeRepository.count();

        restClasseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, insertedClasse.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(Map.of("nomclasse", UPDATED_NOMCLASSE)))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nomclasse").value(UPDATED_NOMCLASSE));

        assertThat(classeRepository.count()).isEqualTo(databaseSizeBeforeUpdate);
        assertThat(classeRepository.findById(insertedClasse.getId()).orElseThrow().getNomclasse()).isEqualTo(UPDATED_NOMCLASSE);
    }

    @Test
    @Transactional
    void putNonExistingClasse() throws Exception {
        long databaseSizeBeforeUpdate = classeRepository.count();

        restClasseMockMvc
            .perform(
                put(ENTITY_API_URL_ID, Long.MAX_VALUE)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(Map.of("nomclasse", DEFAULT_NOMCLASSE)))
            )
            .andExpect(status().isBadRequest());

        assertThat(classeRepository.count()).isEqualTo(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void createClasseWithMatiereAndEnseignant() throws Exception {
        insertedMatiere = matiereRepository.saveAndFlush(new Matiere().nommatiere("Mathematiques").coefficient(4));
        insertedEnseignant = enseignantRepository.saveAndFlush(
            new Enseignant().prenom("Awa").nom("Diop").datnaiss(LocalDate.of(1985, 4, 10)).specialite("Mathematiques")
        );

        restClasseMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        om.writeValueAsBytes(
                            Map.of(
                                "nomclasse",
                                DEFAULT_NOMCLASSE,
                                "matieres",
                                List.of(Map.of("matiereId", insertedMatiere.getId(), "enseignantId", insertedEnseignant.getId()))
                            )
                        )
                    )
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.matieres[0].id").value(insertedMatiere.getId()))
            .andExpect(jsonPath("$.matieres[0].enseignantId").value(insertedEnseignant.getId()))
            .andExpect(jsonPath("$.matieres[0].enseignantNom").value("Awa Diop"));

        insertedClasse = classeRepository
            .findAll()
            .stream()
            .filter(classe -> DEFAULT_NOMCLASSE.equals(classe.getNomclasse()))
            .findFirst()
            .orElseThrow();
        assertThat(insertedClasse.getMatieres()).hasSize(1);
    }

    @Test
    @Transactional
    void createClasseWithUnknownMatiere() throws Exception {
        restClasseMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        om.writeValueAsBytes(
                            Map.of("nomclasse", DEFAULT_NOMCLASSE, "matieres", List.of(Map.of("matiereId", Long.MAX_VALUE)))
                        )
                    )
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void deleteClasse() throws Exception {
        insertedClasse = classeRepository.saveAndFlush(new Classe().nomclasse(DEFAULT_NOMCLASSE));
        long databaseSizeBeforeDelete = classeRepository.count();

        restClasseMockMvc
            .perform(delete(ENTITY_API_URL_ID, insertedClasse.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        assertThat(classeRepository.count()).isEqualTo(databaseSizeBeforeDelete - 1);
        insertedClasse = null;
    }
}
