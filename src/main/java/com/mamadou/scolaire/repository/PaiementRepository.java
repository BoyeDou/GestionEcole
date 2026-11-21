package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Paiement;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Paiement entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByEleveIdInOrderByDatepaiementDesc(Collection<Long> eleveIds);

    List<Paiement> findByEleveId(Long eleveId);

    Optional<Paiement> findFirstByEleveIdAndFacture(Long eleveId, String facture);

    Optional<Paiement> findFirstByEleveIdAndFactureAndAnnuleFalse(Long eleveId, String facture);

    long countByAnnuleFalse();

    @EntityGraph(attributePaths = { "eleve" })
    @Query("select paiement from Paiement paiement")
    List<Paiement> findAllWithEagerRelationships();

    @EntityGraph(attributePaths = { "eleve" })
    @Query("select paiement from Paiement paiement where paiement.id = :id")
    Optional<Paiement> findOneWithEagerRelationships(@Param("id") Long id);

    @Modifying
    @Query("delete from Paiement paiement where paiement.eleve.id = :eleveId")
    int deleteByEleveId(@Param("eleveId") Long eleveId);
}
