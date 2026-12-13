package CyberDesk.repository;

import CyberDesk.model.DashboardStats;
import CyberDesk.model.Incident;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class DashboardRepository {
    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardStats getStats() {
        return jdbcTemplate.queryForObject("""
            SELECT
              (SELECT COUNT(*) FROM incidents) AS total_incidents,
              (SELECT COUNT(*) FROM incidents i JOIN incident_status s ON s.status_id=i.status_id
               WHERE s.status_name='Open') AS open_incidents,
              (SELECT COUNT(*) FROM incidents WHERE severity='CRITICAL') AS critical_incidents,
              (SELECT COUNT(*) FROM incidents i JOIN incident_status s ON s.status_id=i.status_id
               WHERE s.status_name='Resolved') AS resolved_incidents
            """, (rs, rowNum) -> {
                DashboardStats stats = new DashboardStats();
                stats.setTotal(rs.getLong("total_incidents"));
                stats.setOpen(rs.getLong("open_incidents"));
                stats.setCritical(rs.getLong("critical_incidents"));
                stats.setResolved(rs.getLong("resolved_incidents"));
                return stats;
            });
    }

    public List<Incident> getRecentIncidents(int limit) {
        return jdbcTemplate.query("""
            SELECT i.*, s.hostname AS system_name, u.full_name AS assigned_name,
                   ist.status_name
            FROM incidents i
            JOIN systems s ON s.system_id=i.system_id
            LEFT JOIN users u ON u.user_id=i.assigned_to
            JOIN incident_status ist ON ist.status_id=i.status_id
            ORDER BY i.detected_at DESC
            LIMIT ?
            """, (rs, rowNum) -> mapIncident(rs), limit);
    }

    public List<Object[]> getSeverityDistribution() {
        return jdbcTemplate.query("""
            SELECT severity, COUNT(*) AS incident_count
            FROM incidents GROUP BY severity
            """, (rs, rowNum) -> new Object[]{rs.getString("severity"), rs.getLong("incident_count")});
    }

    public List<Object[]> getStatusDistribution() {
        return jdbcTemplate.query("""
            SELECT s.status_name, COUNT(i.incident_id) AS incident_count
            FROM incident_status s
            LEFT JOIN incidents i ON i.status_id=s.status_id
            GROUP BY s.status_id, s.status_name
            """, (rs, rowNum) -> new Object[]{rs.getString("status_name"), rs.getLong("incident_count")});
    }

    private Incident mapIncident(ResultSet rs) throws SQLException {
        Incident incident = new Incident();
        incident.setIncidentId(rs.getLong("incident_id"));
        incident.setTitle(rs.getString("title"));
        incident.setSeverity(rs.getString("severity"));
        incident.setStatusId(rs.getLong("status_id"));
        incident.setSystemName(rs.getString("system_name"));
        incident.setAssignedName(rs.getString("assigned_name"));
        incident.setStatusName(rs.getString("status_name"));
        if (rs.getTimestamp("detected_at") != null)
            incident.setDetectedAt(rs.getTimestamp("detected_at").toLocalDateTime());
        return incident;
    }
}
