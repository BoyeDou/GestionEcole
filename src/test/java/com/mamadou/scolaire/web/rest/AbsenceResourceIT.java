package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.domain.AbsenceAsserts.*;
import static com.mamadou.scolaire.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Absence;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.repository.AbsenceRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.NotificationRepository;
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
 * Integration tests for the {@link AbsenceResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AbsenceResourceIT {

    private static final LocalDate DEFAULT_DATEABSENCE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEABSENCE = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_MOTIF = "AAAAAAAAAA";
    private static final String UPDATED_MOTIF = "BBBBBBBBBB";

    private static final Integer DEFAULT_NBRHEURES = 1;
    private static final Integer UPDATED_NBRHEURES = 2;

    private static final String ENTITY_API_URL = "/api/absences";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AbsenceRepository absenceRepository;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAbsenceMockMvc;

    private Absence absence;

    private Absence insertedAbsence;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Absence createEntity() {
        return new Absence().dateabsence(DEFAULT_DATEABSENCE).motif(DEFAULT_MOTIF).nbrheures(DEFAULT_NBRHEURES);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Absence createUpdatedEntity() {
        return new Absence().dateabsence(UPDATED_DATEABSENCE).motif(UPDATED_MOTIF).nbrheures(UPDATED_NBRHEURES);
    }

    @BeforeEach
    void initTest() {
        absence = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAbsence != null) {
            absenceRepository.delete(insertedAbsence);
            insertedAbsence = null;
        }
    }

    @Test
    @Transactional
    void createAbsence() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Absence
        var returnedAbsence = om.readValue(
            restAbsenceMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(absence)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Absence.class
        );

        // Validate the Absence in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertAbsenceUpdatableFieldsEquals(returnedAbsence, getPersistedAbsence(returnedAbsence));

        insertedAbsence = returnedAbsence;
    }

    @Test
    @Transactional
    void createAbsenceShouldNotifyStudentAndParent() throws Exception {
        Eleve eleve = new Eleve()
            .matricule("ENOTIFABS001")
            .prenom("Awa")
            .nom("Absence")
            .datnaiss(LocalDate.of(2012, 1, 1))
            .userLogin("e2e_absence_eleve")
            .parentLogin("e2e_absence_parent");
        eleve = eleveRepository.saveAndFlush(eleve);
        absence.setEleve(eleve);

        restAbsenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(absence)))
            .andExpect(status().isCreated());

        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("e2e_absence_eleve")).isEqualTo(1);
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("e2e_absence_parent")).isEqualTo(1);
    }

    @Test
    @Transactional
    void createAbsenceWithExistingId() throws Exception {
        // Create the Absence with an existing ID
        absence.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAbsenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(absence)))
            .andExpect(status().isBadRequest());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDateabsenceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        absence.setDateabsence(null);

        // Create the Absence, which fails.

        restAbsenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(absence)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAbsences() throws Exception {
        // Initialize the database
        insertedAbsence = absenceRepository.saveAndFlush(absence);

        // Get all the absenceList
        restAbsenceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(absence.getId().intValue())))
            .andExpect(jsonPath("$.[*].dateabsence").value(hasItem(DEFAULT_DATEABSENCE.toString())))
            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)))
            .andExpect(jsonPath("$.[*].nbrheures").value(hasItem(DEFAULT_NBRHEURES)));
    }

    @Test
    @Transactional
    void getAbsence() throws Exception {
        // Initialize the database
        insertedAbsence = absenceRepository.saveAndFlush(absence);

        // Get the absence
        restAbsenceMockMvc
            .perform(get(ENTITY_API_URL_ID, absence.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(absence.getId().intValue()))
            .andExpect(jsonPath("$.dateabsence").value(DEFAULT_DATEABSENCE.toString()))
            .andExpect(jsonPath("$.motif").value(DEFAULT_MOTIF))
            .andExpect(jsonPath("$.nbrheures").value(DEFAULT_NBRHEURES));
    }

    @Test
    @Transactional
    void getNonExistingAbsence() throws Exception {
        // Get the absence
        restAbsenceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAbsence() throws Exception {
        // Initialize the database
        insertedAbsence = absenceRepository.saveAndFlush(absence);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the absence
        Absence updatedAbsence = absenceRepository.findById(absence.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAbsence are not directly saved in db
        em.detach(updatedAbsence);
        updatedAbsence.dateabsence(UPDATED_DATEABSENCE).motif(UPDATED_MOTIF).nbrheures(UPDATED_NBRHEURES);

        restAbsenceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedAbsence.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedAbsence))
            )
            .andExpect(status().isOk());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAbsenceToMatchAllProperties(updatedAbsence);
    }

    @Test
    @Transactional
    void putNonExistingAbsence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        absence.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAbsenceMockMvc
            .perform(put(ENTITY_API_URL_ID, absence.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(absence)))
            .andExpect(status().isBadRequest());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAbsence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        absence.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAbsenceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(absence))
            )
            .andExpect(status().isBadRequest());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAbsence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        absence.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAbsenceMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(absence)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAbsenceWithPatch() throws Exception {
        // Initialize the database
        insertedAbsence = absenceRepository.saveAndFlush(absence);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the absence using partial update
        Absence partialUpdatedAbsence = new Absence();
        partialUpdatedAbsence.setId(absence.getId());

        partialUpdatedAbsence.dateabsence(UPDATED_DATEABSENCE).motif(UPDATED_MOTIF);

        restAbsenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAbsence.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAbsence))
            )
            .andExpect(status().isOk());

        // Validate the Absence in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAbsenceUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAbsence, absence), getPersistedAbsence(absence));
    }

    @Test
    @Transactional
    void fullUpdateAbsenceWithPatch() throws Exception {
        // Initialize the database
        insertedAbsence = absenceRepository.saveAndFlush(absence);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the absence using partial update
        Absence partialUpdatedAbsence = new Absence();
        partialUpdatedAbsence.setId(absence.getId());

        partialUpdatedAbsence.dateabsence(UPDATED_DATEABSENCE).motif(UPDATED_MOTIF).nbrheures(UPDATED_NBRHEURES);

        restAbsenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAbsence.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAbsence))
            )
            .andExpect(status().isOk());

        // Validate the Absence in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAbsenceUpdatableFieldsEquals(partialUpdatedAbsence, getPersistedAbsence(partialUpdatedAbsence));
    }

    @Test
    @Transactional
    void patchNonExistingAbsence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        absence.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAbsenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, absence.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(absence))
            )
            .andExpect(status().isBadRequest());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAbsence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        absence.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAbsenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(absence))
            )
            .andExpect(status().isBadRequest());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAbsence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        absence.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAbsenceMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(absence)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Absence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAbsence() throws Exception {
        // Initialize the database
        insertedAbsence = absenceRepository.saveAndFlush(absence);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the absence
        restAbsenceMockMvc
            .perform(delete(ENTITY_API_URL_ID, absence.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return absenceRepository.count();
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

    protected Absence getPersistedAbsence(Absence absence) {
        return absenceRepository.findById(absence.getId()).orElseThrow();
    }

    protected void assertPersistedAbsenceToMatchAllProperties(Absence expectedAbsence) {
        assertAbsenceAllPropertiesEquals(expectedAbsence, getPersistedAbsence(expectedAbsence));
    }

    protected void assertPersistedAbsenceToMatchUpdatableProperties(Absence expectedAbsence) {
        assertAbsenceAllUpdatablePropertiesEquals(expectedAbsence, getPersistedAbsence(expectedAbsence));
    }
}
