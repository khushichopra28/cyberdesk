
package CyberDesk.controller;

import CyberDesk.service.IncidentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IncidentPageController {

    private final IncidentService incidentService;

    public IncidentPageController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping("/incidents")
    public String showIncidents(Model model) {

        model.addAttribute(
            "incidents",
            incidentService.getAllIncidents()
        );

        return "incidents";
    }
}
