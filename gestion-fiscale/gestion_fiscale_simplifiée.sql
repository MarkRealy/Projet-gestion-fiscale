CREATE DATABASE gestion_fiscale_simplifiee;

\c gestion_fiscale

-- Table pour les rôles des utilisateurs
CREATE TABLE public.role (
    role_id SERIAL PRIMARY KEY,
    role_name VARCHAR(20) NOT NULL UNIQUE
);

-- Table pour les informations des utilisateurs
CREATE TABLE public.user (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role_id INTEGER NOT NULL REFERENCES public.role(role_id),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    UNIQUE (username)
);

-- Table pour les types d'impôts
CREATE TABLE public.tax_type (
    tax_type_no SERIAL PRIMARY KEY,
    tax_type_desc VARCHAR(50) NOT NULL UNIQUE
);

-- Table pour les périodes fiscales
CREATE TABLE public.tax_period (
    tax_period_no SERIAL PRIMARY KEY,
    tper_year INTEGER NOT NULL,
    start_date DATE,
    end_date DATE,
    payment_deadline_days INTEGER,
    UNIQUE (tper_year)
);

-- Table pour les contribuables
CREATE TABLE public.tax_payer (
    tax_payer_no BIGINT PRIMARY KEY,
    nif VARCHAR(20) UNIQUE NOT NULL,
    registration_date DATE,
    UNIQUE (nif)
);

-- Table pour les règles fiscales (simplifiée)
CREATE TABLE public.tax_rule_change (
    rule_id SERIAL PRIMARY KEY,
    tax_type_no INTEGER NOT NULL REFERENCES public.tax_type(tax_type_no),
    rule_name VARCHAR(50) NOT NULL, -- Ex: 'pourcentage', 'seuil'
    rule_value NUMERIC(16, 4) NOT NULL,
    effective_year INTEGER NOT NULL, -- Année d'application de cette règle
    UNIQUE (tax_type_no, rule_name, effective_year)
);

-- Table pour les statuts de calcul d'impôt
CREATE TABLE public.calc_status (
    calc_status_no SERIAL PRIMARY KEY,
    calc_status_desc VARCHAR(50) NOT NULL UNIQUE
);

-- Table pour les évaluations d'impôt
CREATE TABLE public.assessment (
    assess_no BIGINT PRIMARY KEY,
    tax_payer_no BIGINT NOT NULL REFERENCES public.tax_payer(tax_payer_no),
    tax_type_no INTEGER NOT NULL REFERENCES public.tax_type(tax_type_no),
    tax_period_no INTEGER REFERENCES public.tax_period(tax_period_no),
    amount_to_pay NUMERIC(16, 2) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'Non payé',
    payment_date DATE,
    payment_due_date DATE,
    assessment_date DATE NOT NULL DEFAULT CURRENT_DATE,
    calc_status_no INTEGER REFERENCES public.calc_status(calc_status_no),
    UNIQUE (tax_payer_no, tax_type_no, tax_period_no)
);

-- Table pour les types de paiement
CREATE TABLE public.payment_type (
    payment_type_no SERIAL PRIMARY KEY,
    payment_type_desc VARCHAR(20) NOT NULL UNIQUE
);

-- Table pour le suivi des approbations
CREATE TABLE public.approval_log (
    approval_id SERIAL PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    record_id INTEGER NOT NULL,
    change_description TEXT NOT NULL,
    submitted_by_user_id INTEGER NOT NULL REFERENCES public.user(user_id),
    submission_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'En attente',
    approved_by_user_id INTEGER REFERENCES public.user(user_id),
    approval_date TIMESTAMP WITHOUT TIME ZONE
);

-- Table pour le suivi des tâches des admins
CREATE TABLE public.admin_task (
    task_id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES public.user(user_id),
    task_description TEXT NOT NULL,
    start_time TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP WITHOUT TIME ZONE,
    status VARCHAR(20) NOT NULL DEFAULT 'En cours'
);

-- Table pour le suivi de la vérification des tâches des admins
CREATE TABLE public.task_verification (
    verification_id SERIAL PRIMARY KEY,
    task_id INTEGER NOT NULL REFERENCES public.admin_task(task_id),
    verified_by_user_id INTEGER NOT NULL REFERENCES public.user(user_id),
    verification_time TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'Non vérifié',
    comments TEXT
);

-- Index pour optimiser les recherches fréquentes
CREATE INDEX idx_tax_payer_nif ON public.tax_payer (nif);
CREATE INDEX idx_assessment_tax_payer ON public.assessment (tax_payer_no);
CREATE INDEX idx_assessment_payment_status ON public.assessment (payment_status);
CREATE INDEX idx_assessment_tax_period ON public.assessment (tax_period_no);
CREATE INDEX idx_user_role_id ON public.user (role_id);
CREATE INDEX idx_admin_task_user_id ON public.admin_task (user_id);
CREATE INDEX idx_task_verification_task_id ON public.task_verification (task_id);
CREATE INDEX idx_approval_log_submitted_by ON public.approval_log (submitted_by_user_id);
CREATE INDEX idx_tax_rule_change_type_year ON public.tax_rule_change (tax_type_no, effective_year);
CREATE INDEX idx_validation_log_table_record ON public.validation_log (table_name, record_id);
CREATE INDEX idx_tax_parameter_value_version_form_line_date ON public.tax_parameter_value (version_no, form_no, line_no, effective_date);














