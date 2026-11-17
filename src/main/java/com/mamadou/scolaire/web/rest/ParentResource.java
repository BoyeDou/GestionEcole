package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.ParentRepository;
import com.mamadou.scolaire.repository.UserRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.service.UserService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mamadou.scolaire.domain.Parent}.
 * Le numero de telephone (9 chiffres) sert d'identifiant de connexion au parent.
 */
@RestController
@RequestMapping("/api/parents")
@Transactional
public class ParentResource {

    private static final Logger LOG = LoggerFactory.getLogger(ParentResource.class);

    private static final String ENTITY_NAME = "parent";

    private static final Pattern TELEPHONE_PATTERN = Pattern.compile("\\d{9}");

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final ParentRepository parentRepository;

    private final EleveRepository eleveRepository;

    private final UserRepository userRepository;

    private final UserService userService;

    public ParentResource(
        ParentRepository parentRepository,
        EleveRepository eleveRepository,
        UserRepository userRepository,
        UserService userService
    ) {
        this.parentRepository = parentRepository;
        this.eleveRepository = eleveRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    /**
     * {@code POST  /parents} : Create a new parent and its login account.
     */
    @PostMapping("")
    public ResponseEntity<ParentDTO> createParent(@Valid @RequestBody Parent parent) throws URISyntaxException {
        LOG.debug("REST request to save Parent : {}", parent);
        if (parent.getId() != null) {
            throw new BadRequestAlertException("A new parent cannot already have an ID", ENTITY_NAME, "idexists");
        }
        String telephone = normaliserTelephone(parent.getTelephone());
        verifierTelephone(telephone, null);
        parent.setTelephone(telephone);
        parent.setUserLogin(null);
        parent = parentRepository.save(parent);

        if (userRepository.findOneByLogin(telephone).isPresent()) {
            throw new BadRequestAlertException(
                "Ce numero de telephone est deja utilise par un autre compte",
                ENTITY_NAME,
                "telephoneexists"
            );
        }
        userService.createAccount(
            telephone,
            UserService.DEFAULT_ACCOUNT_PASSWORD,
            parent.getPrenom(),
            parent.getNom(),
            telephone + "@douschool.local",
            AuthoritiesConstants.PARENT
        );
        parent.setUserLogin(telephone);
        parent = parentRepository.save(parent);

        return ResponseEntity.created(new URI("/api/parents/" + parent.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, parent.getId().toString()))
            .body(toDTO(parent));
    }

    /**
     * {@code PUT  /parents/:id} : Updates an existing parent.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ParentDTO> updateParent(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Parent parent
    ) throws URISyntaxException {
        LOG.debug("REST request to update Parent : {}, {}", id, parent);
        if (parent.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, parent.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }
        Parent existing = parentRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        String telephone = normaliserTelephone(parent.getTelephone());
        verifierTelephone(telephone, existing.getId());
        parent.setTelephone(telephone);
        parent.setUserLogin(telephone);

        boolean telephoneModifie = !telephone.equals(existing.getTelephone());
        if (telephoneModifie) {
            if (userRepository.findOneByLogin(telephone).isPresent()) {
                throw new BadRequestAlertException(
                    "Ce numero de telephone est deja utilise par un autre compte",
                    ENTITY_NAME,
                    "telephoneexists"
                );
            }
            if (existing.getUserLogin() != null) {
                userService.renameAccount(existing.getUserLogin(), telephone, parent.getPrenom(), parent.getNom());
            }
            // Les eleves rattaches utilisent le telephone comme login parent.
            for (Eleve enfant : eleveRepository.findByParentId(existing.getId())) {
                enfant.setParentLogin(telephone);
                eleveRepository.save(enfant);
            }
        }

        if (existing.getUserLogin() == null) {
            if (userRepository.findOneByLogin(telephone).isPresent()) {
                throw new BadRequestAlertException(
                    "Ce numero de telephone est deja utilise par un autre compte",
                    ENTITY_NAME,
                    "telephoneexists"
                );
            }
            userService.createAccount(
                telephone,
                UserService.DEFAULT_ACCOUNT_PASSWORD,
                parent.getPrenom(),
                parent.getNom(),
                telephone + "@douschool.local",
                AuthoritiesConstants.PARENT
            );
        }

        parent = parentRepository.save(parent);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, parent.getId().toString()))
            .body(toDTO(parent));
    }

    /**
     * {@code GET  /parents} : get all the parents.
     */
    @GetMapping("")
    public List<ParentDTO> getAllParents() {
        LOG.debug("REST request to get all Parents");
        return parentRepository.findAllByOrderByNomAscPrenomAsc().stream().map(this::toDTO).toList();
    }

    /**
     * {@code GET  /parents/:id} : get the "id" parent.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ParentDTO> getParent(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Parent : {}", id);
        return ResponseUtil.wrapOrNotFound(parentRepository.findById(id).map(this::toDTO));
    }

    /**
     * {@code DELETE  /parents/:id} : delete the "id" parent.
     * Les eleves rattaches sont detaches et le compte de connexion est supprime.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParent(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Parent : {}", id);
        Optional<Parent> parent = parentRepository.findById(id);
        if (parent.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Parent entity = parent.orElseThrow();
        for (Eleve enfant : eleveRepository.findByParentId(id)) {
            enfant.setParent(null);
            enfant.setParentLogin(null);
            eleveRepository.save(enfant);
        }
        if (entity.getUserLogin() != null) {
            userService.deleteUser(entity.getUserLogin());
        } else if (entity.getTelephone() != null) {
            userService.deleteUser(entity.getTelephone());
        }
        parentRepository.delete(entity);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private String normaliserTelephone(String telephone) {
        return telephone == null ? null : telephone.trim();
    }

    private void verifierTelephone(String telephone, Long id) {
        if (telephone == null || !TELEPHONE_PATTERN.matcher(telephone).matches()) {
            throw new BadRequestAlertException(
                "Le numero de telephone doit contenir exactement 9 chiffres",
                ENTITY_NAME,
                "telephoneinvalide"
            );
        }
        parentRepository
            .findByTelephone(telephone)
            .filter(parent -> !Objects.equals(parent.getId(), id))
            .ifPresent(parent -> {
                throw new BadRequestAlertException(
                    "Ce numero de telephone est deja utilise par un autre parent",
                    ENTITY_NAME,
                    "telephoneexists"
                );
            });
    }

    private ParentDTO toDTO(Parent parent) {
        long nombreEnfants = parent.getId() == null ? 0 : eleveRepository.findByParentId(parent.getId()).size();
        return new ParentDTO(
            parent.getId(),
            parent.getPrenom(),
            parent.getNom(),
            parent.getTelephone(),
            parent.getUserLogin(),
            nombreEnfants
        );
    }

    public record ParentDTO(Long id, String prenom, String nom, String telephone, String userLogin, long nombreEnfants) {}
}
