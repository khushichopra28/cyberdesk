USE cyberdesk_db;

SHOW TABLES;
DESCRIBE users;
DESCRIBE systems;
DESCRIBE incident_status;
DESCRIBE incidents;
DESCRIBE incident_history;

SELECT COUNT(*) AS total_incidents FROM incidents;
SELECT severity, COUNT(*) AS incident_count
FROM incidents GROUP BY severity;
SELECT ist.status_name, COUNT(i.incident_id) AS incident_count
FROM incident_status ist LEFT JOIN incidents i ON i.status_id=ist.status_id
GROUP BY ist.status_id, ist.status_name;
SELECT i.incident_id, i.title, s.hostname, u.full_name, i.severity, ist.status_name
FROM incidents i
JOIN systems s ON s.system_id=i.system_id
LEFT JOIN users u ON u.user_id=i.assigned_to
JOIN incident_status ist ON ist.status_id=i.status_id;