-- Table pour les versions des formulaires de paramétrage d'impôt
CREATE TABLE public.form_version (
    version_no INTEGER NOT NULL, -- Numéro de version du formulaire
    form_no INTEGER NOT NULL, -- Numéro identifiant le formulaire (peut être lié au type d'impôt)
    version_label VARCHAR(50), -- Libellé de la version du formulaire
    valid_from DATE, -- Date de début de validité de cette version
    valid_to DATE, -- Date de fin de validité de cette version
    PRIMARY KEY (version_no, form_no)
);

-- Table pour les lignes (paramètres) des formulaires de paramétrage d'impôt
CREATE TABLE public.form_line (
    line_no INTEGER NOT NULL, -- Numéro de la ligne dans le formulaire
    version_no INTEGER NOT NULL, -- Numéro de version du formulaire
    form_no INTEGER NOT NULL, -- Numéro du formulaire
    line_label VARCHAR(100) NOT NULL, -- Libellé du paramètre (ex: Pourcentage IRSA)
    parameter_type VARCHAR(50), -- Type de paramètre (pourcentage, seuil, formule)
    imposition_base_no INTEGER REFERENCES public.imposition_base(imposition_base_no), -- Clé étrangère optionnelle vers la base d'imposition
    PRIMARY KEY (line_no, version_no, form_no),
    FOREIGN KEY (version_no, form_no) REFERENCES public.form_version (version_no, form_no)
);

-- Table pour stocker les valeurs des paramètres de paramétrage d'impôt
CREATE TABLE public.tax_parameter_value (
    parameter_value_id SERIAL PRIMARY KEY,
    version_no INTEGER NOT NULL, -- Numéro de version du formulaire
    form_no INTEGER NOT NULL, -- Numéro du formulaire
    line_no INTEGER NOT NULL, -- Numéro de la ligne (paramètre)
    parameter_value VARCHAR(255), -- Valeur du paramètre
    effective_date DATE NOT NULL, -- Date d'effet de cette valeur du paramètre
    FOREIGN KEY (version_no, form_no, line_no) REFERENCES public.form_line (version_no, form_no, line_no),
    UNIQUE (version_no, form_no, line_no, effective_date)
);

-- Table pour les bases d'imposition (revenu, chiffre d'affaires, etc.)
CREATE TABLE public.imposition_base (
    imposition_base_no SERIAL PRIMARY KEY,
    base_description VARCHAR(100) NOT NULL UNIQUE -- Description unique de la base d'imposition
);

-- Table potentiellement nécessaire pour stocker des données financières récurrentes des contribuables
CREATE TABLE public.tax_payer_financial_data (
    financial_data_id SERIAL PRIMARY KEY,
    tax_payer_no BIGINT NOT NULL REFERENCES public.tax_payer(tax_payer_no), -- Clé étrangère vers le contribuable
    financial_year INTEGER NOT NULL, -- Année fiscale des données
    data_key VARCHAR(50) NOT NULL, -- Clé identifiant le type de donnée (ex: revenu annuel)
    data_value NUMERIC(16, 2), -- Valeur de la donnée financière
    UNIQUE (tax_payer_no, financial_year, data_key)
);

-- Table potentiellement nécessaire pour définir des règles d'assujettissement aux types d'impôts
CREATE TABLE public.tax_type_assujettement_rules (
    assujettement_rule_id SERIAL PRIMARY KEY,
    tax_type_no INTEGER NOT NULL REFERENCES public.tax_type(tax_type_no), -- Clé étrangère vers le type d'impôt
    rule_description TEXT NOT NULL, -- Description de la règle d'assujettissement
    -- Ajoutez des colonnes pour définir les conditions (ex: seuil de revenu, type d'activité)
    UNIQUE (tax_type_no, rule_description)
);

-- Table pour le journal des validations (peut être combinée avec approval_log si les rôles sont clairs)
CREATE TABLE public.validation_log (
    validation_log_id SERIAL PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL, -- Nom de la table validée
    record_id INTEGER NOT NULL, -- ID de l'enregistrement validé
    validation_status VARCHAR(20) NOT NULL, -- Statut de la validation ('Validé', 'Non validé')
    validation_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP, -- Date et heure de la validation
    validated_by_user_id INTEGER REFERENCES public.user(user_id), -- Clé étrangère vers l'utilisateur ayant validé
    comments TEXT -- Commentaires sur la validation
);