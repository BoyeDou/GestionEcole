package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Classe;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.domain.Etablissement;
import com.mamadou.scolaire.repository.ClasseRepository;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.EtablissementRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Verifie l'isolation des entites socles par etablissement via @TenantId.
 */
@IntegrationTest
class MultiTenantIsolationIT {

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private ClasseRepository classeRepository;

    @AfterEach
    void nettoyerContexte() {
        TenantContext.clear();
    }

    @Test
    void isole_les_eleves_et_classes_par_etablissement() {
        Etablissement ecoleA = creerEcole("A");
        Etablissement ecoleB = creerEcole("B");

        TenantContext.set(ecoleA.getId());
        Eleve eleveA = creerEleve("A");
        Classe classeA = creerClasse("A");
        assertThat(eleveA.getEtablissementId()).isEqualTo(ecoleA.getId());
        assertThat(classeA.getEtablissementId()).isEqualTo(ecoleA.getId());

        TenantContext.set(ecoleB.getId());
        assertThat(eleveRepository.findById(eleveA.getId())).isEmpty();
        assertThat(classeRepository.findById(classeA.getId())).isEmpty();
        assertThat(eleveRepository.findAll()).allMatch(eleve -> ecoleB.getId().equals(eleve.getEtablissementId()));

        Eleve eleveB = creerEleve("B");
        TenantContext.set(ecoleA.getId());
        assertThat(eleveRepository.findById(eleveA.getId())).isPresent();
        assertThat(eleveRepository.findById(eleveB.getId())).isEmpty();
        assertThat(eleveRepository.findAll()).allMatch(eleve -> ecoleA.getId().equals(eleve.getEtablissementId()));
        assertThat(classeRepository.findAll()).allMatch(classe -> ecoleA.getId().equals(classe.getEtablissementId()));
    }

    private Etablissement creerEcole(String suffixe) {
        Etablissement etablissement = new Etablissement();
        etablissement.setCode("TEST-" + suffixe + "-" + UUID.randomUUID().toString().substring(0, 8));
        etablissement.setNom("Ecole " + suffixe);
        etablissement.setActif(true);
        return etablissementRepository.saveAndFlush(etablissement);
    }

    private Eleve creerEleve(String suffixe) {
        Eleve eleve = new Eleve();
        eleve.setMatricule("MAT-" + suffixe + "-" + UUID.randomUUID().toString().substring(0, 8));
        eleve.setPrenom("Prenom" + suffixe);
        eleve.setNom("Nom" + suffixe);
        eleve.setDatnaiss(LocalDate.of(2012, 1, 15));
        return eleveRepository.saveAndFlush(eleve);
    }

    private Classe creerClasse(String suffixe) {
        Classe classe = new Classe();
        classe.setNomclasse("Classe " + suffixe + " " + UUID.randomUUID().toString().substring(0, 8));
        return classeRepository.saveAndFlush(classe);
    }
}
