package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Paiement;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Paiement entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByEleveIdInOrderByDatepaiementDesc(Collection<Long> eleveIds);
}
