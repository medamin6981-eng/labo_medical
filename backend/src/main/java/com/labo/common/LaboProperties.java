package com.labo.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Paramètres « labo.* » de application.yml. */
@ConfigurationProperties(prefix = "labo")
public record LaboProperties(Jwt jwt, Cors cors, Demo demo, Laboratoire laboratoire) {

    public record Jwt(String secret, int dureeHeures) {}

    public record Cors(List<String> origines) {}

    public record Demo(boolean reinitialiser) {}

    /** En-tête du compte rendu PDF (M8). */
    public record Laboratoire(String nom, String adresse, String telephone) {}
}
