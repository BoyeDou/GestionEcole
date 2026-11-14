package com.mamadou.scolaire.repository;

import com.mamadou.scolaire.domain.Parent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {
    List<Parent> findAllByOrderByNomAscPrenomAsc();

    Optional<Parent> findByTelephone(String telephone);

    boolean existsByTelephone(String telephone);
}
