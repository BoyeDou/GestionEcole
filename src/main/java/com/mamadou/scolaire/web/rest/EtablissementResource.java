package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.security.TenantContext;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultation de l'etablissement courant.
 *
 * <p>Phase 0 : seul l'etablissement porte par le jeton est expose. La liste
 * complete et la creation seront reservees au super-administrateur en phase 3.</p>
 */
@RestController
@RequestMapping("/api/etablissements")
public class EtablissementResource {

    private final EtablissementRepository etablissementRepository;

    public EtablissementResource(EtablissementRepository etablissementRepository) {
        this.etablissementRepository = etablissementRepository;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_SUPER_ADMIN')")
    public List<Etablissement> all() {
        return etablissementRepository.findByActifTrueOrderByNomAsc();
    }

    @GetMapping("/current")
    public ResponseEntity<Etablissement> current() {
        return TenantContext.get()
            .flatMap(etablissementRepository::findById)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
