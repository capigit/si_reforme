# CTSP-RFP — MVP du Système d'Information de Suivi des Réformes

MVP du Système d'Information de Suivi des Programmes et de la Réforme des Finances Publiques (CTSP-RFP), destiné à valider l'architecture, les choix technologiques et les principaux processus métiers avant la construction d'un système complet.

## Stack technique

- **Frontend** : Angular 21 (standalone components) + Angular Material + Chart.js
- **Backend** : Spring Boot 3 (Java 21) + Spring Security (JWT) + Spring Data JPA
- **Base de données** : PostgreSQL 16 (migrations Flyway)
- **Déploiement** : Docker / docker-compose

## Structure du dépôt

```
.
├── backend/     API REST Spring Boot
├── frontend/    Application Angular
├── docs/        Documentation (conception, architecture, modèle de données, guides)
├── docker-compose.yml
└── .env.example
```

## Démarrage rapide

```bash
cp .env.example .env
# éditer .env : définir DB_PASSWORD et JWT_SECRET
docker compose up -d --build
```

- Frontend : http://localhost:8081
- API / Swagger UI : http://localhost:8080/swagger-ui.html

Des comptes de démonstration sont créés automatiquement au premier démarrage — voir [docs/guide-utilisateur.md](docs/guide-utilisateur.md).

Pour un développement sans Docker (backend et frontend lancés séparément), voir [docs/installation.md](docs/installation.md).

## Documentation

| Document | Contenu |
|---|---|
| [docs/note-de-conception.md](docs/note-de-conception.md) | Architecture, choix technologiques justifiés, résumé du modèle de données (Livrable 1) |
| [docs/architecture.md](docs/architecture.md) | Architecture détaillée, organisation du code, flux de sécurité |
| [docs/modele-donnees.md](docs/modele-donnees.md) | Schéma de base de données complet |
| [docs/installation.md](docs/installation.md) | Installation locale (avec ou sans Docker) |
| [docs/deploiement.md](docs/deploiement.md) | Déploiement, configuration de production, sauvegardes |
| [docs/guide-utilisateur.md](docs/guide-utilisateur.md) | Utilisation de l'application par rôle, comptes de démonstration |

## Périmètre fonctionnel

1. Gestion des utilisateurs et des habilitations (5 rôles, RBAC par pôle)
2. Gestion des réformes
3. Gestion des actions et jalons
4. Tableau de bord décisionnel (KPI, graphiques, alertes de retard)
5. Gestion documentaire (dépôt, téléchargement, historique)
6. Rapports et exports (Excel, PDF)

Voir [docs/note-de-conception.md](docs/note-de-conception.md) pour le détail de l'architecture et des choix techniques.
