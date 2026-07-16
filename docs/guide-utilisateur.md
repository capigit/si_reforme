# Guide utilisateur — MVP CTSP-RFP

## Comptes de démonstration

Au premier démarrage, l'application crée automatiquement les comptes suivants (voir `backend/.../seed/DataSeeder.java`). **À changer ou désactiver avant tout déploiement réel** (voir [deploiement.md](deploiement.md)).

| Rôle | Email | Mot de passe | Pôle |
|---|---|---|---|
| Administrateur système | admin@ctsprfp.bj | Admin@2026 | — |
| Secrétaire Exécutif | secretaire.executif@ctsprfp.bj | SecEx@2026 | — |
| Lecteur | lecteur@ctsprfp.bj | Lecteur@2026 | — |
| Chef de Pôle | chef.pole@ctsprfp.bj | ChefPole@2026 | Pôle Réformes Budgétaires |
| Assistant technique | assistant.technique@ctsprfp.bj | Assist@2026 | Pôle Réformes Budgétaires |
| Chef de Pôle | chef.pole.fiscal@ctsprfp.bj | ChefFiscal@2026 | Pôle Réformes Fiscales |
| Assistant technique | assistant.fiscal@ctsprfp.bj | AssistFiscal@2026 | Pôle Réformes Fiscales |
| Chef de Pôle | chef.pole.dette@ctsprfp.bj | ChefDette@2026 | Pôle Gestion de la Dette |
| Assistant technique | assistant.dette@ctsprfp.bj | AssistDette@2026 | Pôle Gestion de la Dette |
| Chef de Pôle | chef.pole.controle@ctsprfp.bj | ChefControle@2026 | Pôle Contrôle et Audit Interne |
| Assistant technique | assistant.controle@ctsprfp.bj | AssistControle@2026 | Pôle Contrôle et Audit Interne |

Un jeu de données étoffé est préchargé pour permettre une revue réaliste de l'interface : 4 pôles, 6 axes stratégiques, 7 structures porteuses, **24 réformes** (6 par pôle, statuts variés : en cours, achevée, en retard, suspendue, non démarrée), une soixantaine d'actions associées et une quinzaine de documents PDF de démonstration téléchargeables.

## Vue d'ensemble des droits par rôle

| Fonctionnalité | Admin | Secrétaire Exécutif | Chef de Pôle | Assistant technique | Lecteur |
|---|:---:|:---:|:---:|:---:|:---:|
| Tableau de bord | Global | Global | Son pôle | Son pôle | Global (lecture) |
| Consulter les réformes | Toutes | Toutes | Son pôle | Son pôle | Toutes |
| Créer/modifier une réforme | Oui | Non | Son pôle | Non | Non |
| Créer/modifier une action | Oui | Non | Son pôle | Son pôle | Non |
| Déposer un document | Oui | Non | Son pôle | Son pôle | Non |
| Exports Excel / PDF | Oui | Oui | Son pôle | Son pôle | Oui (lecture) |
| Gérer les utilisateurs | Oui | Non | Non | Non | Non |
| Gérer les référentiels (pôles, axes, structures) | Oui | Non | Non | Non | Non |
| Consulter le journal d'audit | Oui | Oui | Non | Non | Non |

## Parcours par module

### 1. Connexion

Se connecter avec son email et son mot de passe sur la page d'accueil. En cas d'expiration de session, l'application redirige automatiquement vers la page de connexion.

### 2. Tableau de bord

Après connexion, l'utilisateur arrive sur le tableau de bord : nombre de réformes suivies, nombre d'actions, avancement moyen, actions en retard, répartition des réformes par statut, avancement moyen par pôle et par axe stratégique. Un Chef de Pôle ou un Assistant technique ne voit que les données de son pôle ; les autres rôles voient l'ensemble.

### 3. Réformes

- **Liste** (`Réformes` dans le menu) : filtrage par statut, pôle, axe stratégique ; pagination.
- **Créer une réforme** (Admin, Chef de Pôle) : bouton "Nouvelle réforme" — renseigner intitulé, description, axe, pôle, structure porteuse, responsable, dates, statut et niveau d'avancement.
- **Détail d'une réforme** : cliquer sur une ligne de la liste. Affiche les informations générales, la liste des actions et des documents associés, et permet l'export PDF de la synthèse.
- **Modifier** (Admin, ou Chef de Pôle du pôle concerné) : bouton "Modifier" dans le détail.

### 4. Actions et jalons

Depuis le détail d'une réforme, section "Actions et jalons" : bouton "Ajouter une action" (Admin, Chef de Pôle, Assistant technique du pôle concerné). Chaque action comporte un intitulé, un responsable, une échéance, un indicateur associé, un état d'exécution et des commentaires. Cliquer sur une action existante pour la modifier.

### 5. Documents

Depuis le détail d'une réforme, section "Documents" : bouton "Ajouter un document" (mêmes droits que pour les actions). Formats acceptés : PDF, Excel (.xlsx/.xls), Word (.docx/.doc), 20 Mo maximum. Un document peut être associé à une action précise ou directement à la réforme. Le bouton de téléchargement permet de récupérer le fichier original.

### 6. Rapports et exports

- Depuis la liste des réformes : "Export Excel" (toutes les réformes visibles, selon les filtres actifs) et "Export PDF" (état global).
- Depuis le détail d'une réforme : "Exporter la synthèse" (PDF détaillé de la réforme et de ses actions).

### 7. Utilisateurs (Admin uniquement)

Menu "Utilisateurs" : création, modification, changement de mot de passe, activation/désactivation des comptes. Chaque utilisateur se voit attribuer un rôle et, sauf pour Admin/Secrétaire Exécutif/Lecteur, un pôle qui détermine son périmètre d'accès.

### 8. Référentiels (Admin uniquement)

Menu "Référentiels" : gestion des pôles, des axes stratégiques et des structures porteuses utilisés dans les formulaires de réforme.

### 9. Journal d'audit (Admin, Secrétaire Exécutif)

Menu "Journal d'audit" : historique des actions significatives (connexions, créations/modifications de réformes, actions, documents, utilisateurs) avec date, auteur et adresse IP, à des fins de traçabilité.
