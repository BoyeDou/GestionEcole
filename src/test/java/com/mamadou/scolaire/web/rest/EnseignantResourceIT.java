package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.domain.EnseignantAsserts.*;
import static com.mamadou.scolaire.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.service.MatriculeGenerator;
import com.mamadou.scolaire.service.UserService;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link EnseignantResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class EnseignantResourceIT {

    private static final String DEFAULT_PRENOM = "AAAAAAAAAA";
    private static final String UPDATED_PRENOM = "BBBBBBBBBB";

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATNAISS = LocalDate.of(1985, 4, 10);
    private static final LocalDate UPDATED_DATNAISS = LocalDate.of(1980, 1, 15);

    private static final String DEFAULT_CIN = "AAAAAAAAAA";
    private static final String UPDATED_CIN = "BBBBBBBBBB";

    private static final String DEFAULT_SPECIALITE = "AAAAAAAAAA";
    private static final String UPDATED_SPECIALITE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/enseignants";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEnseignantMockMvc;

    private Enseignant enseignant;

    private Enseignant insertedEnseignant;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Enseignant createEntity() {
        return new Enseignant()
            .matricule(MatriculeGenerator.forEnseignant(DEFAULT_PRENOM, DEFAULT_NOM, DEFAULT_DATNAISS))
            .prenom(DEFAULT_PRENOM)
            .nom(DEFAULT_NOM)
            .datnaiss(DEFAULT_DATNAISS)
            .cin(DEFAULT_CIN)
            .specialite(DEFAULT_SPECIALITE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Enseignant createUpdatedEntity() {
        return new Enseignant()
            .matricule(MatriculeGenerator.forEnseignant(UPDATED_PRENOM, UPDATED_NOM, UPDATED_DATNAISS))
            .prenom(UPDATED_PRENOM)
            .nom(UPDATED_NOM)
            .datnaiss(UPDATED_DATNAISS)
            .cin(UPDATED_CIN)
            .specialite(UPDATED_SPECIALITE);
    }

    @BeforeEach
    void initTest() {
        enseignant = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEnseignant != null) {
            enseignantRepository.delete(insertedEnseignant);
            insertedEnseignant = null;
        }
    }

    @Test
    @Transactional
    void createEnseignant() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Enseignant
        var returnedEnseignant = om.readValue(
            restEnseignantMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enseignant)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Enseignant.class
        );

        // Validate the Enseignant in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertEnseignantUpdatableFieldsEquals(returnedEnseignant, getPersistedEnseignant(returnedEnseignant));

        insertedEnseignant = returnedEnseignant;
    }

    @Test
    @Transactional
    void createEnseignantCreatesLoginAccount() throws Exception {
        var returnedEnseignant = om.readValue(
            restEnseignantMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enseignant)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Enseignant.class
        );
        insertedEnseignant = returnedEnseignant;

        String login = returnedEnseignant.getMatricule().toLowerCase();
        assertThat(returnedEnseignant.getUserLogin()).isEqualTo(login);

        var account = userRepository.findOneByLogin(login).orElseThrow();
        assertThat(account.isActivated()).isTrue();
        assertThat(account.getEmail()).isEqualTo(login + "@douschool.local");
        assertThat(passwordEncoder.matches(UserService.DEFAULT_ACCOUNT_PASSWORD, account.getPassword())).isTrue();
        assertThat(account.getAuthorities()).extracting("name").containsExactly("ROLE_PROFESSEUR");
    }

    @Test
    @Transactional
    void createEnseignantWithExistingId() throws Exception {
        // Create the Enseignant with an existing ID
        enseignant.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEnseignantMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enseignant)))
            .andExpect(status().isBadRequest());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllEnseignants() throws Exception {
        // Initialize the database
        insertedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        // Get all the enseignantList
        restEnseignantMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(enseignant.getId().intValue())))
            .andExpect(jsonPath("$.[*].matricule").value(hasItem(enseignant.getMatricule())))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].cin").value(hasItem(DEFAULT_CIN)))
            .andExpect(jsonPath("$.[*].specialite").value(hasItem(DEFAULT_SPECIALITE)));
    }

    @Test
    @Transactional
    void getEnseignant() throws Exception {
        // Initialize the database
        insertedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        // Get the enseignant
        restEnseignantMockMvc
            .perform(get(ENTITY_API_URL_ID, enseignant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(enseignant.getId().intValue()))
            .andExpect(jsonPath("$.matricule").value(enseignant.getMatricule()))
            .andExpect(jsonPath("$.prenom").value(DEFAULT_PRENOM))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.cin").value(DEFAULT_CIN))
            .andExpect(jsonPath("$.specialite").value(DEFAULT_SPECIALITE));
    }

    @Test
    @Transactional
    void getNonExistingEnseignant() throws Exception {
        // Get the enseignant
        restEnseignantMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEnseignant() throws Exception {
        // Initialize the database
        insertedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the enseignant
        Enseignant updatedEnseignant = enseignantRepository.findById(enseignant.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEnseignant are not directly saved in db
        em.detach(updatedEnseignant);
        updatedEnseignant
            .matricule(MatriculeGenerator.forEnseignant(UPDATED_PRENOM, UPDATED_NOM, UPDATED_DATNAISS))
            .prenom(UPDATED_PRENOM)
            .nom(UPDATED_NOM)
            .datnaiss(UPDATED_DATNAISS)
            .cin(UPDATED_CIN)
            .specialite(UPDATED_SPECIALITE);

        restEnseignantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedEnseignant.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedEnseignant))
            )
            .andExpect(status().isOk());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEnseignantToMatchAllProperties(updatedEnseignant);
    }

    @Test
    @Transactional
    void putNonExistingEnseignant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enseignant.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEnseignantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, enseignant.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enseignant))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEnseignant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enseignant.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnseignantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(enseignant))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEnseignant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enseignant.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnseignantMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enseignant)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEnseignantWithPatch() throws Exception {
        // Initialize the database
        insertedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the enseignant using partial update
        Enseignant partialUpdatedEnseignant = new Enseignant();
        partialUpdatedEnseignant.setId(enseignant.getId());

        partialUpdatedEnseignant.specialite(UPDATED_SPECIALITE);

        restEnseignantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEnseignant.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEnseignant))
            )
            .andExpect(status().isOk());

        // Validate the Enseignant in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEnseignantUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEnseignant, enseignant),
            getPersistedEnseignant(enseignant)
        );
    }

    @Test
    @Transactional
    void fullUpdateEnseignantWithPatch() throws Exception {
        // Initialize the database
        insertedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the enseignant using partial update
        Enseignant partialUpdatedEnseignant = new Enseignant();
        partialUpdatedEnseignant.setId(enseignant.getId());

        partialUpdatedEnseignant
            .matricule(MatriculeGenerator.forEnseignant(UPDATED_PRENOM, UPDATED_NOM, UPDATED_DATNAISS))
            .prenom(UPDATED_PRENOM)
            .nom(UPDATED_NOM)
            .datnaiss(UPDATED_DATNAISS)
            .cin(UPDATED_CIN)
            .specialite(UPDATED_SPECIALITE);

        restEnseignantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEnseignant.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEnseignant))
            )
            .andExpect(status().isOk());

        // Validate the Enseignant in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEnseignantUpdatableFieldsEquals(partialUpdatedEnseignant, getPersistedEnseignant(partialUpdatedEnseignant));
    }

    @Test
    @Transactional
    void patchNonExistingEnseignant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enseignant.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEnseignantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, enseignant.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(enseignant))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEnseignant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enseignant.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnseignantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(enseignant))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEnseignant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enseignant.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnseignantMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(enseignant)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Enseignant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEnseignant() throws Exception {
        // Initialize the database
        insertedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the enseignant
        restEnseignantMockMvc
            .perform(delete(ENTITY_API_URL_ID, enseignant.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return enseignantRepository.count();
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

    protected Enseignant getPersistedEnseignant(Enseignant enseignant) {
        return enseignantRepository.findById(enseignant.getId()).orElseThrow();
    }

    protected void assertPersistedEnseignantToMatchAllProperties(Enseignant expectedEnseignant) {
        assertEnseignantAllPropertiesEquals(expectedEnseignant, getPersistedEnseignant(expectedEnseignant));
    }

    protected void assertPersistedEnseignantToMatchUpdatableProperties(Enseignant expectedEnseignant) {
        assertEnseignantAllUpdatablePropertiesEquals(expectedEnseignant, getPersistedEnseignant(expectedEnseignant));
    }
}
