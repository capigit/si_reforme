# Procédure de déploiement — MVP CTSP-RFP

Ce document décrit le déploiement du MVP sur un serveur (VM, Data Center SOGEB, infrastructure gouvernementale) via Docker. Il complète [installation.md](installation.md), centré sur l'usage local/développement.

## 1. Prérequis serveur

- Docker Engine + plugin Docker Compose installés.
- Ports disponibles : celui du frontend (par défaut 8081) exposé publiquement (idéalement derrière un reverse proxy TLS) ; celui du backend (par défaut 8080) peut rester interne si seul le frontend a besoin d'y accéder (le proxy nginx du frontend relaie déjà `/api`).
- Un volume disque suffisant pour la base de données et les documents déposés (`postgres_data`, `documents_data`).

## 2. Configuration

1. Copier `.env.example` vers `.env` sur le serveur.
2. Renseigner des valeurs **de production** :
   - `DB_PASSWORD` : mot de passe fort, dédié à l'environnement.
   - `JWT_SECRET` : chaîne aléatoire d'au moins 32 caractères (ex. `openssl rand -base64 48`), différente de celle de développement.
   - `CORS_ALLOWED_ORIGINS` : URL publique exacte du frontend (ex. `https://ctsprfp.exemple.gouv.bj`).
   - `SEED_ENABLED=false` **après** la mise en place des comptes réels, pour ne pas exposer les comptes de démonstration en production (voir §5).
3. Ne jamais committer `.env` dans le dépôt Git.

## 3. Construction et démarrage

```bash
docker compose build
docker compose up -d
docker compose ps        # vérifier que les 3 services sont "healthy"/"running"
```

Les migrations Flyway s'appliquent automatiquement au démarrage du backend ; aucune intervention manuelle sur le schéma n'est nécessaire.

## 4. Mise à jour d'une nouvelle version

```bash
git pull
docker compose build
docker compose up -d
```

Les données (PostgreSQL, documents) sont conservées dans des volumes Docker nommés et ne sont pas affectées par la reconstruction des images.

## 5. Recommandations de sécurisation pour un déploiement réel

- Placer un **reverse proxy TLS** (nginx, Traefik) devant le service `frontend` pour servir l'application en HTTPS.
- Après le premier démarrage, **créer les comptes réels** (Administrateur, Secrétaire Exécutif, Chefs de Pôle...) via l'interface, **désactiver ou changer le mot de passe** des comptes de démonstration, puis positionner `SEED_ENABLED=false`.
- Restreindre l'accès réseau direct au port PostgreSQL et au port backend (8080) aux seuls services qui en ont besoin (le service `frontend` du réseau Docker interne suffit pour l'usage normal).
- Sauvegarder régulièrement le volume `postgres_data` (`pg_dump`) et le volume `documents_data`.
- Faire tourner les images derrière un pare-feu applicatif si l'infrastructure cible (Data Center SOGEB / gouvernementale) l'exige.

## 6. Sauvegarde et restauration de la base

```bash
# Sauvegarde
docker compose exec postgres pg_dump -U ctsprfp ctsprfp > backup_$(date +%Y%m%d).sql

# Restauration (base vide)
cat backup_20260101.sql | docker compose exec -T postgres psql -U ctsprfp ctsprfp
```

## 7. Journaux et supervision

```bash
docker compose logs -f backend     # journaux applicatifs backend
docker compose logs -f frontend    # journaux nginx
curl http://localhost:8080/actuator/health   # sonde de santé backend
```
