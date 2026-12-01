# Back-end – API REST Spring Boot

Java 21 · Spring Boot 3.4 · PostgreSQL · Flyway · Spring Security (JWT) · OpenPDF · ZXing

## Lancer le back-end

**1. Créer la base (une seule fois)** – PostgreSQL doit être démarré :

```bash
sudo -u postgres psql -f database/creer_base.sql     # depuis la racine du dépôt
```

**2. Démarrer l'API** :

```bash
cd backend
mvn spring-boot:run
```

Au premier démarrage, Flyway crée les 19 tables et charge les données de référence.
L'API répond sur <http://localhost:8080/api> et la documentation Swagger sur
<http://localhost:8080/swagger-ui.html> (bouton **Authorize** : coller le jeton
renvoyé par `POST /api/auth/login`).

**3. Brancher le front** : dans `frontend/src/app/core/api/api.config.ts`,
`utiliserDonneesFictives: false`, puis `ng serve`.

### Comptes de démonstration (mot de passe `demo1234`)

| Email | Rôle |
|---|---|
| admin@labo.cm | Administrateur |
| reception@labo.cm | Réceptionniste |
| preleveur@labo.cm | Préleveur |
| technicien@labo.cm | Technicien |
| biologiste@labo.cm | Biologiste |
| patient@labo.cm | Patient (portail, dossier de Joseph ATANGANA) |

### ⚠ Jeu de démonstration réinitialisé à chaque démarrage

Par défaut (`labo.demo.reinitialiser: true`), **la base est vidée et rechargée
à chaque démarrage** avec le scénario de démo (une demande à chaque étape du cycle
de vie, un échantillon rejeté, des créneaux et rendez-vous autour du jour même).
Pour garder ses données d'un démarrage à l'autre :

```bash
DEMO_REINITIALISER=false mvn spring-boot:run
```

### Variables d'environnement

| Variable | Défaut | Rôle |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/labo_medical` | base de données |
| `DB_USERNAME` / `DB_PASSWORD` | `labo_user` / `changeme_dev` | identifiants PostgreSQL |
| `JWT_SECRET` | clé de développement | clé HS256 des jetons (≥ 32 caractères) |
| `CORS_ORIGINES` | `http://localhost:4200` | adresses autorisées du front |
| `DEMO_REINITIALISER` | `true` | rejouer le jeu de démo au démarrage |

## Tests

```bash
mvn test
```

- Tests unitaires des règles de gestion (sans base) : RG2, RG3, RG4, RG5, RG6,
  RG8, RG9, RG10, RG11, RG12 – dossiers `src/test/java/com/labo/*`.
- `LaboApplicationTests` démarre l'application complète : il a besoin de la base
  PostgreSQL (il ne réinitialise pas les données).

## Organisation du code (un package par module)

```
com.labo
├── common/       erreurs { "message" }, numérotation PAT-/DEM-/ECH-, Swagger, paramètres
├── security/     M1 : utilisateurs, JWT, journal d'audit, droits par rôle (Droits.java)
├── patient/      M2 : patients, compte du portail
├── examen/       M3 : catalogue, valeurs de référence, bilans
├── demande/      M4 : demandes, lignes, statuts (RG4), calcul des parts (RG11)
├── rendezvous/   M5 : créneaux (RG9), rendez-vous
├── echantillon/  M6 : prélèvement (RG3), contrôle, rejet (RG10), code-barres
├── resultat/     M7 : saisie, validation (RG5, RG6), indicateur (RG8)
├── rapport/      M8 : compte rendu PDF, tableau de bord
├── portail/      M9 : portail patient (RG7)
├── assurance/    M10 : assurances, conventions, affiliations
└── demo/         jeu de démonstration
```

Chaque module suit le même schéma : `Entité` (JPA) → `Repository` → `Service`
(règles de gestion, transactions, journal d'audit) → `Controller` (route REST,
droits `@PreAuthorize`) et `dto/` (forme exacte du JSON attendu par le front).

## Où trouver chaque règle de gestion

| Règle | Code |
|---|---|
| RG1 n° de dossier généré | `common/Numerotation`, `patient/PatientService.creer` |
| RG2 un patient, ≥ 1 examen | `demande/DemandeService.creer`, `DemandeRequest` |
| RG3 identifiant d'échantillon unique | `Numerotation.identifiantEchantillon`, `Echantillon` (`updatable = false`) |
| RG4 ordre des statuts | `demande/StatutDemande.peutPasserA`, `Demande.changerStatut` |
| RG5 technicien saisit, biologiste valide | `@PreAuthorize` + `resultat/Resultat.valider` |
| RG6 verrouillage, corrections tracées | `Resultat.saisir / corriger`, table `version_resultat` |
| RG7 le patient ne voit que ses résultats validés | `DemandeService.verifierAcces`, `portail/PortailService` |
| RG8 indicateur selon sexe et âge | `Examen.referencePour`, `resultat/Indicateur.calculer` |
| RG9 capacité des créneaux | `rendezvous/RendezVousService.creneauDisponible` (verrou de ligne) |
| RG10 rejet d'échantillon avec motif | `Echantillon.rejeter`, `EchantillonService.rejeter` (T6) |
| RG11 part assurance / patient | `demande/CalculParts` |
| RG12 désactivation logique | `basculerActif` (patients, examens, utilisateurs) |

## Routes ajoutées par rapport au contrat du front

| Route | Rôle | Usage |
|---|---|---|
| `POST /api/patients/{id}/compte` `{ email, motDePasse }` | Accueil | ouvre le compte portail d'un patient |
| `POST /api/creneaux/generation` | Admin | génère les créneaux d'une période |
| `GET /api/echantillons/{id}/code-barres` | Personnel | image PNG Code 128 de l'étiquette |
| `POST /api/demandes` avec `rendezVousId` | Accueil | crée la demande depuis un rendez-vous (→ HONORE) |
