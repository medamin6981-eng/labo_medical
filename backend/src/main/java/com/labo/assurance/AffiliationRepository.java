package com.labo.assurance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface AffiliationRepository extends JpaRepository<Affiliation, Long> {

    /** Affiliations valables à la date donnée, la plus récente en premier. */
    @Query("""
            select a from Affiliation a
              join fetch a.convention c join fetch c.assurance
             where a.patient.id = :patientId and a.dateDebut <= :jour and a.dateFin >= :jour
             order by a.dateDebut desc, a.id desc""")
    List<Affiliation> enCours(@Param("patientId") Long patientId, @Param("jour") LocalDate jour);

    /** Même chose pour plusieurs patients d'un coup (liste des patients). */
    @Query("""
            select a from Affiliation a
              join fetch a.convention c join fetch c.assurance
             where a.patient.id in :ids and a.dateDebut <= :jour and a.dateFin >= :jour
             order by a.dateDebut desc, a.id desc""")
    List<Affiliation> enCoursPour(@Param("ids") Collection<Long> ids, @Param("jour") LocalDate jour);
}
