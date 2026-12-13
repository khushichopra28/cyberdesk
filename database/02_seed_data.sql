USE cyberdesk_db;

INSERT IGNORE INTO incident_status (status_name) VALUES ('Open'), ('Investigating'), ('Resolved');
INSERT IGNORE INTO users (full_name, email, role) VALUES
('Alex Morgan', 'alex.morgan@example.com', 'admin'),
('Sam Patel', 'sam.patel@example.com', 'analyst'),
('Priya Nair', 'priya.nair@example.com', 'analyst');
INSERT IGNORE INTO systems (hostname, ip_address, system_type, environment) VALUES
('FINANCE-PC-01', '192.168.1.10', 'DESKTOP', 'PRODUCTION'),
('WEB-SERVER-01', '192.168.1.20', 'SERVER', 'PRODUCTION'),
('DB-SERVER-01', '192.168.1.30', 'SERVER', 'PRODUCTION');
