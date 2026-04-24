-- ============================================================
-- TalynX — Préparez votre carrière avec l'IA
-- Database Schema - MySQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS emploi_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE emploi_platform;

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,   -- stored as SHA-256 hash
    full_name   VARCHAR(100),
    phone       VARCHAR(20),
    address     VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: cvs
-- ============================================================
CREATE TABLE IF NOT EXISTS cvs (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    title       VARCHAR(150) NOT NULL,
    summary     TEXT,
    education   TEXT,
    experience  TEXT,
    languages   TEXT,
    hobbies     TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE: skills
-- ============================================================
CREATE TABLE IF NOT EXISTS skills (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    cv_id       INT NOT NULL,
    skill_name  VARCHAR(100) NOT NULL,
    level       ENUM('Débutant','Intermédiaire','Avancé','Expert') DEFAULT 'Intermédiaire',
    FOREIGN KEY (cv_id) REFERENCES cvs(id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE: job_offers
-- ============================================================
CREATE TABLE IF NOT EXISTS job_offers (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(150) NOT NULL,
    company         VARCHAR(100) NOT NULL,
    location        VARCHAR(100),
    description     TEXT,
    required_skills TEXT,
    salary_range    VARCHAR(50),
    contract_type   ENUM('CDI','CDD','Stage','Freelance','Alternance') DEFAULT 'CDI',
    posted_by       INT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by) REFERENCES users(id) ON DELETE SET NULL
);

-- ============================================================
-- TABLE: applications  (CV <-> Job Offer link)
-- ============================================================
CREATE TABLE IF NOT EXISTS applications (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    cv_id         INT NOT NULL,
    job_offer_id  INT NOT NULL,
    user_id       INT NOT NULL,
    status        ENUM('En attente','Envoyé','Entretien','Accepté','Refusé') DEFAULT 'En attente',
    applied_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes         TEXT,
    FOREIGN KEY (cv_id)        REFERENCES cvs(id)        ON DELETE CASCADE,
    FOREIGN KEY (job_offer_id) REFERENCES job_offers(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)      REFERENCES users(id)      ON DELETE CASCADE,
    UNIQUE KEY uq_application (cv_id, job_offer_id)
);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- Password = "password123" hashed with SHA-256
INSERT INTO users (username, email, password, full_name, phone, address) VALUES
('alice',   'alice@example.com',   'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Alice Martin',   '0601020304', 'Paris, France'),
('bob',     'bob@example.com',     'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Bob Dupont',     '0605060708', 'Lyon, France'),
('charlie', 'charlie@example.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Charlie Bernard', '0609101112', 'Marseille, France');

INSERT INTO cvs (user_id, title, summary, education, experience, languages, hobbies) VALUES
(1, 'CV Développeur Java Senior',
 'Développeur passionné avec 5 ans d''expérience en Java et Spring Boot.',
 'Master Informatique - Université Paris VI (2018)\nLicence Informatique - Université Paris VI (2016)',
 'Développeur Senior chez TechCorp (2020-présent)\nDéveloppeur Junior chez StartupXY (2018-2020)',
 'Français (natif), Anglais (C1), Espagnol (B1)',
 'Open source, lecture, randonnée'),
(2, 'CV Data Analyst',
 'Analyste de données avec expertise en Python et Machine Learning.',
 'Master Data Science - ENSAE (2019)',
 'Data Analyst chez DataInsight (2019-présent)',
 'Français (natif), Anglais (B2)',
 'Jeux vidéo, musique');

INSERT INTO skills (cv_id, skill_name, level) VALUES
(1, 'Java',       'Expert'),
(1, 'Spring Boot','Avancé'),
(1, 'MySQL',      'Avancé'),
(1, 'Docker',     'Intermédiaire'),
(1, 'Git',        'Expert'),
(2, 'Python',     'Expert'),
(2, 'SQL',        'Avancé'),
(2, 'TensorFlow', 'Intermédiaire'),
(2, 'Tableau',    'Avancé');

INSERT INTO job_offers (title, company, location, description, required_skills, salary_range, contract_type, posted_by) VALUES
('Développeur Java Backend',
 'Capgemini', 'Paris', 
 'Nous recherchons un développeur Java expérimenté pour rejoindre notre équipe.',
 'Java, Spring Boot, MySQL, REST API',
 '45 000 - 55 000 €/an', 'CDI', 1),
('Data Scientist Junior',
 'BNP Paribas', 'Paris',
 'Rejoignez notre équipe data pour développer des modèles de ML.',
 'Python, TensorFlow, SQL, Pandas',
 '38 000 - 45 000 €/an', 'CDI', 2),
('Stage Développement Web',
 'Startup Innovation', 'Lyon',
 'Stage de 6 mois en développement full-stack.',
 'JavaScript, React, Node.js, HTML/CSS',
 '800 €/mois', 'Stage', NULL),
('DevOps Engineer',
 'OVHcloud', 'Roubaix',
 'Gestion de l''infrastructure cloud et CI/CD.',
 'Docker, Kubernetes, Linux, Python',
 '50 000 - 65 000 €/an', 'CDI', NULL);

INSERT INTO applications (cv_id, job_offer_id, user_id, status, notes) VALUES
(1, 1, 1, 'Entretien', 'Entretien téléphonique prévu le 20 janvier'),
(2, 2, 2, 'Envoyé',    'CV envoyé via LinkedIn');

-- ============================================================
-- ROLES UPDATE (run this if you already have the database)
-- ============================================================
ALTER TABLE users ADD COLUMN IF NOT EXISTS role ENUM('ADMIN','RECRUTEUR','CANDIDAT') NOT NULL DEFAULT 'CANDIDAT';

-- Assign roles to sample users
UPDATE users SET role = 'ADMIN'     WHERE username = 'alice';
UPDATE users SET role = 'RECRUTEUR' WHERE username = 'bob';
UPDATE users SET role = 'CANDIDAT'  WHERE username = 'charlie';
