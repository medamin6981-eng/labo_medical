# Base de données – PostgreSQL

| Fichier | Rôle |
|---|---|
| `creer_base.sql` | Crée l'utilisateur `labo_user` et la base `labo_medical` (une seule fois). |
| `../backend/src/main/resources/db/migration/V1__schema.sql` | Schéma : les 19 tables du MLD (Flyway). |
| `../backend/src/main/resources/db/migration/V2__donnees_reference.sql` | Données de référence : comptes de démo, patients, assurances, catalogue. |

Les scripts de schéma sont **versionnés par Flyway** : on ne modifie jamais un
script déjà appliqué. Pour faire évoluer la base, on ajoute un nouveau fichier
`V3__description.sql` dans le même dossier.

## Écarts avec le MLD du dossier (à reporter dans le document)

| Table | Changement | Raison |
|---|---|---|
| `convention` | ajout de `libelle` | nom de la formule affiché à l'écran (« Formule Standard ») |
| `convention` | `taux_couverture` en `NUMERIC(3,2)` | calcul exact des montants en FCFA (RG11) |
| `demande` | ajout de `numero` (unique) | numéro lisible `DEM-2026-00031`, généré comme le n° de dossier |
| `resultat` | `technicien_id` facultatif | le résultat est créé « à saisir » au contrôle conforme, avant la saisie |

## Données « vivantes » de démonstration

Les demandes, échantillons, résultats, créneaux et rendez-vous de la démo sont
créés au démarrage par `com.labo.demo.JeuDeDemo` (dates calculées autour du jour
même). Voir le README du back-end.
