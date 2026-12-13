
package CyberDesk.controller;

import CyberDesk.model.Incident;
import CyberDesk.service.IncidentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class IncidentPageController {

    private final IncidentService incidentService;

    public IncidentPageController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    // Display all incidents
    @GetMapping("/incidents")
    public String showIncidents(
            @RequestParam(required=false) String search,
            @RequestParam(required=false) String severity,
            @RequestParam(required=false) Long statusId,
            @RequestParam(required=false) String incidentType,
            @RequestParam(required=false) String systemSearch,
            Model model) {

        model.addAttribute("incidents", incidentService.searchIncidents(
            search, severity, statusId, incidentType, systemSearch));
        model.addAttribute("statuses", incidentService.getStatuses());
        model.addAttribute("filters", java.util.Map.of(
            "search", search == null ? "" : search,
            "severity", severity == null ? "" : severity,
            "statusId", statusId == null ? "" : statusId.toString(),
            "incidentType", incidentType == null ? "" : incidentType,
            "systemSearch", systemSearch == null ? "" : systemSearch));

        return "incidents";
    }

    @GetMapping("/incidents/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("incident", incidentService.getIncidentById(id));
        addFormOptions(model);
        return "incident-edit";
    }

    @PostMapping("/incidents/{id}/edit")
    public String updateIncident(@PathVariable Long id,
            @ModelAttribute("incident") Incident incident,
            Model model, RedirectAttributes redirectAttributes) {
        try {
            incidentService.updateIncident(id, incident);
            redirectAttributes.addFlashAttribute("successMessage",
                "Incident #" + id + " updated successfully.");
            return "redirect:/incidents";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            addFormOptions(model);
            return "incident-edit";
        }
    }

    @PostMapping("/incidents/{id}/delete")
    public String deleteIncident(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            incidentService.deleteIncident(id);
            redirectAttributes.addFlashAttribute("successMessage",
                "Incident #" + id + " deleted successfully.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/incidents";
    }

    @GetMapping("/incidents/{id}/history")
    public String incidentHistory(@PathVariable Long id, Model model) {
        model.addAttribute("incident", incidentService.getIncidentById(id));
        model.addAttribute("history", incidentService.getHistory(id));
        return "incident-history";
    }

    // Open registration form
    @GetMapping("/incidents/new")
    public String showCreateForm(Model model) {

        model.addAttribute("incident", new Incident());
        addFormOptions(model);

        return "incident-form";
    }

    // Save a new incident
    @PostMapping("/incidents")
    public String createIncident(
            @ModelAttribute("incident") Incident incident,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Long incidentId = incidentService.createIncident(incident);

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Incident #" + incidentId + " registered successfully."
            );

            return "redirect:/incidents";

        } catch (IllegalArgumentException exception) {

            model.addAttribute("errorMessage", exception.getMessage());
            addFormOptions(model);

            return "incident-form";
        }
    }

    // Populate dropdown options from MySQL
    private void addFormOptions(Model model) {

        model.addAttribute("systems", incidentService.getSystems());

        model.addAttribute(
            "analysts",
            incidentService.getActiveUsers()
        );

        model.addAttribute(
            "statuses",
            incidentService.getStatuses()
        );
    }
}
