-- =============================================================================
-- Création de l'utilisateur et de la base PostgreSQL (à faire UNE seule fois).
-- À lancer avec un compte administrateur PostgreSQL :
--     sudo -u postgres psql -f database/creer_base.sql        (Linux)
--     psql -U postgres -f database/creer_base.sql             (Windows / macOS)
-- Les tables sont ensuite créées automatiquement par Flyway au démarrage
-- du back-end (backend/src/main/resources/db/migration).
-- =============================================================================
CREATE ROLE labo_user WITH LOGIN PASSWORD 'changeme_dev';
CREATE DATABASE labo_medical OWNER labo_user ENCODING 'UTF8' TEMPLATE template0;
