

-- Supprimer la base de données si elle existe (pour un environnement de test/développement propre)
-- DROP DATABASE IF EXISTS gestion_fiscale;

-- Créer la base de données
-- CREATE DATABASE gestion_fiscale; -- Souvent fait en dehors du script principal

-- Se connecter à la base de données (nécessaire si vous exécutez via psql dans un seul script)
\c gestion_fiscale

-- Fonction Trigger pour mettre à jour automatiquement la date de modification
CREATE OR REPLACE FUNCTION update_modification_timestamp()
RETURNS TRIGGER AS $$
BEGIN
   NEW.date_modification = NOW(); -- NOW() est équivalent à CURRENT_TIMESTAMP
   RETURN NEW;
END;
$$ language 'plpgsql';

-- Table pour les rôles des utilisateurs
CREATE TABLE public.role (
    role_id SERIAL PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE -- Nom unique du rôle
);

-- Table pour les informations des utilisateurs
CREATE TABLE public.user (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role_id INTEGER NOT NULL REFERENCES public.role(role_id),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(100) NOT NULL UNIQUE,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,                    -- Statut activé/désactivé, booléen, obligatoire, défaut VRAI
    account_expired BOOLEAN NOT NULL DEFAULT FALSE,           -- Statut compte expiré, booléen, obligatoire, défaut FAUX
    account_locked BOOLEAN NOT NULL DEFAULT FALSE,            -- Statut compte verrouillé, booléen, obligatoire, défaut FAUX
    credentials_expired BOOLEAN NOT NULL DEFAULT FALSE,       -- Statut identifiants expirés, booléen, obligatoire, défaut FAUX
    date_creation TIMESTAMP NOT NULL,                         -- Date/heure de création, obligatoire
    date_modification TIMESTAMP NOT NULL                     -- Date/heure de dernière modification, obligatoire
);

-- Table pour les types d'impôts
CREATE TABLE public.tax_type (
    tax_type_no SERIAL PRIMARY KEY,
    tax_type_desc VARCHAR(100) NOT NULL UNIQUE,
    payment_deadline_days INTEGER, -- Délai de paiement en jours pour effectuer le paiement
    payment_schedule_type VARCHAR(50),
    fixed_deadline_month INTEGER,
    fixed_deadline_day_start INTEGER,
    fixed_deadline_day_end INTEGER
);

-- Table pour les périodes fiscales
CREATE TABLE public.tax_period (
    tax_period_no SERIAL PRIMARY KEY,
    tper_year INTEGER NOT NULL, -- Année de la période fiscale
    start_date DATE NOT NULL, -- Date de début de la période fiscale
    end_date DATE NOT NULL, -- Date de fin de la période fiscale
    -- Une contrainte d'unicité pour les périodes
    -- Permet plusieurs périodes par an si leurs dates diffèrent (ex: mensuel, trimestriel, annuel)
    UNIQUE (tper_year, start_date, end_date),
    CONSTRAINT chk_tax_period_dates CHECK (end_date >= start_date)
);

-- Table pour les informations des contribuables
CREATE TABLE public.tax_payer (
    tax_payer_no BIGINT PRIMARY KEY, -- ID manuel
    nif VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    registration_date DATE NOT NULL, -- Rendu NOT NULL
    entity_type VARCHAR(20) NOT NULL DEFAULT 'COMPANY', -- Ex: 'COMPANY', 'INDIVIDUAL'
    est_salarie BOOLEAN NOT NULL DEFAULT false,
    regime_fiscal VARCHAR(50), -- Ex: 'IR_TVA', 'IS', stocké après détermination
    ca_annee_precedente NUMERIC(16, 2) -- Pour stocker le CA N-1 utilisé pour le régime
);

-- Table pour les règles fiscales
CREATE TABLE public.tax_rule_change (
    rule_id SERIAL PRIMARY KEY,
    tax_type_no INTEGER NOT NULL REFERENCES public.tax_type(tax_type_no),
    rule_name VARCHAR(100) NOT NULL,
    rule_value NUMERIC(16, 4) NOT NULL,
    effective_date DATE NOT NULL,
    end_date DATE,
    UNIQUE (tax_type_no, rule_name, effective_date),
    CONSTRAINT chk_tax_rule_change_dates CHECK (end_date IS NULL OR end_date > effective_date)
);

