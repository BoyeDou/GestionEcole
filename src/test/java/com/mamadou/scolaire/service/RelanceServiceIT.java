package com.mamadou.scolaire.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.Eleve;
import com.mamadou.scolaire.repository.EleveRepository;
import com.mamadou.scolaire.repository.NotificationRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
class RelanceServiceIT {

    @Autowired
    private RelanceService relanceService;

    @Autowired
    private EleveRepository eleveRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    @Transactional
    void shouldNotifyStudentsWithUnpaidInvoices() {
        eleveRepository.saveAndFlush(
            new Eleve()
                .matricule("ERELANCE01")
                .prenom("Awa")
                .nom("Relance")
                .datnaiss(LocalDate.of(2012, 1, 1))
                .userLogin("e2e_relance_eleve")
                .parentLogin("e2e_relance_parent")
        );

        RelanceService.RelanceResult result = relanceService.relancerImpayes();

        assertThat(result.elevesNotifies()).isGreaterThanOrEqualTo(1);
        assertThat(result.facturesImpayees()).isGreaterThanOrEqualTo(1);
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("e2e_relance_eleve")).isEqualTo(1);
        assertThat(notificationRepository.countByDestinataireLoginAndLueFalse("e2e_relance_parent")).isEqualTo(1);
    }
}
