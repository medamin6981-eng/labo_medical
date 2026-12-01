package com.labo.examen;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BilanRepository extends JpaRepository<Bilan, Long> {

    @Query("select distinct b from Bilan b left join fetch b.examens order by b.id")
    List<Bilan> toutAvecExamens();
}
