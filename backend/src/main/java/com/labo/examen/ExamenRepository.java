package com.labo.examen;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ExamenRepository extends JpaRepository<Examen, Long> {

    @Query("select distinct e from Examen e join fetch e.famille left join fetch e.valeursReference order by e.id")
    List<Examen> toutAvecReferences();

    boolean existsByCodeIgnoreCase(String code);
}
