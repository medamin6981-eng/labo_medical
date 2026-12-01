-- =============================================================================
-- V2 – Données de référence (identiques aux données fictives du front,
-- frontend/src/app/core/mock/mock-db.ts).
--
-- Comptes de démonstration – mot de passe : demo1234 (haché en BCrypt).
-- Les données « vivantes » (créneaux, rendez-vous, demandes, échantillons,
-- résultats) sont générées au démarrage par com.labo.demo.JeuDeDemo,
-- avec des dates calculées à partir du jour même.
-- =============================================================================

/* ------------------------------ Utilisateurs ------------------------------ */
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe_hash, role, actif) VALUES
 (1, 'MBARGA',   'Paul',     'admin@labo.cm',      '$2b$10$z17h3C0x29S4KcsBqUMVA.iFEMvxlbVl2fqkdmL52VbZgVjas1IUu', 'ADMIN',          TRUE),
 (2, 'NGO BATA', 'Esther',   'reception@labo.cm',  '$2b$10$z17h3C0x29S4KcsBqUMVA.iFEMvxlbVl2fqkdmL52VbZgVjas1IUu', 'RECEPTIONNISTE', TRUE),
 (3, 'FOTSO',    'Didier',   'preleveur@labo.cm',  '$2b$10$z17h3C0x29S4KcsBqUMVA.iFEMvxlbVl2fqkdmL52VbZgVjas1IUu', 'PRELEVEUR',      TRUE),
 (4, 'EKANI',    'Sandrine', 'technicien@labo.cm', '$2b$10$z17h3C0x29S4KcsBqUMVA.iFEMvxlbVl2fqkdmL52VbZgVjas1IUu', 'TECHNICIEN',     TRUE),
 (5, 'TCHOUA',   'Martin',   'biologiste@labo.cm', '$2b$10$z17h3C0x29S4KcsBqUMVA.iFEMvxlbVl2fqkdmL52VbZgVjas1IUu', 'BIOLOGISTE',     TRUE),
 (6, 'ATANGANA', 'Joseph',   'patient@labo.cm',    '$2b$10$z17h3C0x29S4KcsBqUMVA.iFEMvxlbVl2fqkdmL52VbZgVjas1IUu', 'PATIENT',        TRUE);

/* ------------------------------- Assurances ------------------------------- */
INSERT INTO assurance (id, nom, contact) VALUES
 (1, 'SantéPlus Assurances',     '+237 233 42 10 10'),
 (2, 'Mutuelle des Enseignants', '+237 699 12 34 56'),
 (3, 'Prévoyance Littoral',      '+237 677 88 99 00');

INSERT INTO convention (id, assurance_id, libelle, taux_couverture, plafond) VALUES
 (1, 1, 'Formule Standard',   0.80,  50000),
 (2, 1, 'Formule Essentiel',  0.60,  25000),
 (3, 2, 'Convention MESC',    0.70,  30000),
 (4, 3, 'Contrat Entreprise', 0.90, 100000);

/* -------------------------------- Patients -------------------------------- */
INSERT INTO patient (id, numero_dossier, utilisateur_id, nom, prenom, sexe, date_naissance, telephone, adresse, actif) VALUES
 (1, 'PAT-2026-00001', 6,    'ATANGANA', 'Joseph',     'M', '1981-04-12', '+237 690 11 22 33', 'Bonamoussadi, Douala', TRUE),
 (2, 'PAT-2026-00002', NULL, 'NJOYA',    'Aïcha',      'F', '1994-09-03', '+237 677 45 12 90', 'Akwa, Douala',         TRUE),
 (3, 'PAT-2026-00003', NULL, 'KAMGA',    'Bertrand',   'M', '1968-01-25', '+237 699 87 65 43', 'Logbessou, Douala',    TRUE),
 (4, 'PAT-2026-00004', NULL, 'MANGA',    'Christelle', 'F', '2001-06-18', '+237 655 32 14 78', 'Makepe, Douala',       TRUE),
 (5, 'PAT-2026-00005', NULL, 'ESSOMBA',  'Luc',        'M', '1956-11-30', '+237 670 00 45 12', 'Bonapriso, Douala',    TRUE),
 (6, 'PAT-2026-00006', NULL, 'TCHAMBA',  'Mireille',   'F', '1989-02-07', '+237 691 77 88 21', 'Ndokoti, Douala',      TRUE),
 (7, 'PAT-2026-00007', NULL, 'BELLO',    'Ibrahim',    'M', '1975-08-14', '+237 678 21 09 54', 'Deïdo, Douala',        TRUE),
 (8, 'PAT-2026-00008', NULL, 'NDOUMBE',  'Sylvie',     'F', '1999-12-02', '+237 652 66 10 03', 'Bali, Douala',         FALSE);

