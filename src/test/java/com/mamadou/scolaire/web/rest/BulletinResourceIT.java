package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.domain.BulletinAsserts.*;
import static com.mamadou.scolaire.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Bulletin;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.repository.BulletinRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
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
 * Integration tests for the {@link BulletinResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class BulletinResourceIT {

    private static final Integer DEFAULT_SEMESTRE = 1;
    private static final Integer UPDATED_SEMESTRE = 2;

    private static final Double DEFAULT_MOYENNE = 1D;
    private static final Double UPDATED_MOYENNE = 2D;

    private static final Integer DEFAULT_RANG = 1;
    private static final Integer UPDATED_RANG = 2;

    private static final String DEFAULT_APPRECIATION = "AAAAAAAAAA";
    private static final String UPDATED_APPRECIATION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/bulletins";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BulletinRepository bulletinRepository;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBulletinMockMvc;

    private Bulletin bulletin;

    private Bulletin insertedBulletin;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Bulletin createEntity() {
        return new Bulletin().semestre(DEFAULT_SEMESTRE).moyenne(DEFAULT_MOYENNE).rang(DEFAULT_RANG).appreciation(DEFAULT_APPRECIATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Bulletin createUpdatedEntity() {
        return new Bulletin().semestre(UPDATED_SEMESTRE).moyenne(UPDATED_MOYENNE).rang(UPDATED_RANG).appreciation(UPDATED_APPRECIATION);
    }

    @BeforeEach
    void initTest() {
        bulletin = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedBulletin != null) {
            bulletinRepository.delete(insertedBulletin);
            insertedBulletin = null;
        }
    }

    @Test
    @Transactional
    void createBulletin() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Bulletin
        var returnedBulletin = om.readValue(
            restBulletinMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bulletin)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Bulletin.class
        );

        // Validate the Bulletin in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertBulletinUpdatableFieldsEquals(returnedBulletin, getPersistedBulletin(returnedBulletin));

        insertedBulletin = returnedBulletin;
    }

    @Test
    @Transactional
    void createBulletinWithExistingId() throws Exception {
        // Create the Bulletin with an existing ID
        bulletin.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restBulletinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bulletin)))
            .andExpect(status().isBadRequest());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllBulletins() throws Exception {
        // Initialize the database
        insertedBulletin = bulletinRepository.saveAndFlush(bulletin);

        // Get all the bulletinList
        restBulletinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bulletin.getId().intValue())))
            .andExpect(jsonPath("$.[*].semestre").value(hasItem(DEFAULT_SEMESTRE)))
            .andExpect(jsonPath("$.[*].moyenne").value(hasItem(DEFAULT_MOYENNE)))
            .andExpect(jsonPath("$.[*].rang").value(hasItem(DEFAULT_RANG)))
            .andExpect(jsonPath("$.[*].appreciation").value(hasItem(DEFAULT_APPRECIATION)));
    }

    @Test
    @Transactional
    void getBulletinPdf() throws Exception {
        Eleve eleve = eleveRepository.saveAndFlush(
            new Eleve().matricule("EPDF001").prenom("Awa").nom("Pdf").datnaiss(LocalDate.of(2012, 1, 1))
        );

        var result = restBulletinMockMvc
            .perform(get(ENTITY_API_URL + "/pdf").param("eleveId", eleve.getId().toString()).param("semestre", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string("Content-Disposition", containsString("bulletin-")))
            .andReturn();

        assertThat(result.getResponse().getContentAsByteArray()).startsWith('%', 'P', 'D', 'F');
    }

    @Test
    @Transactional
    void getBulletin() throws Exception {
        // Initialize the database
        insertedBulletin = bulletinRepository.saveAndFlush(bulletin);

        // Get the bulletin
        restBulletinMockMvc
            .perform(get(ENTITY_API_URL_ID, bulletin.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(bulletin.getId().intValue()))
            .andExpect(jsonPath("$.semestre").value(DEFAULT_SEMESTRE))
            .andExpect(jsonPath("$.moyenne").value(DEFAULT_MOYENNE))
            .andExpect(jsonPath("$.rang").value(DEFAULT_RANG))
            .andExpect(jsonPath("$.appreciation").value(DEFAULT_APPRECIATION));
    }

    @Test
    @Transactional
    void getNonExistingBulletin() throws Exception {
        // Get the bulletin
        restBulletinMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBulletin() throws Exception {
        // Initialize the database
        insertedBulletin = bulletinRepository.saveAndFlush(bulletin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bulletin
        Bulletin updatedBulletin = bulletinRepository.findById(bulletin.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBulletin are not directly saved in db
        em.detach(updatedBulletin);
        updatedBulletin.semestre(UPDATED_SEMESTRE).moyenne(UPDATED_MOYENNE).rang(UPDATED_RANG).appreciation(UPDATED_APPRECIATION);

        restBulletinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedBulletin.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedBulletin))
            )
            .andExpect(status().isOk());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBulletinToMatchAllProperties(updatedBulletin);
    }

    @Test
    @Transactional
    void putNonExistingBulletin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bulletin.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBulletinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bulletin.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bulletin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchBulletin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bulletin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBulletinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bulletin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBulletin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bulletin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBulletinMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bulletin)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateBulletinWithPatch() throws Exception {
        // Initialize the database
        insertedBulletin = bulletinRepository.saveAndFlush(bulletin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bulletin using partial update
        Bulletin partialUpdatedBulletin = new Bulletin();
        partialUpdatedBulletin.setId(bulletin.getId());

        partialUpdatedBulletin.semestre(UPDATED_SEMESTRE).rang(UPDATED_RANG).appreciation(UPDATED_APPRECIATION);

        restBulletinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBulletin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBulletin))
            )
            .andExpect(status().isOk());

        // Validate the Bulletin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBulletinUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedBulletin, bulletin), getPersistedBulletin(bulletin));
    }

    @Test
    @Transactional
    void fullUpdateBulletinWithPatch() throws Exception {
        // Initialize the database
        insertedBulletin = bulletinRepository.saveAndFlush(bulletin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bulletin using partial update
        Bulletin partialUpdatedBulletin = new Bulletin();
        partialUpdatedBulletin.setId(bulletin.getId());

        partialUpdatedBulletin.semestre(UPDATED_SEMESTRE).moyenne(UPDATED_MOYENNE).rang(UPDATED_RANG).appreciation(UPDATED_APPRECIATION);

        restBulletinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBulletin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBulletin))
            )
            .andExpect(status().isOk());

        // Validate the Bulletin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBulletinUpdatableFieldsEquals(partialUpdatedBulletin, getPersistedBulletin(partialUpdatedBulletin));
    }

    @Test
    @Transactional
    void patchNonExistingBulletin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bulletin.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBulletinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bulletin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bulletin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBulletin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bulletin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBulletinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bulletin))
            )
            .andExpect(status().isBadRequest());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBulletin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bulletin.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBulletinMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(bulletin)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Bulletin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteBulletin() throws Exception {
        // Initialize the database
        insertedBulletin = bulletinRepository.saveAndFlush(bulletin);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the bulletin
        restBulletinMockMvc
            .perform(delete(ENTITY_API_URL_ID, bulletin.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return bulletinRepository.count();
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

    protected Bulletin getPersistedBulletin(Bulletin bulletin) {
        return bulletinRepository.findById(bulletin.getId()).orElseThrow();
    }

    protected void assertPersistedBulletinToMatchAllProperties(Bulletin expectedBulletin) {
        assertBulletinAllPropertiesEquals(expectedBulletin, getPersistedBulletin(expectedBulletin));
    }

    protected void assertPersistedBulletinToMatchUpdatableProperties(Bulletin expectedBulletin) {
        assertBulletinAllUpdatablePropertiesEquals(expectedBulletin, getPersistedBulletin(expectedBulletin));
    }
}
