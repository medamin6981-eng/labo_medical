package com.labo.echantillon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface EchantillonRepository extends JpaRepository<Echantillon, Long> {

    @Query("""
            select e from Echantillon e join fetch e.demande d join fetch d.patient join fetch e.preleveur
             order by e.datePrelevement desc, e.id desc""")
    List<Echantillon> tous();

    @Query("""
            select e from Echantillon e join fetch e.demande d join fetch d.patient join fetch e.preleveur
             where d.id = :demandeId order by e.datePrelevement desc, e.id desc""")
    List<Echantillon> deLaDemande(@Param("demandeId") Long demandeId);

    /** RG10 : y a-t-il un échantillon encore « vivant » (non rejeté) pour cette demande ? */
    boolean existsByDemandeIdAndStatutNot(Long demandeId, StatutEchantillon statut);

    long countByStatutIn(Collection<StatutEchantillon> statuts);
}
