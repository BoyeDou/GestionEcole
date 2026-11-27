package com.mamadou.scolaire.web.rest;

import com.mamadou.scolaire.domain.Annonce;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.repository.AnnonceRepository;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.service.AnnonceAudienceService;
import com.mamadou.scolaire.service.AuditService;
import com.mamadou.scolaire.web.rest.errors.BadRequestAlertException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Tableau d'affichage : annonces ciblees par role ou par classe.
 */
@RestController
@RequestMapping("/api/annonces")
@Transactional
@PreAuthorize("isAuthenticated()")
public class AnnonceResource {

    private static final Logger LOG = LoggerFactory.getLogger(AnnonceResource.class);

    private static final String ENTITY_NAME = "annonce";

    private static final Set<String> ROLES_AUTORISES = Set.of(
        AuthoritiesConstants.ADMIN,
        AuthoritiesConstants.DIRECTION,
        AuthoritiesConstants.PROFESSEUR,
        AuthoritiesConstants.ELEVE,
        AuthoritiesConstants.PARENT,
        AuthoritiesConstants.USER
    );

    private final AnnonceRepository annonceRepository;

    private final ClasseRepository classeRepository;

    private final AnnonceAudienceService audienceService;

    private final AuditService auditService;

    public AnnonceResource(
        AnnonceRepository annonceRepository,
        ClasseRepository classeRepository,
        AnnonceAudienceService audienceService,
        AuditService auditService
    ) {
        this.annonceRepository = annonceRepository;
        this.classeRepository = classeRepository;
        this.audienceService = audienceService;
        this.auditService = auditService;
    }

    @GetMapping("")
    public List<AnnonceDTO> getAnnonces() {
        String login = currentLogin();
        Set<String> roles = audienceService.roles(login);
        Set<Long> classes = audienceService.classes(login);
        return annonceRepository
            .findActives(Instant.now())
            .stream()
            .filter(annonce -> audienceService.estVisible(annonce, roles, classes))
            .map(this::toDTO)
            .toList();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
    public List<AnnonceDTO> getAll() {
        return annonceRepository.findAllByOrderByEpingleeDescDateCreationDesc().stream().map(this::toDTO).toList();
    }

    @PostMapping("")
    @PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
    public ResponseEntity<AnnonceDTO> creer(@RequestBody AnnonceRequest request) {
        valider(request);
        Annonce annonce = new Annonce();
        annonce.setAuteurLogin(currentLogin());
        annonce.setDateCreation(Instant.now());
        appliquer(annonce, request);
        annonce = annonceRepository.save(annonce);
        auditService.record("CREATE", "ANNONCE", annonce.getId(), annonce.getTitre());
        LOG.debug("Annonce {} creee", annonce.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(annonce));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
    public ResponseEntity<AnnonceDTO> modifier(@PathVariable("id") Long id, @RequestBody AnnonceRequest request) {
        valider(request);
        Annonce annonce = annonceRepository
            .findById(id)
            .filter(valeur -> !valeur.isArchive())
            .orElseThrow(() -> new BadRequestAlertException("Annonce introuvable", ENTITY_NAME, "annonceintrouvable"));
        appliquer(annonce, request);
        annonceRepository.save(annonce);
        auditService.record("UPDATE", "ANNONCE", id, annonce.getTitre());
        return ResponseEntity.ok(toDTO(annonce));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.ADMIN + "','" + AuthoritiesConstants.DIRECTION + "')")
    public ResponseEntity<Void> archiver(@PathVariable("id") Long id) {
        Annonce annonce = annonceRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Annonce introuvable", ENTITY_NAME, "annonceintrouvable"));
        annonce.setArchive(true);
        annonceRepository.save(annonce);
        auditService.record("ARCHIVE", "ANNONCE", id, annonce.getTitre());
        return ResponseEntity.noContent().build();
    }

    private void appliquer(Annonce annonce, AnnonceRequest request) {
        annonce.setTitre(request.titre().trim());
        annonce.setContenu(request.contenu().trim());
        annonce.setDateExpiration(request.dateExpiration());
        annonce.setEpinglee(request.epinglee());
        annonce.setRoles(normaliserRoles(request.roles()));
        annonce.setClasses(chargerClasses(request.classeIds()));
    }

    private void valider(AnnonceRequest request) {
        if (request == null || request.titre() == null || request.titre().isBlank()) {
            throw new BadRequestAlertException("Le titre est obligatoire", ENTITY_NAME, "annonceinvalide");
        }
        if (request.titre().trim().length() > 150) {
            throw new BadRequestAlertException("Le titre est trop long", ENTITY_NAME, "annonceinvalide");
        }
        if (request.contenu() == null || request.contenu().isBlank()) {
            throw new BadRequestAlertException("Le contenu est obligatoire", ENTITY_NAME, "annonceinvalide");
        }
        if (request.contenu().trim().length() > 4000) {
            throw new BadRequestAlertException("Le contenu est trop long", ENTITY_NAME, "annonceinvalide");
        }
    }

    private Set<String> normaliserRoles(Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return new HashSet<>();
        }
        Set<String> normalises = roles
            .stream()
            .filter(role -> role != null && !role.isBlank())
            .collect(Collectors.toSet());
        if (!ROLES_AUTORISES.containsAll(normalises)) {
            throw new BadRequestAlertException("Role cible invalide", ENTITY_NAME, "annonceinvalide");
        }
        return new HashSet<>(normalises);
    }

    private Set<Classe> chargerClasses(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> uniques = ids
            .stream()
            .filter(id -> id != null)
            .collect(Collectors.toSet());
        List<Classe> classes = classeRepository.findAllById(uniques);
        if (classes.size() != uniques.size()) {
            throw new BadRequestAlertException("Classe cible introuvable", ENTITY_NAME, "annonceinvalide");
        }
        return new HashSet<>(classes);
    }

    private AnnonceDTO toDTO(Annonce annonce) {
        List<String> roles = new ArrayList<>(annonce.getRoles());
        roles.sort(String::compareTo);
        List<ClasseDTO> classes = annonce
            .getClasses()
            .stream()
            .map(classe -> new ClasseDTO(classe.getId(), classe.getNomclasse()))
            .sorted(Comparator.comparing(ClasseDTO::nom, Comparator.nullsLast(String::compareToIgnoreCase)))
            .toList();
        return new AnnonceDTO(
            annonce.getId(),
            annonce.getTitre(),
            annonce.getContenu(),
            annonce.getAuteurLogin(),
            annonce.getDateCreation(),
            annonce.getDateExpiration(),
            annonce.isEpinglee(),
            annonce.isArchive(),
            roles,
            classes
        );
    }

    private String currentLogin() {
        return SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new AccessDeniedException("Utilisateur non connecte"));
    }

    public record AnnonceDTO(
        Long id,
        String titre,
        String contenu,
        String auteurLogin,
        Instant dateCreation,
        Instant dateExpiration,
        boolean epinglee,
        boolean archive,
        List<String> roles,
        List<ClasseDTO> classes
    ) {}

    public record ClasseDTO(Long id, String nom) {}

    public record AnnonceRequest(
        String titre,
        String contenu,
        Set<String> roles,
        Set<Long> classeIds,
        Instant dateExpiration,
        boolean epinglee
    ) {}
}
