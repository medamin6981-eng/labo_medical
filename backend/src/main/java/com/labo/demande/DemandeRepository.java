package com.labo.demande;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DemandeRepository extends JpaRepository<Demande, Long> {

    @Query("select d from Demande d join fetch d.patient order by d.dateCreation desc, d.id desc")
    List<Demande> toutes();

    @Query("select d from Demande d join fetch d.patient where d.patient.id = :patientId order by d.dateCreation desc, d.id desc")
    List<Demande> duPatient(@Param("patientId") Long patientId);

    /** RG7 : demandes d'un patient dans les statuts donnés (portail). */
    @Query("""
            select d from Demande d join fetch d.patient
             where d.patient.id = :patientId and d.statut in :statuts
             order by d.dateCreation desc, d.id desc""")
    List<Demande> duPatientDansLesStatuts(@Param("patientId") Long patientId,
                                          @Param("statuts") Collection<StatutDemande> statuts);

    boolean existsByRendezVousId(Long rendezVousId);

    Optional<Demande> findByRendezVousId(Long rendezVousId);

    /* ---------- Tableau de bord ---------- */

    @Query("select count(distinct d.patient.id) from Demande d where d.dateCreation >= :debut and d.dateCreation < :fin")
    long patientsEntre(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    long countByStatutNotIn(Collection<StatutDemande> statuts);

    @Query("select sum(d.partPatient) from Demande d where d.dateCreation >= :debut and d.dateCreation < :fin")
    BigDecimal recetteEntre(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);
}
