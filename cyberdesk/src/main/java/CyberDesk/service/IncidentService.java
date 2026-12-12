
package CyberDesk.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import CyberDesk.model.Incident;
import CyberDesk.repository.IncidentRepository;

@Service
@Transactional(readOnly = true)
public class IncidentService {

    private final IncidentRepository incidentRepository;

    private static final Set<String> VALID_SEVERITIES =
            Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }


    // 1. CREATE: Register a new incident
    @Transactional
    public Long createIncident(Incident incident) {

        validateIncident(incident);

        return incidentRepository.save(incident);
    }


    // 2. READ: Retrieve all incidents
    public List<Incident> getAllIncidents() {

        return incidentRepository.findAll();
    }


    // 3. READ: Retrieve an incident by ID
    public Incident getIncidentById(Long id) {

        validateId(id);

        return incidentRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Incident not found with ID: " + id
                    )
                );
    }


    // 4. UPDATE: Modify an existing incident
    @Transactional
    public void updateIncident(Long id, Incident incident) {

        validateId(id);
        validateIncident(incident);

        // Check whether the incident exists
        getIncidentById(id);

        incident.setIncidentId(id);

        boolean updated = incidentRepository.update(incident);

        if (!updated) {
            throw new IllegalStateException(
                "Unable to update incident with ID: " + id
            );
        }
    }


    // 5. DELETE: Remove an incident
    @Transactional
    public void deleteIncident(Long id) {

        validateId(id);

        // Check whether the incident exists
        getIncidentById(id);

        boolean deleted = incidentRepository.deleteById(id);

        if (!deleted) {
            throw new IllegalStateException(
                "Unable to delete incident with ID: " + id
            );
        }
    }


    // Validate incident information
    private void validateIncident(Incident incident) {

        if (incident == null) {
            throw new IllegalArgumentException(
                "Incident details cannot be empty."
            );
        }

        if (isBlank(incident.getTitle())) {
            throw new IllegalArgumentException(
                "Incident title is required."
            );
        }

        if (isBlank(incident.getDescription())) {
            throw new IllegalArgumentException(
                "Incident description is required."
            );
        }

        if (isBlank(incident.getIncidentType())) {
            throw new IllegalArgumentException(
                "Incident type is required."
            );
        }

        if (incident.getSeverity() == null ||
            !VALID_SEVERITIES.contains(
                incident.getSeverity().trim().toUpperCase()
            )) {

            throw new IllegalArgumentException(
                "Invalid severity. Use LOW, MEDIUM, HIGH or CRITICAL."
            );
        }

        if (incident.getSystemId() == null ||
            incident.getSystemId() <= 0) {

            throw new IllegalArgumentException(
                "A valid affected system is required."
            );
        }

        if (incident.getStatusId() == null ||
            incident.getStatusId() <= 0) {

            throw new IllegalArgumentException(
                "A valid incident status is required."
            );
        }
    }


    // Validate incident ID
    private void validateId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "Invalid incident ID."
            );
        }
    }


    // Check empty strings
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
