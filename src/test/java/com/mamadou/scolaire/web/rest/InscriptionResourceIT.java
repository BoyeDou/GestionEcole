package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.domain.InscriptionAsserts.*;
import static com.mamadou.scolaire.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Inscription;
import com.mamadou.scolaire.repository.InscriptionRepository;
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
 * Integration tests for the {@link InscriptionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class InscriptionResourceIT {

    private static final LocalDate DEFAULT_DATEINSCRIPTION = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEINSCRIPTION = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_ANNEE_SCOLAIRE = "2025-2026";
    private static final String UPDATED_ANNEE_SCOLAIRE = "2026-2027";

    private static final String ENTITY_API_URL = "/api/inscriptions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restInscriptionMockMvc;

    private Inscription inscription;

    private Inscription insertedInscription;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Inscription createEntity() {
        return new Inscription().dateinscription(DEFAULT_DATEINSCRIPTION).anneeScolaire(DEFAULT_ANNEE_SCOLAIRE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Inscription createUpdatedEntity() {
        return new Inscription().dateinscription(UPDATED_DATEINSCRIPTION).anneeScolaire(UPDATED_ANNEE_SCOLAIRE);
    }

    @BeforeEach
    void initTest() {
        inscription = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedInscription != null) {
            inscriptionRepository.delete(insertedInscription);
            insertedInscription = null;
        }
    }

    @Test
    @Transactional
    void createInscription() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Inscription
        var returnedInscription = om.readValue(
            restInscriptionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inscription)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Inscription.class
        );

        // Validate the Inscription in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertInscriptionUpdatableFieldsEquals(returnedInscription, getPersistedInscription(returnedInscription));

        insertedInscription = returnedInscription;
    }

    @Test
    @Transactional
    void createInscriptionWithExistingId() throws Exception {
        // Create the Inscription with an existing ID
        inscription.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restInscriptionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inscription)))
            .andExpect(status().isBadRequest());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDateinscriptionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inscription.setDateinscription(null);

        // Create the Inscription, which fails.

        restInscriptionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inscription)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllInscriptions() throws Exception {
        // Initialize the database
        insertedInscription = inscriptionRepository.saveAndFlush(inscription);

        // Get all the inscriptionList
        restInscriptionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inscription.getId().intValue())))
            .andExpect(jsonPath("$.[*].dateinscription").value(hasItem(DEFAULT_DATEINSCRIPTION.toString())))
            .andExpect(jsonPath("$.[*].anneeScolaire").value(hasItem(DEFAULT_ANNEE_SCOLAIRE)));
    }

    @Test
    @Transactional
    void getInscription() throws Exception {
        // Initialize the database
        insertedInscription = inscriptionRepository.saveAndFlush(inscription);

        // Get the inscription
        restInscriptionMockMvc
            .perform(get(ENTITY_API_URL_ID, inscription.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(inscription.getId().intValue()))
            .andExpect(jsonPath("$.dateinscription").value(DEFAULT_DATEINSCRIPTION.toString()))
            .andExpect(jsonPath("$.anneeScolaire").value(DEFAULT_ANNEE_SCOLAIRE));
    }

    @Test
    @Transactional
    void getNonExistingInscription() throws Exception {
        // Get the inscription
        restInscriptionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingInscription() throws Exception {
        // Initialize the database
        insertedInscription = inscriptionRepository.saveAndFlush(inscription);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inscription
        Inscription updatedInscription = inscriptionRepository.findById(inscription.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedInscription are not directly saved in db
        em.detach(updatedInscription);
        updatedInscription.dateinscription(UPDATED_DATEINSCRIPTION).anneeScolaire(UPDATED_ANNEE_SCOLAIRE);

        restInscriptionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedInscription.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedInscription))
            )
            .andExpect(status().isOk());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedInscriptionToMatchAllProperties(updatedInscription);
    }

    @Test
    @Transactional
    void putNonExistingInscription() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inscription.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInscriptionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inscription.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inscription))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchInscription() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inscription.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInscriptionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inscription))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamInscription() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inscription.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInscriptionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inscription)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateInscriptionWithPatch() throws Exception {
        // Initialize the database
        insertedInscription = inscriptionRepository.saveAndFlush(inscription);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inscription using partial update
        Inscription partialUpdatedInscription = new Inscription();
        partialUpdatedInscription.setId(inscription.getId());

        partialUpdatedInscription.dateinscription(UPDATED_DATEINSCRIPTION).anneeScolaire(UPDATED_ANNEE_SCOLAIRE);

        restInscriptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInscription.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInscription))
            )
            .andExpect(status().isOk());

        // Validate the Inscription in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInscriptionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedInscription, inscription),
            getPersistedInscription(inscription)
        );
    }

    @Test
    @Transactional
    void fullUpdateInscriptionWithPatch() throws Exception {
        // Initialize the database
        insertedInscription = inscriptionRepository.saveAndFlush(inscription);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inscription using partial update
        Inscription partialUpdatedInscription = new Inscription();
        partialUpdatedInscription.setId(inscription.getId());

        partialUpdatedInscription.dateinscription(UPDATED_DATEINSCRIPTION).anneeScolaire(UPDATED_ANNEE_SCOLAIRE);

        restInscriptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInscription.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInscription))
            )
            .andExpect(status().isOk());

        // Validate the Inscription in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInscriptionUpdatableFieldsEquals(partialUpdatedInscription, getPersistedInscription(partialUpdatedInscription));
    }

    @Test
    @Transactional
    void patchNonExistingInscription() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inscription.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInscriptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, inscription.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inscription))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchInscription() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inscription.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInscriptionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inscription))
            )
            .andExpect(status().isBadRequest());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamInscription() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inscription.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInscriptionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(inscription)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Inscription in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteInscription() throws Exception {
        // Initialize the database
        insertedInscription = inscriptionRepository.saveAndFlush(inscription);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the inscription
        restInscriptionMockMvc
            .perform(delete(ENTITY_API_URL_ID, inscription.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return inscriptionRepository.count();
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

    protected Inscription getPersistedInscription(Inscription inscription) {
        return inscriptionRepository.findById(inscription.getId()).orElseThrow();
    }

    protected void assertPersistedInscriptionToMatchAllProperties(Inscription expectedInscription) {
        assertInscriptionAllPropertiesEquals(expectedInscription, getPersistedInscription(expectedInscription));
    }

    protected void assertPersistedInscriptionToMatchUpdatableProperties(Inscription expectedInscription) {
        assertInscriptionAllUpdatablePropertiesEquals(expectedInscription, getPersistedInscription(expectedInscription));
    }
}
