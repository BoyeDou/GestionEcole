package com.mamadou.scolaire.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.repository.ParentRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class ParentResourceIT {

    @Autowired
    private MockMvc restParentMockMvc;

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void createParentShouldCreateLoginAccount() throws Exception {
        restParentMockMvc
            .perform(
                post("/api/parents")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"prenom\":\"Awa\",\"nom\":\"Diallo\",\"telephone\":\"770000001\"}")
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.prenom").value("Awa"))
            .andExpect(jsonPath("$.nom").value("Diallo"))
            .andExpect(jsonPath("$.telephone").value("770000001"))
            .andExpect(jsonPath("$.userLogin").value("770000001"))
            .andExpect(jsonPath("$.nombreEnfants").value(0));

        assertThat(userRepository.findOneByLogin("770000001")).isPresent();
        assertThat(parentRepository.findByTelephone("770000001").map(Parent::getUserLogin).orElse(null)).isEqualTo("770000001");
        assertThat(
            userRepository
                .findOneByLogin("770000001")
                .map(user ->
                    user
                        .getAuthorities()
                        .stream()
                        .anyMatch(authority -> AuthoritiesConstants.PARENT.equals(authority.getName()))
                )
                .orElse(false)
        ).isTrue();
    }

    @Test
    @Transactional
    void createParentWithInvalidPhoneShouldBeRejected() throws Exception {
        restParentMockMvc
            .perform(
                post("/api/parents")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"prenom\":\"Awa\",\"nom\":\"Diallo\",\"telephone\":\"77000001\"}")
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void createParentWithDuplicatePhoneShouldBeRejected() throws Exception {
        parentRepository.saveAndFlush(new Parent().prenom("Awa").nom("Diallo").telephone("770000003"));

        restParentMockMvc
            .perform(
                post("/api/parents")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"prenom\":\"Moussa\",\"nom\":\"Sow\",\"telephone\":\"770000003\"}")
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void updateParentPhoneShouldRenameLoginAndChildren() throws Exception {
        Parent parent = parentRepository.saveAndFlush(new Parent().prenom("Awa").nom("Diallo").telephone("770000004"));
        jdbcTemplate.update(
            "insert into eleve (id, matricule, prenom, nom, datnaiss, user_login, parent_login, parent_id) values (?, ?, ?, ?, ?, ?, ?, ?)",
            9_999_101L,
            "EPARENT001",
            "Enfant",
            "Diallo",
            LocalDate.of(2012, 3, 3),
            "eparent001",
            "770000004",
            parent.getId()
        );

        restParentMockMvc
            .perform(
                put("/api/parents/" + parent.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"id\":" + parent.getId() + ",\"prenom\":\"Awa\",\"nom\":\"Diallo\",\"telephone\":\"770000005\"}")
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.telephone").value("770000005"))
            .andExpect(jsonPath("$.userLogin").value("770000005"))
            .andExpect(jsonPath("$.nombreEnfants").value(1));

        assertThat(parentRepository.findByTelephone("770000005")).isPresent();
        assertThat(jdbcTemplate.queryForObject("select parent_login from eleve where id = 9999101", String.class)).isEqualTo("770000005");
    }

    @Test
    @Transactional
    void deleteParentShouldDetachChildrenAndRemoveAccount() throws Exception {
        Parent parent = parentRepository.saveAndFlush(new Parent().prenom("Awa").nom("Diallo").telephone("770000006"));
        jdbcTemplate.update(
            "insert into eleve (id, matricule, prenom, nom, datnaiss, user_login, parent_login, parent_id) values (?, ?, ?, ?, ?, ?, ?, ?)",
            9_999_102L,
            "EPARENT002",
            "Enfant",
            "Diallo",
            LocalDate.of(2012, 4, 4),
            "eparent002",
            "770000006",
            parent.getId()
        );

        restParentMockMvc.perform(delete("/api/parents/" + parent.getId())).andExpect(status().isNoContent());
        parentRepository.flush();

        Parent archived = parentRepository.findById(parent.getId()).orElseThrow();
        assertThat(archived.isArchive()).isTrue();
        assertThat(jdbcTemplate.queryForObject("select parent_id from eleve where id = 9999102", Long.class)).isEqualTo(parent.getId());
        assertThat(jdbcTemplate.queryForObject("select parent_login from eleve where id = 9999102", String.class)).isEqualTo("770000006");
    }

    @Test
    @Transactional
    void listParentsShouldReturnCreatedParents() throws Exception {
        parentRepository.saveAndFlush(new Parent().prenom("Awa").nom("Diallo").telephone("770000007"));

        restParentMockMvc
            .perform(get("/api/parents"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.telephone == '770000007')].nom").value("Diallo"));
    }
}
