
package CyberDesk.repository;

import CyberDesk.model.Incident;
import CyberDesk.model.LookupOption;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import java.util.List;
import java.util.Optional;

@Repository
public class IncidentRepository {

    private final JdbcTemplate jdbcTemplate;

    public IncidentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 1. INSERT: Save a new incident
    public Long save(Incident incident) {

        String sql = """
            INSERT INTO incidents
            (title, description, incident_type, severity,
             system_id, assigned_to, status_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, incident.getTitle());
            ps.setString(2, incident.getDescription());
            ps.setString(3, incident.getIncidentType());
            ps.setString(4, incident.getSeverity());
            ps.setLong(5, incident.getSystemId());

            if (incident.getAssignedTo() == null) {
                ps.setNull(6, Types.BIGINT);
            } else {
                ps.setLong(6, incident.getAssignedTo());
            }

            ps.setLong(7, incident.getStatusId());

            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException(
                "Incident was saved but no ID was returned."
            );
        }

        return generatedId.longValue();
    }


    // 2. SELECT: Retrieve all incidents
    public List<Incident> findAll() {

        String sql = """
            SELECT *
            FROM incidents
            ORDER BY detected_at DESC
            """;

        return jdbcTemplate.query(sql, this::mapRow);
    }


    // 3. SELECT: Retrieve one incident by ID
    public Optional<Incident> findById(Long id) {

        String sql = """
            SELECT *
            FROM incidents
            WHERE incident_id = ?
            """;

        List<Incident> results = jdbcTemplate.query(
            sql,
            this::mapRow,
            id
        );

        return results.stream().findFirst();
    }


    // 4. UPDATE: Modify an existing incident
    public boolean update(Incident incident) {

        String sql = """
            UPDATE incidents
            SET title = ?,
                description = ?,
                incident_type = ?,
                severity = ?,
                system_id = ?,
                assigned_to = ?,
                status_id = ?
            WHERE incident_id = ?
            """;

        int rowsAffected = jdbcTemplate.update(
            sql,
            incident.getTitle(),
            incident.getDescription(),
            incident.getIncidentType(),
            incident.getSeverity(),
            incident.getSystemId(),
            incident.getAssignedTo(),
            incident.getStatusId(),
            incident.getIncidentId()
        );

        return rowsAffected > 0;
    }


    // 5. DELETE: Remove an incident
    public boolean deleteById(Long id) {

        String sql = """
            DELETE FROM incidents
            WHERE incident_id = ?
            """;

        int rowsAffected = jdbcTemplate.update(sql, id);

        return rowsAffected > 0;
    }


    // Convert MySQL result into a Java Incident object
    private Incident mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Incident incident = new Incident();

        incident.setIncidentId(rs.getLong("incident_id"));
        incident.setTitle(rs.getString("title"));
        incident.setDescription(rs.getString("description"));
        incident.setIncidentType(rs.getString("incident_type"));
        incident.setSeverity(rs.getString("severity"));

        incident.setSystemId(rs.getLong("system_id"));

        long assignedTo = rs.getLong("assigned_to");

        if (rs.wasNull()) {
            incident.setAssignedTo(null);
        } else {
            incident.setAssignedTo(assignedTo);
        }

        incident.setStatusId(rs.getLong("status_id"));

        if (rs.getTimestamp("detected_at") != null) {
            incident.setDetectedAt(
                rs.getTimestamp("detected_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("created_at") != null) {
            incident.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            incident.setUpdatedAt(
                rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return incident;
    }


    // Retrieve monitored systems
    public List<LookupOption> findSystems() {

        String sql = """
            SELECT system_id, hostname
            FROM systems
            ORDER BY hostname
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new LookupOption(
                rs.getLong("system_id"),
                rs.getString("hostname")
            )
        );
    }

    // Retrieve active analysts
    public List<LookupOption> findActiveUsers() {

        String sql = """
            SELECT user_id, full_name
            FROM users
            WHERE is_active = TRUE
            ORDER BY full_name
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new LookupOption(
                rs.getLong("user_id"),
                rs.getString("full_name")
            )
        );
    }

    // Retrieve incident statuses
    public List<LookupOption> findStatuses() {

        String sql = """
            SELECT status_id, status_name
            FROM incident_status
            ORDER BY status_id
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new LookupOption(
                rs.getLong("status_id"),
                rs.getString("status_name")
            )
        );
    }

    // Validate system selection
    public boolean existsSystem(Long id) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM systems WHERE system_id = ?",
            Integer.class,
            id
        );

        return count != null && count > 0;
    }

    // Validate analyst selection
    public boolean existsActiveUser(Long id) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE user_id = ? AND is_active = TRUE",
            Integer.class,
            id
        );

        return count != null && count > 0;
    }

    // Validate status selection
    public boolean existsStatus(Long id) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM incident_status WHERE status_id = ?",
            Integer.class,
            id
        );

        return count != null && count > 0;
    }

    
}
