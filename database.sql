-- ============================================================
-- MicroBank Manager - Script de création de la base de données
-- SGBD : MySQL (compatible XAMPP)
-- ============================================================

CREATE DATABASE IF NOT EXISTS microbank_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE microbank_db;

-- Table des utilisateurs (agents / administrateurs)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF'
) ENGINE=InnoDB;

-- Table des clients
CREATE TABLE IF NOT EXISTS clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance DATE,
    telephone VARCHAR(30),
    email VARCHAR(150),
    adresse VARCHAR(255),
    numero_piece VARCHAR(50),
    piece_document_path VARCHAR(255),
    date_creation DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF'
) ENGINE=InnoDB;

-- Table des agences (bonus)
CREATE TABLE IF NOT EXISTS agences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    adresse VARCHAR(255),
    telephone VARCHAR(30)
) ENGINE=InnoDB;

-- Table des comptes (1 client -> * comptes, 1 agence -> * comptes)
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_compte VARCHAR(30) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    solde DECIMAL(18,2) NOT NULL DEFAULT 0,
    date_ouverture DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF',
    client_id BIGINT NOT NULL,
    agence_id BIGINT,
    CONSTRAINT fk_account_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_account_agence FOREIGN KEY (agence_id) REFERENCES agences(id)
) ENGINE=InnoDB;

-- Table des opérations (1 compte -> * opérations, 1 user -> * opérations)
CREATE TABLE IF NOT EXISTS operations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(30) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    montant DECIMAL(18,2) NOT NULL,
    date_operation DATETIME NOT NULL,
    description VARCHAR(255),
    account_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_operation_account FOREIGN KEY (account_id) REFERENCES accounts(id),
    CONSTRAINT fk_operation_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- ============================================================
-- Comptes de test
-- Mot de passe en clair : admin123 / agent123
-- Hash SHA-256 correspondant (voir PasswordUtil.hash) :
--   admin123 -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   agent123 -> f44d1ac9bf0c69b083380b86dbdf3b73797150e3cca4820ac399f7917e607647
-- ============================================================
INSERT INTO users (nom, prenom, login, password, role, statut) VALUES
('GAYE', 'Abdoulaye', 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', 'ACTIF'),
('DIOP', 'Awa', 'agent', 'f44d1ac9bf0c69b083380b86dbdf3b73797150e3cca4820ac399f7917e607647', 'AGENT', 'ACTIF');

-- Agence de démo (bonus)
INSERT INTO agences (nom, adresse, telephone) VALUES
('Agence Dakar Plateau', 'Avenue Léopold Sédar Senghor, Dakar', '338211122');

-- Quelques clients de démo (optionnel)
INSERT INTO clients (nom, prenom, date_naissance, telephone, email, adresse, numero_piece, date_creation, statut) VALUES
('NDIAYE', 'Fatou', '1990-05-12', '771234567', 'fatou.ndiaye@mail.com', 'Dakar, Sénégal', 'CNI001', CURDATE(), 'ACTIF'),
('FALL', 'Moussa', '1985-11-03', '769876543', 'moussa.fall@mail.com', 'Thiès, Sénégal', 'CNI002', CURDATE(), 'ACTIF');
