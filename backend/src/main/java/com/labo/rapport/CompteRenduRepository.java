package com.labo.rapport;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompteRenduRepository extends JpaRepository<CompteRendu, Long> {

    Optional<CompteRendu> findByDemandeId(Long demandeId);

    boolean existsByDemandeId(Long demandeId);
}
