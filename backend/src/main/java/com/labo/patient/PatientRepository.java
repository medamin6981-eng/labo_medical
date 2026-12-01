package com.labo.patient;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** Recherche par nom, prénom, n° de dossier ou téléphone (q en minuscules). */
    @Query("""
            select p from Patient p left join fetch p.compte
             where :q = ''
                or lower(p.nom) like concat('%', :q, '%')
                or lower(p.prenom) like concat('%', :q, '%')
                or lower(concat(p.nom, ' ', p.prenom)) like concat('%', :q, '%')
                or lower(p.numeroDossier) like concat('%', :q, '%')
                or lower(coalesce(p.telephone, '')) like concat('%', :q, '%')
             order by p.id""")
    List<Patient> rechercher(@Param("q") String q);

    /** Dossier lié à un compte du portail (M9). */
    Optional<Patient> findByCompteId(Long utilisateurId);
}
