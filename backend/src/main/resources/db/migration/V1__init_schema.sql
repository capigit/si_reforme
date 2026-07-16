-- Referentiels
CREATE TABLE poles (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(150) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE axes_strategiques (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE structures_porteuses (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(200) NOT NULL,
    sigle VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

-- Utilisateurs
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL CHECK (role IN ('ADMIN','SECRETAIRE_EXECUTIF','CHEF_POLE','ASSISTANT_TECHNIQUE','LECTEUR')),
    pole_id BIGINT REFERENCES poles(id) ON DELETE SET NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    derniere_connexion TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_pole ON users(pole_id);

-- Reformes
CREATE TABLE reformes (
    id BIGSERIAL PRIMARY KEY,
    intitule VARCHAR(255) NOT NULL,
    description TEXT,
    axe_strategique_id BIGINT REFERENCES axes_strategiques(id) ON DELETE SET NULL,
    pole_id BIGINT NOT NULL REFERENCES poles(id) ON DELETE RESTRICT,
    structure_porteuse_id BIGINT REFERENCES structures_porteuses(id) ON DELETE SET NULL,
    responsable_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    date_debut DATE,
    date_fin_prevue DATE,
    date_fin_reelle DATE,
    statut VARCHAR(30) NOT NULL DEFAULT 'NON_DEMARREE' CHECK (statut IN ('NON_DEMARREE','EN_COURS','ACHEVEE','EN_RETARD','SUSPENDUE')),
    niveau_avancement INTEGER NOT NULL DEFAULT 0 CHECK (niveau_avancement BETWEEN 0 AND 100),
    created_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_reformes_pole ON reformes(pole_id);
CREATE INDEX idx_reformes_statut ON reformes(statut);
CREATE INDEX idx_reformes_axe ON reformes(axe_strategique_id);

-- Actions / jalons
CREATE TABLE actions (
    id BIGSERIAL PRIMARY KEY,
    reforme_id BIGINT NOT NULL REFERENCES reformes(id) ON DELETE CASCADE,
    intitule VARCHAR(255) NOT NULL,
    description TEXT,
    responsable_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    echeance DATE,
    indicateur_associe VARCHAR(255),
    etat_execution VARCHAR(30) NOT NULL DEFAULT 'NON_DEMARREE' CHECK (etat_execution IN ('NON_DEMARREE','EN_COURS','TERMINEE','EN_RETARD')),
    commentaires TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_actions_reforme ON actions(reforme_id);
CREATE INDEX idx_actions_etat ON actions(etat_execution);

-- Documents (GED)
CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    nom_fichier VARCHAR(255) NOT NULL,
    chemin_stockage VARCHAR(500) NOT NULL,
    type_mime VARCHAR(150),
    taille BIGINT,
    reforme_id BIGINT REFERENCES reformes(id) ON DELETE CASCADE,
    action_id BIGINT REFERENCES actions(id) ON DELETE CASCADE,
    uploade_par_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    date_upload TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_documents_reforme ON documents(reforme_id);
CREATE INDEX idx_documents_action ON documents(action_id);

-- Journal d'audit
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    utilisateur_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    entite VARCHAR(100),
    entite_id BIGINT,
    date_action TIMESTAMP NOT NULL DEFAULT now(),
    details TEXT,
    adresse_ip VARCHAR(64)
);

CREATE INDEX idx_audit_logs_date ON audit_logs(date_action);
CREATE INDEX idx_audit_logs_utilisateur ON audit_logs(utilisateur_id);
