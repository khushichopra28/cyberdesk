
package CyberDesk.controller;

import CyberDesk.model.Incident;
import CyberDesk.service.IncidentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IncidentPageController {

    private final IncidentService incidentService;

    public IncidentPageController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    // Display all incidents
    @GetMapping("/incidents")
    public String showIncidents(Model model) {

        model.addAttribute(
            "incidents",
            incidentService.getAllIncidents()
        );

        return "incidents";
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
