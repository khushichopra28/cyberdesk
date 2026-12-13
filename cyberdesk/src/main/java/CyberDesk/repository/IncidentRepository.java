
package CyberDesk.repository;

import CyberDesk.model.Incident;
import CyberDesk.model.LookupOption;
import CyberDesk.model.IncidentHistory;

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
import java.util.ArrayList;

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
                 system_id, assigned_to, status_id, detected_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))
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
            if (incident.getDetectedAt() == null) {
                ps.setNull(8, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(8, java.sql.Timestamp.valueOf(incident.getDetectedAt()));
            }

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
        return findFiltered(null, null, null, null, null);
    }

    public List<Incident> findFiltered(String search, String severity, Long statusId, String incidentType, String systemSearch) {
        StringBuilder sql = new StringBuilder("""
            SELECT i.*, s.hostname AS system_name, u.full_name AS assigned_name,
                   ist.status_name
            FROM incidents i
            JOIN systems s ON s.system_id = i.system_id
            LEFT JOIN users u ON u.user_id = i.assigned_to
            JOIN incident_status ist ON ist.status_id = i.status_id
            WHERE 1=1
            """);
        List<Object> args = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND i.title LIKE ?");
            args.add("%" + search.trim() + "%");
        }
        if (severity != null && !severity.isBlank()) {
            sql.append(" AND i.severity = ?");
            args.add(severity.trim().toUpperCase());
        }
        if (statusId != null) {
            sql.append(" AND i.status_id = ?");
            args.add(statusId);
        }
        if (incidentType != null && !incidentType.isBlank()) {
            sql.append(" AND i.incident_type LIKE ?");
            args.add("%" + incidentType.trim() + "%");
        }
        if (systemSearch != null && !systemSearch.isBlank()) {
            sql.append(" AND s.hostname LIKE ?");
            args.add("%" + systemSearch.trim() + "%");
        }
        sql.append(" ORDER BY i.detected_at DESC");

        return jdbcTemplate.query(sql.toString(), this::mapRow, args.toArray());
    }


    // 3. SELECT: Retrieve one incident by ID
    public Optional<Incident> findById(Long id) {

        String sql = """
            SELECT i.*, s.hostname AS system_name, u.full_name AS assigned_name,
                   ist.status_name
            FROM incidents i
            JOIN systems s ON s.system_id = i.system_id
            LEFT JOIN users u ON u.user_id = i.assigned_to
            JOIN incident_status ist ON ist.status_id = i.status_id
            WHERE i.incident_id = ?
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
                status_id = ?,
                detected_at = COALESCE(?, detected_at)
            WHERE incident_id = ?
            """;

        int rowsAffected = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, incident.getTitle());
            ps.setString(2, incident.getDescription());
            ps.setString(3, incident.getIncidentType());
            ps.setString(4, incident.getSeverity());
            ps.setLong(5, incident.getSystemId());
            if (incident.getAssignedTo() == null) ps.setNull(6, Types.BIGINT);
            else ps.setLong(6, incident.getAssignedTo());
            ps.setLong(7, incident.getStatusId());
            if (incident.getDetectedAt() == null) ps.setNull(8, Types.TIMESTAMP);
            else ps.setTimestamp(8, java.sql.Timestamp.valueOf(incident.getDetectedAt()));
            ps.setLong(9, incident.getIncidentId());
            return ps;
        });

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

    public void insertHistory(Long incidentId, Long previousStatusId, Long newStatusId,
                              Long changedBy, String notes) {
        jdbcTemplate.update("""
            INSERT INTO incident_history
            (incident_id, previous_status_id, new_status_id, changed_by, notes)
            VALUES (?, ?, ?, ?, ?)
            """, incidentId, previousStatusId, newStatusId,
            changedBy, notes == null || notes.isBlank() ? "Status updated" : notes);
    }

    public Long getStatusId(Long incidentId) {
        return jdbcTemplate.queryForObject(
            "SELECT status_id FROM incidents WHERE incident_id = ?", Long.class, incidentId);
    }

    public List<IncidentHistory> findHistory(Long incidentId) {
        String sql = """
            SELECT h.history_id, h.incident_id,
                   ps.status_name AS previous_status,
                   ns.status_name AS new_status,
                   u.full_name AS changed_by, h.notes, h.changed_at
            FROM incident_history h
            JOIN incident_status ns ON ns.status_id = h.new_status_id
            LEFT JOIN incident_status ps ON ps.status_id = h.previous_status_id
            LEFT JOIN users u ON u.user_id = h.changed_by
            WHERE h.incident_id = ?
            ORDER BY h.changed_at DESC
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            IncidentHistory history = new IncidentHistory();
            history.setHistoryId(rs.getLong("history_id"));
            history.setIncidentId(rs.getLong("incident_id"));
            history.setPreviousStatus(rs.getString("previous_status"));
            history.setNewStatus(rs.getString("new_status"));
            history.setChangedBy(rs.getString("changed_by"));
            history.setNotes(rs.getString("notes"));
            if (rs.getTimestamp("changed_at") != null) {
                history.setChangedAt(rs.getTimestamp("changed_at").toLocalDateTime());
            }
            return history;
        }, incidentId);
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
        incident.setSystemName(rs.getString("system_name"));
        incident.setAssignedName(rs.getString("assigned_name"));
        incident.setStatusName(rs.getString("status_name"));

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
