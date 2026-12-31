<div align="center">

# 🧭 Cap Réformes

### Piloter les réformes, suivre les actions, mesurer les résultats.

Jalons, indicateurs, documents et rapports réunis au même endroit,<br>
avec un accès adapté aux responsabilités de chacun.

![Angular](https://img.shields.io/badge/Angular-21-DD0031?logo=angular&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-API-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

[Fonctionnalités](#-fonctionnalités) · [Démarrage rapide](#-démarrage-rapide) · [Architecture](#️-architecture) · [Documentation](#-documentation)

</div>

<!-- Ajoutez ici une capture du tableau de bord (données fictives uniquement) :
![Tableau de bord de Cap Réformes](docs/images/tableau-de-bord.png)
-->

---

## ✨ Fonctionnalités

| | |
|---|---|
| 📊 **Piloter** | Indicateurs clés, graphiques d’avancement et alertes sur les actions en retard. |
| ✅ **Suivre** | Réformes, actions, responsables, échéances et jalons au même endroit. |
| 📁 **Rendre compte** | Dépôt et recherche de documents, exports Excel ou PDF. |
| 🔐 **Maîtriser les accès** | Droits définis par rôle et par pôle. |
| 🧾 **Tracer** | Journal des opérations importantes. |

## 🚀 Démarrage rapide

**Prérequis :** Git, Docker et Docker Compose.

**1. Configurez l’environnement**, depuis la racine du dépôt cloné :

```bash
cp .env.example .env
```

Dans `.env`, définissez `DB_PASSWORD` et un `JWT_SECRET` long et aléatoire. Ne commitez jamais ce fichier.

**2. Lancez l’application :**

```bash
docker compose up -d --build
```

**3. Ouvrez-la :**

| Service | Adresse |
|---|---|
| Interface web | <http://localhost:8081> |
| Documentation de l’API (Swagger) | <http://localhost:8080/swagger-ui.html> |

Des données de démonstration sont chargées au premier démarrage. Le [guide utilisateur](docs/guide-utilisateur.md) présente les parcours et les rôles.

> [!WARNING]
> Cette configuration est destinée à un usage local. Avant toute mise en ligne, supprimez ou modifiez les comptes et données de démonstration, puis suivez le [guide de déploiement](docs/deploiement.md).

**4. Arrêtez les services :**

```bash
docker compose down
```

Pour lancer le backend et le frontend sans Docker, consultez le [guide d’installation](docs/installation.md).

## 🛠️ Technologies

| Couche | Outils |
|---|---|
| Interface | Angular 21, Angular Material, Chart.js |
| API | Java 21, Spring Boot, Spring Security, Spring Data JPA |
| Données | PostgreSQL 16, migrations Flyway |
| Exécution | Docker, Docker Compose, Nginx |

## 🏗️ Architecture

### Vue d’ensemble

```mermaid
flowchart LR
    utilisateur(["👤 Utilisateur"])
    spa["🖥️ <b>Angular 21</b><br/>écrans · guards<br/>intercepteur JWT"]
    nginx{{"<b>Nginx</b><br/>interface · proxy /api"}}
    api["⚙️ <b>API Spring Boot</b><br/>Sécurité JWT<br/>↓<br/>Contrôleurs REST<br/>↓<br/>Services métier<br/>↓<br/>Spring Data JPA"]
    base[("PostgreSQL 16<br/>Flyway")]
    fichiers[("Documents<br/>volume persistant")]

    utilisateur --> spa
    spa <-->|REST · JWT| nginx
    nginx <-->|/api| api
    api --> base
    api --> fichiers

    classDef front fill:#fde8ec,stroke:#c3002f,color:#1f2328
    classDef proxy fill:#e6f4ea,stroke:#1a7f37,color:#1f2328
    classDef back fill:#eef6e8,stroke:#4c8c2b,color:#1f2328
    classDef data fill:#e7efff,stroke:#2f5fc4,color:#1f2328
    class spa front
    class nginx proxy
    class api back
    class base,fichiers data
```

### Parcours d’une requête

```mermaid
sequenceDiagram
    autonumber
    actor U as Utilisateur
    participant A as Angular
    participant N as Nginx
    participant S as Spring Security
    participant M as Contrôleurs et services
    participant D as PostgreSQL

    U->>A: Consulte une réforme
    A->>N: Requête /api avec jeton JWT
    N->>S: Transmet la requête
    S->>S: Vérifie le jeton
    alt Jeton valide
        S->>M: Identité et rôle
        M->>M: Contrôle le rôle et le pôle
        alt Accès autorisé
            M->>D: Lit les données
            D-->>M: Résultat
            M-->>A: Réponse JSON
            A-->>U: Affiche la réforme
        else Accès refusé
            M-->>A: Refus
        end
    else Jeton invalide ou expiré
        S-->>A: Rejet
    end
```

### Responsabilités par couche

| Couche | Rôle | Ne fait pas |
|---|---|---|
| **Angular** | Affichage, navigation, ajout du jeton | Décider seul des droits |
| **Nginx** | Servir l’interface, relayer `/api` | Appliquer les règles métier |
| **Spring Security et services** | Authentifier, autoriser, appliquer les règles | Gérer l’affichage |
| **PostgreSQL et volume** | Conserver données et fichiers | Être accédés par le navigateur |

> [!NOTE]
> En développement sans Docker, Angular appelle directement l’API, sans passer par Nginx.

Pour aller plus loin : [documentation d’architecture](docs/architecture.md).

## 🗂️ Organisation du dépôt

```text
.
├── backend/             API REST et logique métier
├── frontend/            Application web Angular
├── docs/                Documentation technique et fonctionnelle
└── docker-compose.yml
```

## 📚 Documentation

| Guide | Contenu |
|---|---|
| [Guide utilisateur](docs/guide-utilisateur.md) | Fonctionnalités et parcours par rôle |
| [Installation](docs/installation.md) | Prérequis et démarrage local |
| [Architecture](docs/architecture.md) | Organisation technique et flux |
| [Modèle de données](docs/modele-donnees.md) | Entités et relations |
| [Note de conception](docs/note-de-conception.md) | Principes et choix |
| [Déploiement](docs/deploiement.md) | Configuration et exploitation |

---

<div align="center">
<sub>Un espace de travail partagé pour rendre l’avancement plus lisible.</sub>
</div>