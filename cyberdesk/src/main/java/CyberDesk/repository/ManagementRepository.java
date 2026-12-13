package CyberDesk.repository;

import CyberDesk.model.Analyst;
import CyberDesk.model.MonitoredSystem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ManagementRepository {
    private final JdbcTemplate jdbcTemplate;

    public ManagementRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MonitoredSystem> findSystems() {
        return jdbcTemplate.query("""
            SELECT * FROM systems ORDER BY hostname
            """, (rs, rowNum) -> {
            MonitoredSystem system = new MonitoredSystem();
            system.setSystemId(rs.getLong("system_id"));
            system.setHostname(rs.getString("hostname"));
            system.setIpAddress(rs.getString("ip_address"));
            system.setSystemType(rs.getString("system_type"));
            system.setEnvironment(rs.getString("environment"));
            if (rs.getTimestamp("created_at") != null)
                system.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return system;
        });
    }

    public MonitoredSystem findSystem(Long id) {
        List<MonitoredSystem> rows = jdbcTemplate.query("SELECT * FROM systems WHERE system_id=?",
            (rs, rowNum) -> findSystemsRow(rs), id);
        return rows.stream().findFirst().orElse(null);
    }

    private MonitoredSystem findSystemsRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        MonitoredSystem system = new MonitoredSystem();
        system.setSystemId(rs.getLong("system_id"));
        system.setHostname(rs.getString("hostname"));
        system.setIpAddress(rs.getString("ip_address"));
        system.setSystemType(rs.getString("system_type"));
        system.setEnvironment(rs.getString("environment"));
        return system;
    }

    public void saveSystem(MonitoredSystem system) {
        jdbcTemplate.update("""
            INSERT INTO systems (hostname, ip_address, system_type, environment)
            VALUES (?, ?, ?, ?)
            """, system.getHostname(), system.getIpAddress(), system.getSystemType(), system.getEnvironment());
    }

    public void updateSystem(MonitoredSystem system) {
        jdbcTemplate.update("""
            UPDATE systems SET hostname=?, ip_address=?, system_type=?, environment=?
            WHERE system_id=?
            """, system.getHostname(), system.getIpAddress(), system.getSystemType(),
            system.getEnvironment(), system.getSystemId());
    }

    public boolean deleteSystem(Long id) {
        return jdbcTemplate.update("DELETE FROM systems WHERE system_id=?", id) > 0;
    }

    public List<Analyst> findAnalysts() {
        return jdbcTemplate.query("""
            SELECT u.*, COUNT(i.incident_id) AS assigned_count
            FROM users u
            LEFT JOIN incidents i ON i.assigned_to=u.user_id
            GROUP BY u.user_id, u.full_name, u.email, u.role, u.is_active, u.created_at
            ORDER BY u.full_name
            """, (rs, rowNum) -> {
            Analyst analyst = new Analyst();
            analyst.setUserId(rs.getLong("user_id"));
            analyst.setFullName(rs.getString("full_name"));
            analyst.setEmail(rs.getString("email"));
            analyst.setRole(rs.getString("role"));
            analyst.setActive(rs.getBoolean("is_active"));
            analyst.setAssignedIncidentCount(rs.getLong("assigned_count"));
            return analyst;
        });
    }
}
