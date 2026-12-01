package com.labo.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Year;

/**
 * Numéros « lisibles » générés par le système à partir de séquences
 * PostgreSQL (jamais saisis par l'utilisateur) :
 *   - dossier patient  PAT-2026-00012   (RG1)
 *   - demande          DEM-2026-00031
 *   - échantillon      ECH-2026-000123  (RG3)
 */
@Component
public class Numerotation {

    private final JdbcTemplate jdbc;

    public Numerotation(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String numeroDossier() {
        return "PAT-%d-%05d".formatted(Year.now().getValue(), suivant("seq_numero_dossier"));
    }

    public String numeroDemande() {
        return "DEM-%d-%05d".formatted(Year.now().getValue(), suivant("seq_numero_demande"));
    }

    public String identifiantEchantillon() {
        return "ECH-%d-%06d".formatted(Year.now().getValue(), suivant("seq_identifiant_echantillon"));
    }

    private long suivant(String sequence) {
        Long n = jdbc.queryForObject("SELECT nextval('" + sequence + "')", Long.class);
        return n == null ? 0 : n;
    }
}
