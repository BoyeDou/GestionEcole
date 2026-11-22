package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.domain.Parent;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.repository.ParentRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recherche globale dans les principales entites de l'etablissement.
 */
@RestController
@RequestMapping("/api/search")
@Transactional(readOnly = true)
@PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
public class SearchResource {

    private static final int LIMITE_PAR_CATEGORIE = 5;

    private final EleveRepository eleveRepository;
    private final ParentRepository parentRepository;
    private final ClasseRepository classeRepository;
    private final EnseignantRepository enseignantRepository;

    public SearchResource(
        EleveRepository eleveRepository,
        ParentRepository parentRepository,
        ClasseRepository classeRepository,
        EnseignantRepository enseignantRepository
    ) {
        this.eleveRepository = eleveRepository;
        this.parentRepository = parentRepository;
        this.classeRepository = classeRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @GetMapping("")
    public SearchResponse search(@RequestParam("q") String q) {
        String terme = q == null ? "" : q.trim();
        if (terme.length() < 2) {
            return new SearchResponse(List.of());
        }
        PageRequest limite = PageRequest.of(0, LIMITE_PAR_CATEGORIE);
        List<SearchItem> resultats = new ArrayList<>();

        for (Eleve eleve : eleveRepository.search(terme, limite)) {
            resultats.add(
                new SearchItem(
                    "ELEVE",
                    eleve.getId(),
                    nomComplet(eleve.getPrenom(), eleve.getNom()),
                    eleve.getMatricule(),
                    "/eleve/" + eleve.getId() + "/view"
                )
            );
        }
        for (Parent parent : parentRepository.search(terme, limite)) {
            resultats.add(
                new SearchItem(
                    "PARENT",
                    parent.getId(),
                    nomComplet(parent.getPrenom(), parent.getNom()),
                    parent.getTelephone(),
                    "/parent/" + parent.getId() + "/edit"
                )
            );
        }
        for (Classe classe : classeRepository.search(terme, limite)) {
            resultats.add(new SearchItem("CLASSE", classe.getId(), classe.getNomclasse(), null, "/classe/" + classe.getId() + "/view"));
        }
        for (Enseignant enseignant : enseignantRepository.search(terme, limite)) {
            resultats.add(
                new SearchItem(
                    "ENSEIGNANT",
                    enseignant.getId(),
                    nomComplet(enseignant.getPrenom(), enseignant.getNom()),
                    enseignant.getMatricule(),
                    "/enseignant/" + enseignant.getId() + "/view"
                )
            );
        }
        return new SearchResponse(resultats);
    }

    private String nomComplet(String prenom, String nom) {
        return ((prenom == null ? "" : prenom + " ") + (nom == null ? "" : nom)).trim();
    }

    public record SearchItem(String type, Long id, String libelle, String detail, String lien) {}

    public record SearchResponse(List<SearchItem> resultats) {}
}
