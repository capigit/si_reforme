# Architecture — MVP CTSP-RFP

## Vue d'ensemble

```
                 ┌──────────────────────┐
  Utilisateur ──►│  Frontend (Angular)   │
                 │  servi par nginx      │
                 └──────────┬───────────┘
                             │ HTTPS/HTTP — REST JSON (JWT)
                             ▼
                 ┌──────────────────────┐
                 │  Backend (Spring Boot)│
                 │  API REST stateless   │
                 └──────┬───────────┬────┘
                         │           │
                         ▼           ▼
                 ┌──────────────┐ ┌────────────────────┐
                 │ PostgreSQL    │ │ Stockage documentaire│
                 │ (Flyway)      │ │ (volume Docker)       │
                 └──────────────┘ └────────────────────┘
```

En développement, le frontend (`ng serve`, port 4200) appelle directement le backend (port 8080) via `environment.development.ts`. En production/Docker, le frontend est buildé en fichiers statiques servis par nginx, qui proxifie les appels `/api/*` vers le service `backend` du réseau Docker interne (voir `frontend/nginx.conf`).

## Backend — organisation par module (package-by-feature)

```
backend/src/main/java/com/ctsprfp/backend/
├── config/         Configuration transverse (OpenAPI, JPA auditing)
├── security/       JWT (génération/validation), filtre d'authentification,
│                   RBAC (SecurityUtils), contrôleur d'authentification
├── common/          BaseEntity, exceptions, gestion d'erreurs globale, pagination
├── users/           Module 1 — Utilisateurs, pôles, habilitations
├── referentiels/    Axes stratégiques, structures porteuses
├── reformes/        Module 2 — Réformes (CRUD + RBAC par périmètre)
├── actions/         Module 3 — Actions et jalons
├── documents/        Module 5 — Gestion documentaire (upload/téléchargement)
├── dashboard/        Module 4 — Agrégations pour le tableau de bord
├── reports/          Module 6 — Génération Excel (Apache POI) et PDF (OpenPDF)
├── audit/            Journal d'audit (traçabilité des actions)
└── seed/             Données de démonstration (premier démarrage)
```

Chaque module suit le même schéma interne : `Entity` → `Repository` (Spring Data JPA) → `Service` (règles métier + RBAC) → `Controller` (REST, `@PreAuthorize`) → `dto/` (requêtes/réponses).

## Frontend — organisation par fonctionnalité

```
frontend/src/app/
├── core/
│   ├── auth/        AuthService (JWT, signal currentUser), guards, intercepteur JWT
│   ├── http/         Intercepteur d'erreurs global (401/403/500 → notifications)
│   └── models/       Interfaces TypeScript miroir des DTOs backend
├── shared/
│   ├── layout/shell/  Mise en page principale (menu latéral filtré par rôle, en-tête)
│   └── components/    Composants réutilisables (badge de statut, dialogue de confirmation)
└── features/
    ├── auth/          Connexion
    ├── dashboard/      Tableau de bord (KPI + graphiques Chart.js)
    ├── reformes/       Liste, détail, formulaire de réforme
    ├── actions/        Dialogue de création/édition d'action
    ├── documents/       Dialogue d'ajout de document
    ├── users/           Gestion des utilisateurs (Admin)
    ├── referentiels/    Gestion des pôles / axes / structures (Admin)
    ├── reports/         Service d'export (Excel / PDF)
    └── audit/            Journal d'audit (Admin / Secrétaire Exécutif)
```

Composants **standalone** (pas de NgModules), routage avec **lazy loading** par fonctionnalité (`loadComponent`), état local géré avec des **signals** Angular. Angular Material pour l'UI, `ng2-charts`/Chart.js pour les graphiques du tableau de bord.

## Sécurité — flux d'authentification

1. `POST /api/auth/login` (email + mot de passe) → vérification via Spring Security (BCrypt) → émission d'un `accessToken` (courte durée) et d'un `refreshToken`.
2. Le frontend stocke les jetons (`localStorage`) et les injecte via l'intercepteur `authInterceptor` (`Authorization: Bearer <token>`).
3. Chaque requête passe par `JwtAuthenticationFilter` côté backend, qui valide le jeton et peuple le `SecurityContext` (rôle, pôle, identifiant utilisateur).
4. Les contrôleurs appliquent `@PreAuthorize` (rôle) ; les services appliquent en complément un contrôle de **périmètre** (pôle) pour les rôles Chef de Pôle / Assistant technique.
5. `POST /api/auth/refresh` permet d'obtenir un nouveau couple de jetons sans ressaisie du mot de passe.

## Déploiement conteneurisé

Trois services Docker (`docker-compose.yml`) :

| Service | Image de base | Rôle |
|---|---|---|
| `postgres` | `postgres:16-alpine` | Base de données, volume persistant `postgres_data` |
| `backend` | `eclipse-temurin:21-jre-alpine` (build multi-stage Maven) | API REST, volume `documents_data` pour la GED |
| `frontend` | `nginx:1.27-alpine` (build multi-stage Node) | Fichiers statiques Angular + reverse proxy `/api` |

Voir [installation.md](installation.md) et [deploiement.md](deploiement.md) pour la mise en œuvre.
