package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.Annonce;
import com.mamadou.scolaire.domain.Authority;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.repository.InscriptionRepository;
import com.mamadou.scolaire.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Determine les cibles (roles et classes) d'un utilisateur pour les annonces.
 */
@Service
public class AnnonceAudienceService {

    private final UserRepository userRepository;

    private final InscriptionRepository inscriptionRepository;

    public AnnonceAudienceService(UserRepository userRepository, InscriptionRepository inscriptionRepository) {
        this.userRepository = userRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    @Transactional(readOnly = true)
    public Set<String> roles(String login) {
        return userRepository
            .findOneWithAuthoritiesByLogin(login)
            .map(user -> user.getAuthorities().stream().map(Authority::getName).collect(Collectors.toSet()))
            .orElseGet(HashSet::new);
    }

    @Transactional(readOnly = true)
    public Set<Long> classes(String login) {
        Set<Long> classes = new HashSet<>();
        classes.addAll(inscriptionRepository.findCurrentClasseIdsByEleveLogin(login));
        classes.addAll(inscriptionRepository.findCurrentClasseIdsByParentLogin(login));
        return classes;
    }

    public boolean estVisible(Annonce annonce, Set<String> roles, Set<Long> classes) {
        if (annonce.getRoles().isEmpty() && annonce.getClasses().isEmpty()) {
            return true;
        }
        if (annonce.getRoles().stream().anyMatch(roles::contains)) {
            return true;
        }
        return annonce.getClasses().stream().map(Classe::getId).anyMatch(classes::contains);
    }
}