-- Table pour les statuts de calcul d'impôt
CREATE TABLE public.calc_status (
    calc_status_no SERIAL PRIMARY KEY,
    calc_status_desc VARCHAR(50) NOT NULL UNIQUE
);

-- Table pour stocker les informations financières fournies PAR PÉRIODE lors du calcul d'impôt
CREATE TABLE public.tax_calculation_data (
    calculation_id SERIAL PRIMARY KEY,
    tax_payer_no BIGINT NOT NULL REFERENCES public.tax_payer(tax_payer_no), -- Clé étrangère vers le contribuable
    tax_type_no INTEGER NOT NULL REFERENCES public.tax_type(tax_type_no), -- Clé étrangère vers le type d'impôt
    tax_period_no INTEGER NOT NULL REFERENCES public.tax_period(tax_period_no), -- Clé étrangère vers la période fiscale concernée
    calculation_date DATE NOT NULL DEFAULT CURRENT_DATE, -- Date à laquelle ces données ont été enregistrées ou calculées
    chiffre_affaire NUMERIC(19, 2), -- Chiffre d'affaires déclaré POUR CETTE PÉRIODE
    depenses NUMERIC(19, 2), -- Dépenses déclarées POUR CETTE PÉRIODE
    benefice_net NUMERIC(19, 2),
    salaire_mensuel NUMERIC(19, 2),
    -- Champs d'audit
    date_creation TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tax_payer_no, tax_type_no, tax_period_no)
);

-- Le trigger pour mettre à jour 'date_modification' doit toujours être appliqué à cette table.
CREATE TRIGGER update_tax_calculation_data_modtime
BEFORE UPDATE ON public.tax_calculation_data
FOR EACH ROW
EXECUTE FUNCTION update_modification_timestamp();

-- Table pour les résultats de calcul détaillés
CREATE TABLE public.tax_calculation_result (
    result_id SERIAL PRIMARY KEY,
    calculation_data_id INTEGER NOT NULL UNIQUE REFERENCES public.tax_calculation_data(calculation_id),
    tax_payer_no BIGINT NOT NULL REFERENCES public.tax_payer(tax_payer_no),
    calculation_datetime TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    taxable_base NUMERIC(16, 2), -- Base sur laquelle l'impôt est calculé
    applied_rate NUMERIC(10, 4), -- Valeur de règle qui a été effectivement appliquée lors du calcul
    applied_rate_rule_id INTEGER REFERENCES public.tax_rule_change(rule_id), -- Référence à la ligne spécifique dans tax_rule_change qui a fourni le applied_rate. Important pour l'audit
    calculated_tax_amount NUMERIC(16, 2) NOT NULL, -- Montant "brut" de l'impôt,
    adjustments NUMERIC(16, 2) NOT NULL DEFAULT 0.00,  -- Montant total des ajustements appliqués au montant brut. Permet d'enregistrer des crédits d'impôt, des majorations, des déductions spécifiques non comprises dans la base imposable
    final_tax_amount NUMERIC(16, 2) NOT NULL, -- Résultat final qui devrait être reporté dans l'Assessment
    calculation_details TEXT, -- champ texte libre pour noter des informations spécifiques, des étapes complexes du calcul
    calc_status_no INTEGER REFERENCES public.calc_status(calc_status_no), -- Statut de cette exécution
    -- Champs d'audit
    date_creation TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Appliquer le trigger à tax_calculation_result
CREATE TRIGGER update_tax_calculation_result_modtime
BEFORE UPDATE ON public.tax_calculation_result
FOR EACH ROW
EXECUTE FUNCTION update_modification_timestamp();

-- Table pour les évaluations d'impôt (avis d'imposition agrégé)
CREATE TABLE public.assessment (
    assess_no SERIAL PRIMARY KEY,
    tax_payer_no BIGINT NOT NULL REFERENCES public.tax_payer(tax_payer_no),
    tax_period_no INTEGER NOT NULL REFERENCES public.tax_period(tax_period_no),
    total_amount_to_pay NUMERIC(16, 2) NOT NULL,
    declaration_status VARCHAR(25) NOT NULL DEFAULT 'BROUILLON', -- Statut pour le cycle de vie de la déclaration
    payment_status VARCHAR(25) NOT NULL DEFAULT 'NON_PAYE',     -- statut de paiement distinct
    payment_date DATE,
    payment_due_date DATE NOT NULL,
    assessment_date DATE NOT NULL DEFAULT CURRENT_DATE, -- Date de création métier de l'avis
    date_creation TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tax_payer_no, tax_period_no) -- Contrainte d'unicité pour un avis global par contribuable et période
);

