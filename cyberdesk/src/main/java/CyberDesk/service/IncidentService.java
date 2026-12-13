
package CyberDesk.service;

import java.util.List;
import java.util.Set;
import CyberDesk.model.LookupOption;
import CyberDesk.model.IncidentHistory;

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
        incident.setSeverity(incident.getSeverity().trim().toUpperCase());
        Long incidentId = incidentRepository.save(incident);
        incidentRepository.insertHistory(incidentId, null, incident.getStatusId(),
                incident.getAssignedTo(), "Initial incident registration");
        return incidentId;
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
        Incident existing = getIncidentById(id);

        incident.setIncidentId(id);
        incident.setSeverity(incident.getSeverity().trim().toUpperCase());

        boolean updated = incidentRepository.update(incident);

        if (!updated) {
            throw new IllegalStateException(
                "Unable to update incident with ID: " + id
            );
        }

        if (!existing.getStatusId().equals(incident.getStatusId())) {
            incidentRepository.insertHistory(id, existing.getStatusId(), incident.getStatusId(),
                    incident.getAssignedTo(), "Incident status changed");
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

    if (incident.getTitle() == null ||
        incident.getTitle().isBlank()) {
        throw new IllegalArgumentException(
            "Incident title is required."
        );
    }

    if (incident.getDescription() == null ||
        incident.getDescription().isBlank()) {
        throw new IllegalArgumentException(
            "Incident description is required."
        );
    }

    if (incident.getIncidentType() == null ||
        incident.getIncidentType().isBlank()) {
        throw new IllegalArgumentException(
            "Incident type is required."
        );
    }

    if (incident.getSeverity() == null ||
        !VALID_SEVERITIES.contains(
            incident.getSeverity().trim().toUpperCase()
        )) {
        throw new IllegalArgumentException(
            "Invalid severity."
        );
    }

    if (incident.getSystemId() == null ||
        !incidentRepository.existsSystem(incident.getSystemId())) {
        throw new IllegalArgumentException(
            "Selected system does not exist."
        );
    }

    if (incident.getAssignedTo() != null &&
        !incidentRepository.existsActiveUser(incident.getAssignedTo())) {
        throw new IllegalArgumentException(
            "Selected analyst does not exist or is inactive."
        );
    }

    if (incident.getStatusId() == null ||
        !incidentRepository.existsStatus(incident.getStatusId())) {
        throw new IllegalArgumentException(
            "Selected status does not exist."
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


    public List<LookupOption> getSystems() {
        return incidentRepository.findSystems();
    }

    public List<LookupOption> getActiveUsers() {
        return incidentRepository.findActiveUsers();
    }

    public List<LookupOption> getStatuses() {
        return incidentRepository.findStatuses();
    }

    public List<Incident> searchIncidents(String search, String severity, Long statusId,
                                          String incidentType, String systemSearch) {
        return incidentRepository.findFiltered(search, severity, statusId, incidentType, systemSearch);
    }

    public List<IncidentHistory> getHistory(Long incidentId) {
        validateId(incidentId);
        getIncidentById(incidentId);
        return incidentRepository.findHistory(incidentId);
    }

    
}
