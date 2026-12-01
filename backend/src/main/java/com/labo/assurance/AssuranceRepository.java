package com.labo.assurance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AssuranceRepository extends JpaRepository<Assurance, Long> {

    @Query("select distinct a from Assurance a left join fetch a.conventions order by a.id")
    List<Assurance> toutesAvecConventions();
}
