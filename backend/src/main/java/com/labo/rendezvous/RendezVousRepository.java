package com.labo.rendezvous;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    @Query("""
            select r from RendezVous r join fetch r.creneau c join fetch r.patient
             order by c.date, c.heureDebut, r.id""")
    List<RendezVous> tous();

    @Query("""
            select r from RendezVous r join fetch r.creneau c join fetch r.patient
             where r.patient.id = :patientId order by c.date desc, c.heureDebut desc""")
    List<RendezVous> duPatient(@Param("patientId") Long patientId);

    /** RG9 : nombre de réservations actives (non annulées) d'un créneau. */
    @Query("select count(r) from RendezVous r where r.creneau.id = :creneauId and r.statut <> com.labo.rendezvous.StatutRdv.ANNULE")
    long nbReservations(@Param("creneauId") Long creneauId);

    /** Même calcul pour tous les créneaux d'une période : [creneauId, nombre]. */
    @Query("""
            select r.creneau.id, count(r) from RendezVous r
             where r.creneau.date between :debut and :fin and r.statut <> com.labo.rendezvous.StatutRdv.ANNULE
             group by r.creneau.id""")
    List<Object[]> nbReservationsEntre(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("select count(r) from RendezVous r where r.creneau.date = :jour and r.statut <> com.labo.rendezvous.StatutRdv.ANNULE")
    long duJour(@Param("jour") LocalDate jour);
}
