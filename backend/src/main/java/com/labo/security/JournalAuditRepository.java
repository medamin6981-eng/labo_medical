package com.labo.security;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {

    /** Dernières actions, les plus récentes en premier. */
    @Query("select j from JournalAudit j left join fetch j.utilisateur order by j.dateAction desc, j.id desc")
    List<JournalAudit> dernieres(Pageable page);
}
