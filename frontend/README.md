# Front-end – LaboSanté (Angular)

Application Angular du projet **Gestion d'un laboratoire d'analyses médicales** (ENSPD, GL4).

## Lancer l'application

```bash
cd frontend
npm install        # première fois seulement
ng serve -o        # http://localhost:4200
```

Par défaut, le front fonctionne **sans back-end**, avec des données fictives (`src/app/core/mock/mock-db.ts`).

**Comptes de démonstration** (mot de passe `demo1234`) :

| Email | Rôle |
|---|---|
| admin@labo.cm | Administrateur |
| reception@labo.cm | Réceptionniste |
| preleveur@labo.cm | Préleveur |
| technicien@labo.cm | Technicien |
| biologiste@labo.cm | Biologiste |
| patient@labo.cm | Patient (portail) |

> Les données fictives se réinitialisent à chaque rechargement de la page.

## Brancher le vrai back-end

Dans `src/app/core/api/api.config.ts` :

```ts
export const API_CONFIG = {
  url: 'http://localhost:8080/api',
  utiliserDonneesFictives: false,   // ← passer à false
};
```

Le back-end (dossier `backend/`) autorise déjà le CORS pour `http://localhost:4200` :
voir `backend/README.md` pour le lancer.

## Organisation du code

```
src/app/
  core/
    models/        enums.ts + models.ts : forme EXACTE du JSON (= diagrammes de classes)
    api/           api.config.ts (URL) + api.service.ts (point d'entrée HTTP unique)
    services/      un service par module ; chaque méthode indique la route REST appelée
    auth/          intercepteur JWT + gardes de routes par rôle
    mock/          mock-db.ts : fausse API qui applique les règles RG1 à RG12
  layout/          menu latéral + barre du haut (menu filtré par rôle)
  shared/          badges, avatar, pipe FCFA, code-barres Code 128
  features/        un dossier par écran (patients, demandes, echantillons, …)
```

## Contrat d'API attendu (pour le back-end)

Toutes les routes commencent par `/api`. Le jeton est envoyé dans
`Authorization: Bearer <jeton>`. Les noms de champs JSON sont ceux de
`core/models/models.ts` (camelCase, mêmes noms que le diagramme de classes).
Les énumérations circulent en texte (`"EN_ANALYSE"`, `"CONFORME"`…).
En cas d'erreur métier, renvoyer un code 4xx avec `{ "message": "…" }` : le message est affiché tel quel.

| Module | Méthode et route | Corps envoyé | Réponse |
|---|---|---|---|
| M1 | `POST /auth/login` | `{ email, motDePasse }` | `{ token, utilisateur }` |
| M1 | `GET /utilisateurs` · `POST /utilisateurs` | `{ nom, prenom, email, role, motDePasse }` | `Utilisateur` |
| M1 | `PATCH /utilisateurs/{id}/actif` | – | `Utilisateur` |
| M1 | `GET /journal-audit` | – | `JournalAudit[]` |
| M2 | `GET /patients?recherche=` · `GET /patients/{id}` | – | `Patient[]` / `Patient` |
| M2 | `POST /patients` · `PUT /patients/{id}` | `PatientRequest` | `Patient` (numeroDossier généré, RG1) |
| M2 | `PATCH /patients/{id}/actif` | – | `Patient` (RG12) |
| M2 | `GET /patients/{id}/demandes` · `GET /patients/{id}/rendez-vous` | – | historique |
| M3 | `GET /examens` · `GET /familles-examens` · `GET /bilans` | – | listes |
| M3 | `POST /examens` · `PATCH /examens/{id}/actif` | `Examen` | `Examen` |
| M4 | `GET /demandes` · `GET /demandes/{id}` | – | `Demande[]` / `Demande` |
| M4 | `POST /demandes` | `{ patientId, medecinPrescripteur, urgence, examenIds }` | `Demande` (parts calculées, RG11) |
| M4 | `PATCH /demandes/{id}/statut` | `{ statut }` | `Demande` (ordre RG4 contrôlé) |
| M5 | `GET /creneaux?debut=&fin=` | – | `Creneau[]` (avec `nbReservations`) |
| M5 | `GET /rendez-vous` · `POST /rendez-vous` | `RendezVousRequest` | `RendezVous` (RG9) |
| M5 | `PATCH /rendez-vous/{id}` | `{ action: CONFIRMER \| ANNULER \| REPORTER, creneauId? }` | `RendezVous` |
| M6 | `GET /echantillons` · `GET /demandes/{id}/echantillons` | – | `Echantillon[]` |
| M6 | `POST /echantillons` | `{ demandeId }` | `Echantillon` (identifiant ECH-aaaa-nnnnnn, RG3) |
| M6 | `PATCH /echantillons/{id}/reception` · `/conforme` · `/rejet` | `{ motif }` pour le rejet | `Echantillon` (RG10) |
| M7 | `GET /resultats` · `GET /demandes/{id}/resultats` | – | `Resultat[]` |
| M7 | `PUT /resultats/{id}` | `{ valeur }` | `Resultat` (indicateur RG8) |
| M7 | `POST /resultats/{id}/validation` | – | `Resultat` verrouillé (RG5, RG6) |
| M7 | `POST /resultats/{id}/corrections` | `{ valeur, motif }` | `Resultat` + `VersionResultat` (RG6) |
| M8 | `GET /demandes/{id}/compte-rendu` · `GET /demandes/{id}/rapport` | – | `CompteRendu` / PDF |
| M9 | `GET /portail/moi` · `/portail/resultats` · `/portail/rendez-vous` | – | données du patient connecté (RG7) |
| M9 | `GET /portail/resultats/{id}` | – | passe la demande à `REMISE` (T5) |
| M10 | `GET /assurances` · `POST /assurances` · `POST /conventions` | `{ nom, contact }` / `Convention` | listes |
| – | `GET /tableau-de-bord` | – | `StatistiquesJour` |
| M2/M9 | `POST /patients/{id}/compte` | `{ email, motDePasse }` | `Patient` (avec `emailPortail`) |
| M5 | `POST /creneaux/generation` | `{ dateDebut, dateFin, plages, capacite, joursFermes }` | `Creneau[]` créés |
| M4 | `POST /demandes` avec `rendezVousId` | idem + `rendezVousId` | `Demande` (le RDV passe `HONORE`) |

Le fichier `core/mock/mock-db.ts` montre, fonction par fonction, ce que chaque route doit faire (règles de gestion comprises).

## Maquettes utilisées

Inspirations Pinterest / Dribbble : LifeCare (tableau de bord), BonSanté (connexion),
Dentalica et ProvoHeal (fiche patient), Sadax (listes), Youcare (agenda),
medux (portail patient).
