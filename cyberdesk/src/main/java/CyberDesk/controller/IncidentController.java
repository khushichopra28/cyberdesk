
package CyberDesk.controller;

import CyberDesk.model.Incident;
import CyberDesk.service.IncidentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    // 1. GET: Retrieve all incidents
    @GetMapping
    public List<Incident> getAllIncidents() {
        return incidentService.getAllIncidents();
    }

    // 2. GET: Retrieve one incident
    @GetMapping("/{id}")
    public Incident getIncidentById(@PathVariable Long id) {
        return incidentService.getIncidentById(id);
    }

    // 3. POST: Register a new incident
    @PostMapping
    public ResponseEntity<Map<String, Object>> createIncident(
            @RequestBody Incident incident) {

        Long incidentId = incidentService.createIncident(incident);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "Incident created successfully",
                "incidentId", incidentId
            )
        );
    }

    // 4. PUT: Update an existing incident
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateIncident(
            @PathVariable Long id,
            @RequestBody Incident incident) {

        incidentService.updateIncident(id, incident);

        return ResponseEntity.ok(
            Map.of("message", "Incident updated successfully")
        );
    }

    // 5. DELETE: Delete an incident
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncident(
            @PathVariable Long id) {

        incidentService.deleteIncident(id);

        return ResponseEntity.noContent().build();
    }

    // Handle invalid requests
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest().body(
            Map.of("error", exception.getMessage())
        );
    }
}