-- Appliquer le trigger à assessment
CREATE TRIGGER update_assessment_modtime
BEFORE UPDATE ON public.assessment
FOR EACH ROW
EXECUTE FUNCTION update_modification_timestamp();

-- Table pour les types de paiement
CREATE TABLE public.payment_type (
    payment_type_no SERIAL PRIMARY KEY,
    payment_type_desc VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE public.tax_assessment_detail (
    assessment_detail_id SERIAL PRIMARY KEY,
    assessment_id BIGINT NOT NULL REFERENCES public.assessment(assess_no), -- Lien vers l'Assessment global
    tax_type_no INTEGER NOT NULL REFERENCES public.tax_type(tax_type_no), -- Le type de taxe concerné (pour faciliter les requêtes)
    result_id INTEGER UNIQUE NOT NULL REFERENCES public.tax_calculation_result(result_id), -- Lien vers le résultat de calcul détaillé
    calculated_amount NUMERIC(16, 2) NOT NULL,
    taxable_base NUMERIC(16, 2),
    applied_rate NUMERIC(10, 4),
    calculation_details_json JSONB, -- Pour les détails des tranches, etc.
    date_creation TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (assessment_id, tax_type_no) -- Empêche d'avoir deux fois le même type de taxe dans un même assessment
);

-- Appliquer le trigger à tax_assessment_detail
CREATE TRIGGER update_tax_assessment_detail_modtime
BEFORE UPDATE ON public.tax_assessment_detail
FOR EACH ROW
EXECUTE FUNCTION update_modification_timestamp();

-- Table pour les paiements
CREATE TABLE public.payment (
    payment_id SERIAL PRIMARY KEY,
    assessment_no BIGINT NOT NULL REFERENCES public.assessment(assess_no),
    tax_payer_no BIGINT NOT NULL REFERENCES public.tax_payer(tax_payer_no),
    payment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    amount_paid NUMERIC(16, 2) NOT NULL,
    payment_type_no INTEGER NOT NULL REFERENCES public.payment_type(payment_type_no),
    reference_no VARCHAR(100),
    notes TEXT,
    user_id INTEGER REFERENCES public.user(user_id),
    date_creation TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Appliquer le trigger à payment
CREATE TRIGGER update_payment_modtime
BEFORE UPDATE ON public.payment
FOR EACH ROW
EXECUTE FUNCTION update_modification_timestamp();

-- Table pour le suivi des approbations
CREATE TABLE public.approval_log (
    approval_id SERIAL PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL, -- Nom de la table de l'enregistrement concerné (ex: 'admin_task', 'tax_rule_change')
    record_id BIGINT NOT NULL, -- ID de l'enregistrement concerné
    action_description TEXT NOT NULL, -- Description de l'action soumise (ex: 'Achèvement Tâche X', 'Modification Taux Y')
    submitted_by_user_id INTEGER NOT NULL REFERENCES public.user(user_id), -- Qui a soumis
    submission_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP, -- Quand soumis / sert aussi de date de création pour cet enregistrement
    approval_status VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE', -- Statut (Utiliser noms Enum)
    approved_by_user_id INTEGER REFERENCES public.user(user_id), -- Qui a approuvé/rejeté
    approval_date TIMESTAMP WITHOUT TIME ZONE, -- Quand approuvé/rejeté, sert de date_creation pour l'audit
    action_type VARCHAR(20) NOT NULL DEFAULT 'APPROBATION', -- Type (Utiliser noms Enum)
    comments TEXT, -- Commentaires de l'approbateur
    -- Champs d'audit pour l'enregistrement approval_log lui-même
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP -- Quand cette ligne approval_log a été modifiée
);

-- Appliquer le trigger pour mettre à jour date_modification sur approval_log
CREATE TRIGGER update_approval_log_modtime
BEFORE UPDATE ON public.approval_log
FOR EACH ROW
EXECUTE FUNCTION update_modification_timestamp();

-- Table pour le suivi des tâches des admins
CREATE TABLE public.admin_task (
    task_id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES public.user(user_id),
    task_description TEXT NOT NULL,
    target_table_name VARCHAR(50),
    target_record_id BIGINT,
    start_time TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP WITHOUT TIME ZONE,
    status VARCHAR(20) NOT NULL DEFAULT 'EN_COURS',
    date_modification TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Index pour optimiser les recherches fréquentes
CREATE INDEX idx_user_role_id ON public.user (role_id);

CREATE INDEX idx_tax_rule_change_tax_type_no ON public.tax_rule_change(tax_type_no); -- Utile pour FK si requêtes sur tax_type_no seul

CREATE INDEX idx_tax_calc_data_payer ON public.tax_calculation_data(tax_payer_no);
CREATE INDEX idx_tax_calc_data_type ON public.tax_calculation_data(tax_type_no);
CREATE INDEX idx_tax_calc_data_period ON public.tax_calculation_data(tax_period_no);

CREATE INDEX idx_tax_calc_result_rule_id ON public.tax_calculation_result(applied_rate_rule_id);
CREATE INDEX idx_tax_calc_result_status_no ON public.tax_calculation_result(calc_status_no);

CREATE INDEX idx_assessment_tax_payer ON public.assessment (tax_payer_no);
CREATE INDEX idx_assessment_tax_type_no ON public.assessment (tax_type_no); -- Utile pour FK si requêtes sur tax_type_no seul
CREATE INDEX idx_assessment_tax_period ON public.assessment (tax_period_no);
CREATE INDEX idx_assessment_payment_status ON public.assessment (payment_status);
CREATE INDEX idx_assessment_calc_status_no ON public.assessment(calc_status_no);

CREATE INDEX idx_tax_assessment_detail_assessment_id ON public.tax_assessment_detail (assessment_id);
CREATE INDEX idx_tax_assessment_detail_tax_type_no ON public.tax_assessment_detail (tax_type_no);
CREATE INDEX idx_tax_assessment_detail_result_id ON public.tax_assessment_detail (result_id);

CREATE INDEX idx_payment_assessment_no ON public.payment(assessment_no);
CREATE INDEX idx_payment_payment_type_no ON public.payment(payment_type_no);
CREATE INDEX idx_payment_user_id ON public.payment(user_id);

CREATE INDEX idx_approval_log_submitted_by ON public.approval_log (submitted_by_user_id);
CREATE INDEX idx_approval_log_approved_by ON public.approval_log (approved_by_user_id);
CREATE INDEX idx_approval_log_status ON public.approval_log (approval_status);
CREATE INDEX idx_approval_log_record ON public.approval_log (table_name, record_id);

CREATE INDEX idx_admin_task_user_id ON public.admin_task (user_id);
CREATE INDEX idx_admin_task_status ON public.admin_task (status);


ALTER TABLE tax_calculation_result
ADD COLUMN tax_payer_no BIGINT NOT NULL;

ALTER TABLE tax_calculation_result
ADD CONSTRAINT fk_tax_calculation_result_tax_payer
FOREIGN KEY (tax_payer_no) REFERENCES tax_payer (tax_payer_no);

ALTER TABLE assessment
ADD COLUMN tax_payer_no BIGINT NOT NULL;

ALTER TABLE assessment
ADD CONSTRAINT fk_assessment_tax_payer
FOREIGN KEY (tax_payer_no) REFERENCES tax_payer (tax_payer_no);

ALTER TABLE payment
ADD COLUMN tax_payer_no BIGINT NOT NULL;

ALTER TABLE payment
ADD CONSTRAINT fk_payment_tax_payer
FOREIGN KEY (tax_payer_no) REFERENCES tax_payer (tax_payer_no);