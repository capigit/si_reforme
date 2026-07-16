# Modèle de données — MVP CTSP-RFP

Schéma versionné via Flyway : `backend/src/main/resources/db/migration/V1__init_schema.sql`.

## Diagramme entité-association (simplifié)

```
Pole 1───* User
Pole 1───* Reforme
AxeStrategique 1───* Reforme
StructurePorteuse 1───* Reforme
User 1───* Reforme (responsable)
User 1───* Reforme (createdBy)
Reforme 1───* Action
User 1───* Action (responsable)
Reforme 1───* Document
Action 1───* Document
User 1───* Document (uploadePar)
User 1───* AuditLog (utilisateur)
```

## Tables

### `poles`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| nom | VARCHAR(150) | NOT NULL, UNIQUE |
| description | TEXT | |
| created_at / updated_at | TIMESTAMP | NOT NULL |

### `axes_strategiques`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| nom | VARCHAR(200) | NOT NULL, UNIQUE |
| description | TEXT | |
| created_at / updated_at | TIMESTAMP | NOT NULL |

### `structures_porteuses`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| nom | VARCHAR(200) | NOT NULL |
| sigle | VARCHAR(50) | |
| created_at / updated_at | TIMESTAMP | NOT NULL |

### `users`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| nom, prenom | VARCHAR(100) | NOT NULL |
| email | VARCHAR(180) | NOT NULL, UNIQUE |
| mot_de_passe_hash | VARCHAR(255) | NOT NULL (BCrypt) |
| role | VARCHAR(30) | NOT NULL, CHECK IN (ADMIN, SECRETAIRE_EXECUTIF, CHEF_POLE, ASSISTANT_TECHNIQUE, LECTEUR) |
| pole_id | BIGINT | FK → poles(id), NULL autorisé (ADMIN/SECRETAIRE_EXECUTIF/LECTEUR n'ont pas de pôle) |
| actif | BOOLEAN | NOT NULL, DEFAULT TRUE |
| derniere_connexion | TIMESTAMP | |
| created_at / updated_at | TIMESTAMP | NOT NULL |

### `reformes`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| intitule | VARCHAR(255) | NOT NULL |
| description | TEXT | |
| axe_strategique_id | BIGINT | FK → axes_strategiques(id), NULL autorisé |
| pole_id | BIGINT | FK → poles(id), NOT NULL |
| structure_porteuse_id | BIGINT | FK → structures_porteuses(id), NULL autorisé |
| responsable_id | BIGINT | FK → users(id), NULL autorisé |
| date_debut, date_fin_prevue, date_fin_reelle | DATE | |
| statut | VARCHAR(30) | NOT NULL, CHECK IN (NON_DEMARREE, EN_COURS, ACHEVEE, EN_RETARD, SUSPENDUE) |
| niveau_avancement | INTEGER | NOT NULL, CHECK BETWEEN 0 AND 100 |
| created_by | BIGINT | FK → users(id) |
| created_at / updated_at | TIMESTAMP | NOT NULL |

### `actions`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| reforme_id | BIGINT | FK → reformes(id), NOT NULL, ON DELETE CASCADE |
| intitule | VARCHAR(255) | NOT NULL |
| description | TEXT | |
| responsable_id | BIGINT | FK → users(id), NULL autorisé |
| echeance | DATE | |
| indicateur_associe | VARCHAR(255) | |
| etat_execution | VARCHAR(30) | NOT NULL, CHECK IN (NON_DEMARREE, EN_COURS, TERMINEE, EN_RETARD) |
| commentaires | TEXT | |
| created_at / updated_at | TIMESTAMP | NOT NULL |

### `documents`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| nom_fichier | VARCHAR(255) | NOT NULL (nom original du fichier) |
| chemin_stockage | VARCHAR(500) | NOT NULL (clé de stockage interne, UUID) |
| type_mime | VARCHAR(150) | |
| taille | BIGINT | en octets |
| reforme_id | BIGINT | FK → reformes(id), ON DELETE CASCADE |
| action_id | BIGINT | FK → actions(id), ON DELETE CASCADE, NULL autorisé |
| uploade_par_id | BIGINT | FK → users(id) |
| date_upload | TIMESTAMP | NOT NULL |

### `audit_logs`
| Colonne | Type | Contraintes |
|---|---|---|
| id | BIGSERIAL | PK |
| utilisateur_id | BIGINT | FK → users(id), ON DELETE SET NULL |
| action | VARCHAR(100) | NOT NULL (ex. CREATE_REFORME, LOGIN, DEACTIVATE_USER) |
| entite | VARCHAR(100) | nom de l'entité concernée |
| entite_id | BIGINT | identifiant de l'entité concernée |
| date_action | TIMESTAMP | NOT NULL |
| details | TEXT | |
| adresse_ip | VARCHAR(64) | |

## Règles métier notables

- Une **réforme** appartient obligatoirement à un pôle (`pole_id NOT NULL`) : c'est la clé de la visibilité RBAC par périmètre.
- Le **statut** et le **niveau d'avancement** d'une réforme sont des champs libres modifiables par un Administrateur ou le Chef du Pôle concerné (pas de calcul automatique dans le MVP).
- Les suppressions physiques de réformes/actions ne sont pas exposées via l'API : seule la désactivation (utilisateurs) ou le changement de statut (réformes, ex. `SUSPENDUE`) est possible, afin de préserver la traçabilité exigée par le cahier des charges.
