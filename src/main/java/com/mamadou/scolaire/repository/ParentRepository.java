package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Parent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {
    List<Parent> findAllByOrderByNomAscPrenomAsc();

    Optional<Parent> findByTelephone(String telephone);

    boolean existsByTelephone(String telephone);

    @Query(
        "select parent from Parent parent where parent.archive = false and (lower(parent.nom) like lower(concat('%', :q, '%')) or lower(parent.prenom) like lower(concat('%', :q, '%')) or parent.telephone like concat('%', :q, '%'))"
    )
    List<Parent> search(@Param("q") String q, Pageable pageable);
}
