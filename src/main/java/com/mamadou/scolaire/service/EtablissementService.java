package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.repository.EtablissementRepository;
import com.mamadou.scolaire.service.dto.EtablissementDTO;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion des etablissements par le super-administrateur.
 */
@Service
@Transactional
public class EtablissementService {

    public static final Long ID_ECOLE_PAR_DEFAUT = 1L;

    private final EtablissementRepository etablissementRepository;

    public EtablissementService(EtablissementRepository etablissementRepository) {
        this.etablissementRepository = etablissementRepository;
    }

    @Transactional(readOnly = true)
    public List<Etablissement> findAll() {
        return etablissementRepository.findAllByOrderByNomAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Etablissement> findOne(Long id) {
        return etablissementRepository.findById(id);
    }

    public Etablissement create(EtablissementDTO dto) {
        String code = normaliserCode(dto.code());
        verifierCodeUnique(code, null);
        Etablissement etablissement = new Etablissement();
        appliquer(etablissement, dto, code);
        etablissement.setActif(dto.actif() == null || dto.actif());
        return etablissementRepository.save(etablissement);
    }

    public Etablissement update(Long id, EtablissementDTO dto) {
        Etablissement etablissement = etablissementRepository
            .findById(id)
            .orElseThrow(() -> new EtablissementInvalideException("Etablissement introuvable", "notfound"));
        String code = normaliserCode(dto.code());
        verifierCodeUnique(code, id);
        boolean desactivation = Boolean.FALSE.equals(dto.actif());
        if (desactivation && ID_ECOLE_PAR_DEFAUT.equals(id)) {
            throw new EtablissementInvalideException("L'ecole par defaut ne peut pas etre desactivee", "defaultschool");
        }
        appliquer(etablissement, dto, code);
        if (dto.actif() != null) {
            etablissement.setActif(dto.actif());
        }
        return etablissementRepository.save(etablissement);
    }

    private void appliquer(Etablissement etablissement, EtablissementDTO dto, String code) {
        etablissement.setCode(code);
        etablissement.setNom(dto.nom().trim());
        etablissement.setAdresse(videOuNull(dto.adresse()));
        etablissement.setTelephone(videOuNull(dto.telephone()));
        etablissement.setEmail(videOuNull(dto.email()));
        etablissement.setLogoUrl(videOuNull(dto.logoUrl()));
    }

    private void verifierCodeUnique(String code, Long idExclu) {
        etablissementRepository
            .findByCodeIgnoreCase(code)
            .filter(existant -> idExclu == null || !idExclu.equals(existant.getId()))
            .ifPresent(existant -> {
                throw new EtablissementInvalideException("Une ecole avec ce code existe deja", "codeexists");
            });
    }

    private String normaliserCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private String videOuNull(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return valeur.trim();
    }
}
