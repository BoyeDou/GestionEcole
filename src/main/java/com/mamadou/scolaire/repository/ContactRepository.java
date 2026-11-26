package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Contact;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Contact entity.
 */
@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    Optional<Contact> findByProprietaireLoginAndContactLogin(String proprietaireLogin, String contactLogin);

    List<Contact> findByProprietaireLoginAndStatutOrderByContactLogin(String proprietaireLogin, String statut);

    List<Contact> findByContactLoginAndStatutOrderByDateDemandeDesc(String contactLogin, String statut);

    List<Contact> findByProprietaireLoginAndStatutOrderByDateDemandeDesc(String proprietaireLogin, String statut);

    boolean existsByProprietaireLoginAndContactLoginAndStatut(String proprietaireLogin, String contactLogin, String statut);
}
