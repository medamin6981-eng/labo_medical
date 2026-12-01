package com.labo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Démarre toute l'application sur la base PostgreSQL configurée
 * (Flyway + validation du schéma par Hibernate). Le jeu de démo est
 * désactivé pour ne pas effacer vos données.
 */
@SpringBootTest(properties = "labo.demo.reinitialiser=false")
class LaboApplicationTests {

    @Test
    void contextLoads() {
    }
}
