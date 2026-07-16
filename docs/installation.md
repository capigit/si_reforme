# Procédure d'installation — MVP CTSP-RFP

## Prérequis

| Outil | Version testée |
|---|---|
| Docker + Docker Compose | 29.x |
| — ou, pour un développement sans Docker — | |
| Java (JDK) | 21 |
| Maven | 3.9+ (ou le `mvnw` fourni) |
| Node.js | 22+ |
| npm | 11+ |
| PostgreSQL | 16 |

## Option A — Démarrage rapide avec Docker (recommandé)

1. Cloner le dépôt et se placer à la racine (celle contenant `docker-compose.yml`).
2. Copier le fichier d'environnement d'exemple :
   ```bash
   cp .env.example .env
   ```
3. **Modifier `.env`** : changer au minimum `DB_PASSWORD` et `JWT_SECRET` (chaîne aléatoire d'au moins 32 caractères). Ne jamais committer `.env`.
4. Démarrer la stack :
   ```bash
   docker compose up -d --build
   ```
5. Au premier démarrage, le backend applique les migrations Flyway et crée automatiquement des comptes de démonstration (voir [guide-utilisateur.md](guide-utilisateur.md) pour les identifiants).
6. Accéder à l'application :
   - Frontend : http://localhost:8081 (port configurable via `FRONTEND_PORT`)
   - API / Swagger UI : http://localhost:8080/swagger-ui.html (port configurable via `BACKEND_PORT`)

Pour arrêter : `docker compose down` (ajouter `-v` pour supprimer aussi les volumes de données).

## Option B — Développement local sans Docker

### 1. Base de données

Démarrer une instance PostgreSQL locale (ou via Docker uniquement pour la base) :

```bash
docker run -d --name ctsprfp-postgres \
  -e POSTGRES_DB=ctsprfp -e POSTGRES_USER=ctsprfp -e POSTGRES_PASSWORD=ctsprfp \
  -p 5432:5432 postgres:16-alpine
```

### 2. Backend

```bash
cd backend
export DB_HOST=localhost DB_PORT=5432 DB_NAME=ctsprfp DB_USER=ctsprfp DB_PASSWORD=ctsprfp
export JWT_SECRET=dev-secret-key-not-for-production-min-256-bits-long
export CORS_ALLOWED_ORIGINS=http://localhost:4200
./mvnw spring-boot:run
```

Le backend démarre sur `http://localhost:8080`, applique les migrations Flyway et charge les données de démonstration (désactivable avec `SEED_ENABLED=false`).

### 3. Frontend

```bash
cd frontend
npm install
npm start
```

Le frontend démarre sur `http://localhost:4200` et pointe vers `http://localhost:8080/api` (voir `frontend/src/environments/environment.development.ts`).

## Vérification de l'installation

- `GET http://localhost:8080/actuator/health` doit répondre `{"status":"UP"}`.
- `http://localhost:8080/swagger-ui.html` doit afficher la documentation interactive de l'API.
- Se connecter au frontend avec le compte administrateur de démonstration (voir [guide-utilisateur.md](guide-utilisateur.md)) et vérifier que le tableau de bord affiche des données.
