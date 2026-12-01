package com.labo.rendezvous;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {

    List<Creneau> findByDateBetweenOrderByDateAscHeureDebutAsc(LocalDate debut, LocalDate fin);

    boolean existsByDateAndHeureDebut(LocalDate date, LocalTime heureDebut);

    /**
     * Verrouille la ligne du créneau le temps de la réservation : deux
     * réservations simultanées ne peuvent pas dépasser la capacité (RG9).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Creneau c where c.id = :id")
    Optional<Creneau> verrouiller(@Param("id") Long id);
}
