package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.service.EtablissementInvalideException;
import com.mamadou.scolaire.service.EtablissementService;
import com.mamadou.scolaire.service.dto.EtablissementDTO;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * Administration des etablissements, reservee au super-administrateur.
 */
@RestController
@RequestMapping("/api/admin/etablissements")
@PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
public class AdminEtablissementResource {

    private static final Logger LOG = LoggerFactory.getLogger(AdminEtablissementResource.class);

    private static final String ENTITY_NAME = "etablissement";

    @Value("${jhipster.clientApp.name:gestionEcole}")
    private String applicationName;

    private final EtablissementService etablissementService;

    public AdminEtablissementResource(EtablissementService etablissementService) {
        this.etablissementService = etablissementService;
    }

    /** Liste toutes les ecoles, actives ou non. */
    @GetMapping("")
    public List<Etablissement> all() {
        LOG.debug("REST request to get all Etablissements");
        return etablissementService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Etablissement> get(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Etablissement : {}", id);
        return ResponseUtil.wrapOrNotFound(etablissementService.findOne(id));
    }

    @PostMapping("")
    public ResponseEntity<Etablissement> create(@Valid @RequestBody EtablissementDTO dto) throws URISyntaxException {
        LOG.debug("REST request to create Etablissement : {}", dto);
        if (dto.id() != null) {
            throw new BadRequestAlertException("Un nouvel etablissement ne peut pas avoir d'identifiant", ENTITY_NAME, "idexists");
        }
        Etablissement etablissement;
        try {
            etablissement = etablissementService.create(dto);
        } catch (EtablissementInvalideException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorKey());
        }
        return ResponseEntity.created(new URI("/api/admin/etablissements/" + etablissement.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, etablissement.getId().toString()))
            .body(etablissement);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Etablissement> update(@PathVariable("id") Long id, @Valid @RequestBody EtablissementDTO dto) {
        LOG.debug("REST request to update Etablissement {} : {}", id, dto);
        Etablissement etablissement;
        try {
            etablissement = etablissementService.update(id, dto);
        } catch (EtablissementInvalideException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorKey());
        }
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, etablissement.getId().toString()))
            .body(etablissement);
    }
}