INSERT INTO affiliation (patient_id, convention_id, numero_adherent, date_debut, date_fin) VALUES
 (1, 1, 'SP-458712',  '2026-01-01', '2027-12-31'),
 (3, 4, 'PL-00981',   '2026-01-01', '2027-12-31'),
 (4, 3, 'MESC-2231',  '2026-01-01', '2027-12-31'),
 (6, 2, 'SP-112093',  '2026-01-01', '2027-12-31');

/* ------------------------------- Catalogue -------------------------------- */
INSERT INTO famille_examen (id, libelle) VALUES
 (1, 'Hématologie'), (2, 'Biochimie'), (3, 'Sérologie'), (4, 'Parasitologie'), (5, 'Bactériologie');

INSERT INTO examen (id, code, famille_id, libelle, prix, delai_heures, type_echantillon, unite, actif) VALUES
 (1,  'HB',   1, 'Hémoglobine',                           3000,  4, 'SANG',   'g/dL',          TRUE),
 (2,  'GB',   1, 'Globules blancs',                       3000,  4, 'SANG',   '10³/µL',        TRUE),
 (3,  'GLY',  2, 'Glycémie à jeun',                       2000,  2, 'SANG',   'g/L',           TRUE),
 (4,  'CREA', 2, 'Créatinine',                            4000,  6, 'SANG',   'mg/L',          TRUE),
 (5,  'CHOL', 2, 'Cholestérol total',                     5000,  6, 'SANG',   'g/L',           TRUE),
 (6,  'ALAT', 2, 'Transaminases ALAT',                    4500,  6, 'SANG',   'UI/L',          TRUE),
 (7,  'GE',   4, 'Goutte épaisse (paludisme)',            2500,  2, 'SANG',   'parasites/µL',  TRUE),
 (8,  'CRP',  3, 'Protéine C réactive',                   6000,  4, 'SANG',   'mg/L',          TRUE),
 (9,  'ECBU', 5, 'Examen cytobactériologique des urines', 8000, 48, 'URINE',  'leucocytes/mL', TRUE),
 (10, 'KAOP', 4, 'Examen parasitologique des selles',     3500, 24, 'SELLES', '',              FALSE);

-- RG8 : bornes selon le sexe et la tranche d'âge
INSERT INTO valeur_reference (examen_id, sexe, age_min, age_max, valeur_min, valeur_max) VALUES
 (1, 'M', 18, 120, 13,   17),    (1, 'F', 18, 120, 12,   16),
 (2, 'M', 18, 120, 4,    10),    (2, 'F', 18, 120, 4,    10),
 (3, 'M', 18, 120, 0.7,  1.1),   (3, 'F', 18, 120, 0.7,  1.1),
 (4, 'M', 18, 120, 7,    13),    (4, 'F', 18, 120, 5,    11),
 (5, 'M', 18, 120, 1.5,  2.0),   (5, 'F', 18, 120, 1.5,  2.0),
 (6, 'M', 18, 120, 7,    40),    (6, 'F', 18, 120, 7,    35),
 (7, 'M', 0,  120, 0,    0),     (7, 'F', 0,  120, 0,    0),
 (8, 'M', 0,  120, 0,    6),     (8, 'F', 0,  120, 0,    6),
 (9, 'M', 0,  120, 0, 10000),    (9, 'F', 0,  120, 0, 10000);

INSERT INTO bilan (id, libelle, prix) VALUES
 (1, 'Bilan lipidique', 9000), (2, 'Bilan rénal', 7000), (3, 'Bilan de fièvre', 10000);
INSERT INTO bilan_examen (bilan_id, examen_id) VALUES
 (1, 5), (1, 3), (2, 4), (2, 3), (3, 1), (3, 2), (3, 7), (3, 8);

/* -------- Recalage des identifiants après les insertions explicites ------- */
SELECT setval(pg_get_serial_sequence('utilisateur', 'id'),    (SELECT MAX(id) FROM utilisateur));
SELECT setval(pg_get_serial_sequence('assurance', 'id'),      (SELECT MAX(id) FROM assurance));
SELECT setval(pg_get_serial_sequence('convention', 'id'),     (SELECT MAX(id) FROM convention));
SELECT setval(pg_get_serial_sequence('patient', 'id'),        (SELECT MAX(id) FROM patient));
SELECT setval(pg_get_serial_sequence('famille_examen', 'id'), (SELECT MAX(id) FROM famille_examen));
SELECT setval(pg_get_serial_sequence('examen', 'id'),         (SELECT MAX(id) FROM examen));
SELECT setval(pg_get_serial_sequence('bilan', 'id'),          (SELECT MAX(id) FROM bilan));
SELECT setval('seq_numero_dossier', 8);
