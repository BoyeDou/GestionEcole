package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.domain.AnneeScolaireAsserts.*;
import static com.mamadou.scolaire.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.AnneeScolaire;
import com.mamadou.scolaire.repository.AnneeScolaireRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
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
 * Integration tests for the {@link AnneeScolaireResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AnneeScolaireResourceIT {

    private static final LocalDate DEFAULT_DATEDEBUT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEDEBUT = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_DATEFIN = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEFIN = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_LIBELLE = "AAAAAAAAAA";
    private static final String UPDATED_LIBELLE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/annee-scolaires";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AnneeScolaireRepository anneeScolaireRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAnneeScolaireMockMvc;

    private AnneeScolaire anneeScolaire;

    private AnneeScolaire insertedAnneeScolaire;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AnneeScolaire createEntity() {
        return new AnneeScolaire().datedebut(DEFAULT_DATEDEBUT).datefin(DEFAULT_DATEFIN).libelle(DEFAULT_LIBELLE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AnneeScolaire createUpdatedEntity() {
        return new AnneeScolaire().datedebut(UPDATED_DATEDEBUT).datefin(UPDATED_DATEFIN).libelle(UPDATED_LIBELLE);
    }

    @BeforeEach
    void initTest() {
        anneeScolaire = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAnneeScolaire != null) {
            anneeScolaireRepository.delete(insertedAnneeScolaire);
            insertedAnneeScolaire = null;
        }
    }

    @Test
    @Transactional
    void createAnneeScolaire() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AnneeScolaire
        var returnedAnneeScolaire = om.readValue(
            restAnneeScolaireMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(anneeScolaire)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AnneeScolaire.class
        );

        // Validate the AnneeScolaire in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertAnneeScolaireUpdatableFieldsEquals(returnedAnneeScolaire, getPersistedAnneeScolaire(returnedAnneeScolaire));

        insertedAnneeScolaire = returnedAnneeScolaire;
    }

    @Test
    @Transactional
    void createAnneeScolaireWithExistingId() throws Exception {
        // Create the AnneeScolaire with an existing ID
        anneeScolaire.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAnneeScolaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(anneeScolaire)))
            .andExpect(status().isBadRequest());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDatedebutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        anneeScolaire.setDatedebut(null);

        // Create the AnneeScolaire, which fails.

        restAnneeScolaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(anneeScolaire)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDatefinIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        anneeScolaire.setDatefin(null);

        // Create the AnneeScolaire, which fails.

        restAnneeScolaireMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(anneeScolaire)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAnneeScolaires() throws Exception {
        // Initialize the database
        insertedAnneeScolaire = anneeScolaireRepository.saveAndFlush(anneeScolaire);

        // Get all the anneeScolaireList
        restAnneeScolaireMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(anneeScolaire.getId().intValue())))
            .andExpect(jsonPath("$.[*].datedebut").value(hasItem(DEFAULT_DATEDEBUT.toString())))
            .andExpect(jsonPath("$.[*].datefin").value(hasItem(DEFAULT_DATEFIN.toString())))
            .andExpect(jsonPath("$.[*].libelle").value(hasItem(DEFAULT_LIBELLE)));
    }

    @Test
    @Transactional
    void getAnneeScolaire() throws Exception {
        // Initialize the database
        insertedAnneeScolaire = anneeScolaireRepository.saveAndFlush(anneeScolaire);

        // Get the anneeScolaire
        restAnneeScolaireMockMvc
            .perform(get(ENTITY_API_URL_ID, anneeScolaire.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(anneeScolaire.getId().intValue()))
            .andExpect(jsonPath("$.datedebut").value(DEFAULT_DATEDEBUT.toString()))
            .andExpect(jsonPath("$.datefin").value(DEFAULT_DATEFIN.toString()))
            .andExpect(jsonPath("$.libelle").value(DEFAULT_LIBELLE));
    }

    @Test
    @Transactional
    void getNonExistingAnneeScolaire() throws Exception {
        // Get the anneeScolaire
        restAnneeScolaireMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAnneeScolaire() throws Exception {
        // Initialize the database
        insertedAnneeScolaire = anneeScolaireRepository.saveAndFlush(anneeScolaire);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the anneeScolaire
        AnneeScolaire updatedAnneeScolaire = anneeScolaireRepository.findById(anneeScolaire.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAnneeScolaire are not directly saved in db
        em.detach(updatedAnneeScolaire);
        updatedAnneeScolaire.datedebut(UPDATED_DATEDEBUT).datefin(UPDATED_DATEFIN).libelle(UPDATED_LIBELLE);

        restAnneeScolaireMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedAnneeScolaire.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedAnneeScolaire))
            )
            .andExpect(status().isOk());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAnneeScolaireToMatchAllProperties(updatedAnneeScolaire);
    }

    @Test
    @Transactional
    void putNonExistingAnneeScolaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        anneeScolaire.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAnneeScolaireMockMvc
            .perform(
                put(ENTITY_API_URL_ID, anneeScolaire.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(anneeScolaire))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAnneeScolaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        anneeScolaire.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnneeScolaireMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(anneeScolaire))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAnneeScolaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        anneeScolaire.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnneeScolaireMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(anneeScolaire)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAnneeScolaireWithPatch() throws Exception {
        // Initialize the database
        insertedAnneeScolaire = anneeScolaireRepository.saveAndFlush(anneeScolaire);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the anneeScolaire using partial update
        AnneeScolaire partialUpdatedAnneeScolaire = new AnneeScolaire();
        partialUpdatedAnneeScolaire.setId(anneeScolaire.getId());

        partialUpdatedAnneeScolaire.datedebut(UPDATED_DATEDEBUT);

        restAnneeScolaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAnneeScolaire.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAnneeScolaire))
            )
            .andExpect(status().isOk());

        // Validate the AnneeScolaire in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAnneeScolaireUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAnneeScolaire, anneeScolaire),
            getPersistedAnneeScolaire(anneeScolaire)
        );
    }

    @Test
    @Transactional
    void fullUpdateAnneeScolaireWithPatch() throws Exception {
        // Initialize the database
        insertedAnneeScolaire = anneeScolaireRepository.saveAndFlush(anneeScolaire);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the anneeScolaire using partial update
        AnneeScolaire partialUpdatedAnneeScolaire = new AnneeScolaire();
        partialUpdatedAnneeScolaire.setId(anneeScolaire.getId());

        partialUpdatedAnneeScolaire.datedebut(UPDATED_DATEDEBUT).datefin(UPDATED_DATEFIN).libelle(UPDATED_LIBELLE);

        restAnneeScolaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAnneeScolaire.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAnneeScolaire))
            )
            .andExpect(status().isOk());

        // Validate the AnneeScolaire in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAnneeScolaireUpdatableFieldsEquals(partialUpdatedAnneeScolaire, getPersistedAnneeScolaire(partialUpdatedAnneeScolaire));
    }

    @Test
    @Transactional
    void patchNonExistingAnneeScolaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        anneeScolaire.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAnneeScolaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, anneeScolaire.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(anneeScolaire))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAnneeScolaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        anneeScolaire.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnneeScolaireMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(anneeScolaire))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAnneeScolaire() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        anneeScolaire.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnneeScolaireMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(anneeScolaire)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AnneeScolaire in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAnneeScolaire() throws Exception {
        // Initialize the database
        insertedAnneeScolaire = anneeScolaireRepository.saveAndFlush(anneeScolaire);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the anneeScolaire
        restAnneeScolaireMockMvc
            .perform(delete(ENTITY_API_URL_ID, anneeScolaire.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return anneeScolaireRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected AnneeScolaire getPersistedAnneeScolaire(AnneeScolaire anneeScolaire) {
        return anneeScolaireRepository.findById(anneeScolaire.getId()).orElseThrow();
    }

    protected void assertPersistedAnneeScolaireToMatchAllProperties(AnneeScolaire expectedAnneeScolaire) {
        assertAnneeScolaireAllPropertiesEquals(expectedAnneeScolaire, getPersistedAnneeScolaire(expectedAnneeScolaire));
    }

    protected void assertPersistedAnneeScolaireToMatchUpdatableProperties(AnneeScolaire expectedAnneeScolaire) {
        assertAnneeScolaireAllUpdatablePropertiesEquals(expectedAnneeScolaire, getPersistedAnneeScolaire(expectedAnneeScolaire));
    }
}
