# Note de conception — MVP CTSP-RFP

## 1. Contexte et objectif

Ce document constitue le **Livrable 1** du MVP du Système d'Information de Suivi des Programmes et de la Réforme des Finances Publiques (CTSP-RFP). Il présente l'architecture retenue, les choix technologiques et le modèle de données, conformément au cahier des charges fonctionnel et technique.

## 2. Architecture générale

```
Utilisateur
   │
   ▼
Frontend Web (Angular)  ──────────────►  API Backend (Spring Boot)
                                               │
                                               ├──► Base de données (PostgreSQL)
                                               │
                                               └──► Stockage documentaire (volume Docker)
```

- Le **frontend** est une application Angular monopage (SPA) qui consomme exclusivement l'API REST du backend. Il ne contient aucune logique métier ni accès direct aux données.
- Le **backend** expose une API REST stateless sécurisée par JWT, applique les règles d'habilitation (RBAC), la validation des données et la journalisation des actions.
- La **base de données** PostgreSQL est la source de vérité unique ; son schéma est versionné via des migrations Flyway.
- Le **stockage documentaire** est isolé derrière une interface (`FileStorageService`) implémentée en local (volume Docker) pour le MVP, remplaçable par un stockage objet (S3/MinIO) sans changement du code métier.

Cette séparation stricte frontend/API/données/stockage permet de faire évoluer chaque brique indépendamment (ex. migration du stockage local vers un bucket S3, changement de SGBD, ajout d'une app mobile consommant la même API).

## 3. Choix technologiques et justification

| Composant | Choix | Justification |
|---|---|---|
| Frontend | Angular 21 (standalone components), Angular Material, ng2-charts/Chart.js | Framework structurant (DI, routing, formulaires réactifs) adapté à une application de gestion avec de nombreux formulaires et tableaux ; Material fournit une UI cohérente et accessible sans effort de design ; imposé par le client comme option recommandée. |
| Backend | Spring Boot 3 (Java 21), Spring Security, Spring Data JPA | Écosystème mature et éprouvé pour les applications d'administration publique, forte adéquation avec les exigences de sécurité (Spring Security), de contrôle d'accès par méthode (`@PreAuthorize`) et d'organisation modulaire du code ; imposé par le client comme option recommandée. |
| Base de données | PostgreSQL 16 | Recommandé par le cahier des charges ; SGBD open-source robuste, bien supporté par l'écosystème Spring Data JPA / Flyway. |
| Migrations | Flyway | Versionne le schéma de base de données de façon traçable et reproductible (`db/migration/V*.sql`), indispensable pour un futur passage en production et pour la procédure de déploiement. |
| Authentification | JWT (access + refresh token), BCrypt | API stateless (pas de session serveur), scalable horizontalement ; BCrypt pour le hachage des mots de passe (standard de l'industrie). |
| Export Excel | Apache POI | Bibliothèque de référence pour la génération de fichiers `.xlsx` côté Java. |
| Export PDF | OpenPDF | Fork open-source (LGPL) d'iText 2.x, suffisant pour générer des documents PDF structurés (synthèse de réforme, état global) sans dépendance commerciale. |
| Conteneurisation | Docker / docker-compose | Recommandé par le cahier des charges ; permet un déploiement reproductible sur toute infrastructure cible (poste de développement, Data Center SOGEB, infrastructure gouvernementale). |
| CI | GitHub Actions | Automatise la compilation et les tests à chaque évolution du code (backend + frontend), conformément à la recommandation du cahier des charges. |

## 4. Organisation du code

Le backend est organisé **par module fonctionnel** (package-by-feature) plutôt que par couche technique, afin de garder chaque module du cahier des charges (utilisateurs, réformes, actions, documents, dashboard, rapports, audit) autonome et lisible :

```
backend/src/main/java/com/ctsprfp/backend/
├── security/      Authentification JWT, RBAC
├── users/          Module 1 — Utilisateurs et habilitations
├── referentiels/    Axes stratégiques, structures porteuses
├── reformes/        Module 2 — Gestion des réformes
├── actions/         Module 3 — Actions et jalons
├── documents/        Module 5 — Gestion documentaire (GED)
├── dashboard/       Module 4 — Tableau de bord décisionnel
├── reports/          Module 6 — Rapports et exports
├── audit/            Journalisation des actions
├── seed/             Données de démonstration
└── common/           Éléments transverses (exceptions, pagination, entité de base)
```

Le frontend Angular suit la même logique, avec une séparation `core/` (authentification, intercepteurs, guards), `shared/` (composants réutilisables) et `features/` (un dossier par module fonctionnel).

## 5. Sécurité et RBAC

Cinq rôles sont implémentés conformément au cahier des charges : **Administrateur système**, **Secrétaire Exécutif**, **Chef de Pôle**, **Assistant technique**, **Lecteur**.

Principes retenus :
- **Authentification** par JWT (jeton d'accès de courte durée + jeton de rafraîchissement), mots de passe hachés avec BCrypt.
- **Contrôle d'accès par rôle** au niveau des endpoints (`@PreAuthorize`) et **par périmètre** au niveau métier : un Chef de Pôle ou un Assistant technique n'accède qu'aux réformes/actions/documents de son propre pôle, tandis que l'Administrateur et le Secrétaire Exécutif ont une vision globale ; le Lecteur a un accès en lecture seule global.
- **Journalisation** : chaque création/modification significative (réforme, action, document, utilisateur, connexion) est enregistrée dans une table d'audit (`audit_logs`) consultable par l'Administrateur et le Secrétaire Exécutif.
- **Validation des données** côté API (Bean Validation) en complément de la validation côté formulaire Angular.

## 6. Modèle de données (résumé)

Voir [modele-donnees.md](modele-donnees.md) pour le détail complet. Entités principales :

`User`, `Pole`, `AxeStrategique`, `StructurePorteuse`, `Reforme`, `Action`, `Document`, `AuditLog`.

## 7. Perspectives d'évolution

L'architecture (séparation frontend/API/données/stockage, organisation modulaire du backend, stockage documentaire abstrait) est conçue pour accueillir sans rupture les évolutions mentionnées par le cahier des charges : suivi des programmes FMI, appuis budgétaires, missions d'assistance technique, données macroéconomiques, IA d'analyse des réformes, hébergement gouvernemental/SOGEB. Chacune de ces extensions peut être ajoutée comme un nouveau module backend (package) et un nouveau `feature` frontend, sans modifier les modules existants.
