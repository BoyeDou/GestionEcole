package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Enseignant;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.EnseignantRepository;
import com.mamadou.scolaire.security.AuthoritiesConstants;
import java.util.Locale;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cree les comptes de connexion manquants pour les eleves et enseignants deja enregistres.
 *
 * <p>Les nouvelles fiches recoivent leur compte des leur creation. Ce service sert de
 * rattrapage pour les donnees existantes (jeu de demonstration, fiches creees avant la
 * mise en place des comptes automatiques).</p>
 */
@Service
public class CompteBackfillService {

    private static final Logger LOG = LoggerFactory.getLogger(CompteBackfillService.class);

    /** Un login doit rester compatible avec la contrainte de validation du compte utilisateur. */
    private static final Pattern LOGIN_VALIDE = Pattern.compile("[A-Za-z0-9._-]+");

    private final EleveRepository eleveRepository;

    private final EnseignantRepository enseignantRepository;

    private final UserService userService;

    public CompteBackfillService(EleveRepository eleveRepository, EnseignantRepository enseignantRepository, UserService userService) {
        this.eleveRepository = eleveRepository;
        this.enseignantRepository = enseignantRepository;
        this.userService = userService;
    }

    /**
     * Cree un compte pour chaque eleve/enseignant qui possede un matricule mais pas encore
     * de compte de connexion. Les fiches sans matricule sont ignorees : elles recevront un
     * compte lorsqu'elles seront modifiees ou recreees.
     *
     * @return le nombre de comptes crees.
     */
    @Transactional
    public int backfill() {
        int comptes = 0;
        for (Eleve eleve : eleveRepository.findAll()) {
            if (eleve.getUserLogin() == null || eleve.getUserLogin().isBlank()) {
                comptes += creerCompteEleve(eleve);
            }
        }
        for (Enseignant enseignant : enseignantRepository.findAll()) {
            if (enseignant.getUserLogin() == null || enseignant.getUserLogin().isBlank()) {
                comptes += creerCompteEnseignant(enseignant);
            }
        }
        if (comptes > 0) {
            LOG.info("{} compte(s) de connexion cree(s) pour les eleves/enseignants existants", comptes);
        }
        return comptes;
    }

    private int creerCompteEleve(Eleve eleve) {
        String matricule = eleve.getMatricule();
        if (!loginValide(matricule)) {
            return 0;
        }
        String login = matricule.toLowerCase(Locale.ROOT);
        userService.createAccount(
            login,
            UserService.DEFAULT_ACCOUNT_PASSWORD,
            eleve.getPrenom(),
            eleve.getNom(),
            login + "@douschool.local",
            AuthoritiesConstants.ELEVE
        );
        eleve.setUserLogin(login);
        eleveRepository.save(eleve);
        return 1;
    }

    private int creerCompteEnseignant(Enseignant enseignant) {
        String matricule = enseignant.getMatricule();
        if (!loginValide(matricule)) {
            return 0;
        }
        String login = matricule.toLowerCase(Locale.ROOT);
        userService.createAccount(
            login,
            UserService.DEFAULT_ACCOUNT_PASSWORD,
            enseignant.getPrenom(),
            enseignant.getNom(),
            login + "@douschool.local",
            AuthoritiesConstants.PROFESSEUR
        );
        enseignant.setUserLogin(login);
        enseignantRepository.save(enseignant);
        return 1;
    }

    private boolean loginValide(String matricule) {
        return matricule != null && LOGIN_VALIDE.matcher(matricule).matches();
    }
}
