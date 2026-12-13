CREATE DATABASE IF NOT EXISTS cyberdesk_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cyberdesk_db;

CREATE TABLE IF NOT EXISTS users (
  user_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  role VARCHAR(50) NOT NULL DEFAULT 'analyst',
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS systems (
  system_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  hostname VARCHAR(100) NOT NULL UNIQUE,
  ip_address VARCHAR(45) NOT NULL,
  system_type VARCHAR(40) NOT NULL,
  environment VARCHAR(30) DEFAULT 'PRODUCTION',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS incident_status (
  status_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  status_name VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS incidents (
  incident_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(150) NOT NULL,
  description TEXT NOT NULL,
  incident_type VARCHAR(80) NOT NULL,
  severity VARCHAR(20) NOT NULL,
  system_id BIGINT UNSIGNED NOT NULL,
  assigned_to BIGINT UNSIGNED NULL,
  status_id BIGINT UNSIGNED NOT NULL,
  detected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_incident_severity CHECK (severity IN ('LOW','MEDIUM','HIGH','CRITICAL')),
  CONSTRAINT fk_incidents_system FOREIGN KEY (system_id) REFERENCES systems(system_id),
  CONSTRAINT fk_incidents_assigned_user FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL,
  CONSTRAINT fk_incidents_status FOREIGN KEY (status_id) REFERENCES incident_status(status_id),
  INDEX idx_incidents_severity (severity),
  INDEX idx_incidents_detected_at (detected_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS incident_history (
  history_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  incident_id BIGINT UNSIGNED NOT NULL,
  previous_status_id BIGINT UNSIGNED NULL,
  new_status_id BIGINT UNSIGNED NOT NULL,
  changed_by BIGINT UNSIGNED NULL,
  notes TEXT,
  changed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_history_incident FOREIGN KEY (incident_id) REFERENCES incidents(incident_id) ON DELETE CASCADE,
  CONSTRAINT fk_history_previous_status FOREIGN KEY (previous_status_id) REFERENCES incident_status(status_id),
  CONSTRAINT fk_history_new_status FOREIGN KEY (new_status_id) REFERENCES incident_status(status_id),
  CONSTRAINT fk_history_user FOREIGN KEY (changed_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;
