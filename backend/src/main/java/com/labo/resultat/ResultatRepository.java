package com.labo.resultat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResultatRepository extends JpaRepository<Resultat, Long> {

    /** Feuille de paillasse : urgences d'abord, puis par ancienneté de la demande. */
    @Query("""
            select r from Resultat r
              join fetch r.ligneDemande l join fetch l.examen join fetch l.demande d join fetch d.patient
             order by d.urgence desc, d.dateCreation, d.id, l.id""")
    List<Resultat> tous();

    @Query("""
            select r from Resultat r
              join fetch r.ligneDemande l join fetch l.examen join fetch l.demande d join fetch d.patient
             where d.id = :demandeId order by l.id""")
    List<Resultat> deLaDemande(@Param("demandeId") Long demandeId);

    Optional<Resultat> findByLigneDemandeId(Long ligneDemandeId);

    long countByValeurIsNotNullAndVerrouilleFalse();
}
