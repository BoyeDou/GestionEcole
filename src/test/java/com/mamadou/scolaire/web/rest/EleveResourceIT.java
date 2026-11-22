package com.mamadou.scolaire.web.rest;

import static com.mamadou.scolaire.domain.EleveAsserts.*;
import static com.mamadou.scolaire.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Inscription;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.InscriptionRepository;
import com.mamadou.scolaire.repository.ParentRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.service.MatriculeGenerator;
import com.mamadou.scolaire.service.UserService;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link EleveResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class EleveResourceIT {

    private static final String DEFAULT_PRENOM = "AAAAAAAAAA";
    private static final String UPDATED_PRENOM = "BBBBBBBBBB";

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_SEXE = "AAAAAAAAAA";
    private static final String UPDATED_SEXE = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATNAISS = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATNAISS = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_ADRESSE = "AAAAAAAAAA";
    private static final String UPDATED_ADRESSE = "BBBBBBBBBB";

    private static final String DEFAULT_MATRICULE = MatriculeGenerator.forEleve(DEFAULT_PRENOM, DEFAULT_NOM, DEFAULT_DATNAISS);
    private static final String UPDATED_MATRICULE = MatriculeGenerator.forEleve(UPDATED_PRENOM, UPDATED_NOM, UPDATED_DATNAISS);

    private static final String ENTITY_API_URL = "/api/eleves";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private ClasseRepository classeRepository;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEleveMockMvc;

    private Eleve eleve;

    private Eleve insertedEleve;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Eleve createEntity() {
        return new Eleve()
            .matricule(DEFAULT_MATRICULE)
            .prenom(DEFAULT_PRENOM)
            .nom(DEFAULT_NOM)
            .sexe(DEFAULT_SEXE)
            .datnaiss(DEFAULT_DATNAISS)
            .adresse(DEFAULT_ADRESSE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Eleve createUpdatedEntity() {
        return new Eleve()
            .matricule(UPDATED_MATRICULE)
            .prenom(UPDATED_PRENOM)
            .nom(UPDATED_NOM)
            .sexe(UPDATED_SEXE)
            .datnaiss(UPDATED_DATNAISS)
            .adresse(UPDATED_ADRESSE);
    }

    @BeforeEach
    void initTest() {
        eleve = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEleve != null) {
            eleveRepository.delete(insertedEleve);
            insertedEleve = null;
        }
    }

    @Test
    @Transactional
    void createEleve() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Eleve
        var returnedEleve = om.readValue(
            restEleveMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Eleve.class
        );

        // Validate the Eleve in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertEleveUpdatableFieldsEquals(returnedEleve, getPersistedEleve(returnedEleve));

        insertedEleve = returnedEleve;
    }

    @Test
    @Transactional
    void createEleveCreatesLoginAccount() throws Exception {
        var returnedEleve = om.readValue(
            restEleveMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Eleve.class
        );
        insertedEleve = returnedEleve;

        String login = DEFAULT_MATRICULE.toLowerCase();
        assertThat(returnedEleve.getUserLogin()).isEqualTo(login);

        var account = userRepository.findOneByLogin(login).orElseThrow();
        assertThat(account.isActivated()).isTrue();
        assertThat(account.getEmail()).isEqualTo(login + "@douschool.local");
        assertThat(passwordEncoder.matches(UserService.DEFAULT_ACCOUNT_PASSWORD, account.getPassword())).isTrue();
        assertThat(account.getAuthorities()).extracting("name").containsExactly("ROLE_ELEVE");
    }

    @Test
    @Transactional
    void createEleveWithParentSynchronisesParentLogin() throws Exception {
        Parent parent = parentRepository.saveAndFlush(new Parent().prenom("Awa").nom("Diallo").telephone("770000099"));
        eleve.setParent(parent);

        var returnedEleve = om.readValue(
            restEleveMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parent.id").value(parent.getId()))
                .andExpect(jsonPath("$.parentLogin").value("770000099"))
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Eleve.class
        );
        insertedEleve = returnedEleve;

        assertThat(returnedEleve.getParent()).isNotNull();
        assertThat(returnedEleve.getParentLogin()).isEqualTo("770000099");
    }

    @Test
    @Transactional
    void createEleveWithExistingId() throws Exception {
        // Create the Eleve with an existing ID
        eleve.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEleveMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
            .andExpect(status().isBadRequest());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPrenomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        eleve.setPrenom(null);

        // Create the Eleve, which fails.

        restEleveMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllEleves() throws Exception {
        // Initialize the database
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        // Get all the eleveList
        restEleveMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(eleve.getId().intValue())))
            .andExpect(jsonPath("$.[*].matricule").value(hasItem(DEFAULT_MATRICULE)))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].sexe").value(hasItem(DEFAULT_SEXE)))
            .andExpect(jsonPath("$.[*].datnaiss").value(hasItem(DEFAULT_DATNAISS.toString())))
            .andExpect(jsonPath("$.[*].adresse").value(hasItem(DEFAULT_ADRESSE)));
    }

    @Test
    @Transactional
    void getAllElevesWithPagination() throws Exception {
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        restEleveMockMvc
            .perform(get(ENTITY_API_URL + "?page=0&size=1&sort=matricule,asc"))
            .andExpect(status().isOk())
            .andExpect(header().exists("X-Total-Count"))
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$.[0].id").value(eleve.getId().intValue()));
    }

    @Test
    @Transactional
    void exportElevesCsv() throws Exception {
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        restEleveMockMvc
            .perform(get(ENTITY_API_URL + "/export"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("eleves.csv")))
            .andExpect(content().string(containsString("Matricule;Prenom;Nom")))
            .andExpect(content().string(containsString(DEFAULT_MATRICULE)));
    }

    @Test
    @Transactional
    void getAllElevesFilteredByClasse() throws Exception {
        Classe classe = classeRepository.saveAndFlush(new Classe().nomclasse("6e FILTRE"));
        Eleve inscrit = eleveRepository.saveAndFlush(
            new Eleve().matricule("EFILTRE001").prenom("Awa").nom("Inscrite").datnaiss(LocalDate.of(2012, 1, 1))
        );
        eleveRepository.saveAndFlush(
            new Eleve().matricule("EFILTRE002").prenom("Moussa").nom("Externe").datnaiss(LocalDate.of(2012, 2, 2))
        );
        Inscription inscription = new Inscription().dateinscription(LocalDate.now()).anneeScolaire("2026-2027");
        inscription.setClasse(classe);
        inscription.setEleve(inscrit);
        inscriptionRepository.saveAndFlush(inscription);

        restEleveMockMvc
            .perform(get(ENTITY_API_URL + "?classeId=" + classe.getId() + "&page=0&size=10&sort=matricule,asc"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "1"))
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$.[0].matricule").value("EFILTRE001"));
    }

    @Test
    @Transactional
    void getEleve() throws Exception {
        // Initialize the database
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        // Get the eleve
        restEleveMockMvc
            .perform(get(ENTITY_API_URL_ID, eleve.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(eleve.getId().intValue()))
            .andExpect(jsonPath("$.matricule").value(DEFAULT_MATRICULE))
            .andExpect(jsonPath("$.prenom").value(DEFAULT_PRENOM))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.sexe").value(DEFAULT_SEXE))
            .andExpect(jsonPath("$.datnaiss").value(DEFAULT_DATNAISS.toString()))
            .andExpect(jsonPath("$.adresse").value(DEFAULT_ADRESSE));
    }

    @Test
    @Transactional
    void getNonExistingEleve() throws Exception {
        // Get the eleve
        restEleveMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEleve() throws Exception {
        // Initialize the database
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the eleve
        Eleve updatedEleve = eleveRepository.findById(eleve.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEleve are not directly saved in db
        em.detach(updatedEleve);
        updatedEleve
            .matricule(UPDATED_MATRICULE)
            .prenom(UPDATED_PRENOM)
            .nom(UPDATED_NOM)
            .sexe(UPDATED_SEXE)
            .datnaiss(UPDATED_DATNAISS)
            .adresse(UPDATED_ADRESSE);

        restEleveMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedEleve.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedEleve))
            )
            .andExpect(status().isOk());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEleveToMatchAllProperties(updatedEleve);
    }

    @Test
    @Transactional
    void putNonExistingEleve() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        eleve.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEleveMockMvc
            .perform(put(ENTITY_API_URL_ID, eleve.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
            .andExpect(status().isBadRequest());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEleve() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        eleve.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEleveMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(eleve))
            )
            .andExpect(status().isBadRequest());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEleve() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        eleve.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEleveMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(eleve)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEleveWithPatch() throws Exception {
        // Initialize the database
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the eleve using partial update
        Eleve partialUpdatedEleve = new Eleve();
        partialUpdatedEleve.setId(eleve.getId());

        partialUpdatedEleve.adresse(UPDATED_ADRESSE);

        restEleveMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEleve.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEleve))
            )
            .andExpect(status().isOk());

        // Validate the Eleve in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEleveUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedEleve, eleve), getPersistedEleve(eleve));
    }

    @Test
    @Transactional
    void fullUpdateEleveWithPatch() throws Exception {
        // Initialize the database
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the eleve using partial update
        Eleve partialUpdatedEleve = new Eleve();
        partialUpdatedEleve.setId(eleve.getId());

        partialUpdatedEleve
            .matricule(UPDATED_MATRICULE)
            .prenom(UPDATED_PRENOM)
            .nom(UPDATED_NOM)
            .sexe(UPDATED_SEXE)
            .datnaiss(UPDATED_DATNAISS)
            .adresse(UPDATED_ADRESSE);

        restEleveMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEleve.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEleve))
            )
            .andExpect(status().isOk());

        // Validate the Eleve in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEleveUpdatableFieldsEquals(partialUpdatedEleve, getPersistedEleve(partialUpdatedEleve));
    }

    @Test
    @Transactional
    void patchNonExistingEleve() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        eleve.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEleveMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, eleve.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(eleve))
            )
            .andExpect(status().isBadRequest());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEleve() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        eleve.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEleveMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(eleve))
            )
            .andExpect(status().isBadRequest());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEleve() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        eleve.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEleveMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(eleve)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Eleve in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEleve() throws Exception {
        // Initialize the database
        insertedEleve = eleveRepository.saveAndFlush(eleve);

        // Archive the eleve: the row is kept for traceability, so the repository
        // count does not decrease.
        restEleveMockMvc
            .perform(delete(ENTITY_API_URL_ID, eleve.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        Eleve archived = eleveRepository.findById(eleve.getId()).orElseThrow();
        assertThat(archived.isArchive()).isTrue();
    }

    protected long getRepositoryCount() {
        return eleveRepository.count();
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

    protected Eleve getPersistedEleve(Eleve eleve) {
        return eleveRepository.findById(eleve.getId()).orElseThrow();
    }

    protected void assertPersistedEleveToMatchAllProperties(Eleve expectedEleve) {
        assertEleveAllPropertiesEquals(expectedEleve, getPersistedEleve(expectedEleve));
    }

    protected void assertPersistedEleveToMatchUpdatableProperties(Eleve expectedEleve) {
        assertEleveAllUpdatablePropertiesEquals(expectedEleve, getPersistedEleve(expectedEleve));
    }
}
