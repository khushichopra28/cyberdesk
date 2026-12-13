package CyberDesk.controller;

import CyberDesk.model.MonitoredSystem;
import CyberDesk.service.ManagementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ManagementController {
    private final ManagementService managementService;

    public ManagementController(ManagementService managementService) {
        this.managementService = managementService;
    }

    @GetMapping("/systems")
    public String systems(Model model) {
        model.addAttribute("systems", managementService.getSystems());
        return "systems";
    }

    @GetMapping("/systems/new")
    public String newSystem(Model model) {
        model.addAttribute("system", new MonitoredSystem());
        return "system-form";
    }

    @PostMapping("/systems")
    public String createSystem(@ModelAttribute("system") MonitoredSystem system,
                               Model model, RedirectAttributes redirectAttributes) {
        try {
            managementService.createSystem(system);
            redirectAttributes.addFlashAttribute("successMessage", "System registered successfully.");
            return "redirect:/systems";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "system-form";
        }
    }

    @GetMapping("/systems/{id}/edit")
    public String editSystem(@PathVariable Long id, Model model) {
        MonitoredSystem system = managementService.getSystem(id);
        if (system == null) throw new IllegalArgumentException("System not found.");
        model.addAttribute("system", system);
        return "system-form";
    }

    @PostMapping("/systems/{id}/edit")
    public String updateSystem(@PathVariable Long id,
                               @ModelAttribute("system") MonitoredSystem system,
                               RedirectAttributes redirectAttributes) {
        system.setSystemId(id);
        managementService.updateSystem(system);
        redirectAttributes.addFlashAttribute("successMessage", "System updated successfully.");
        return "redirect:/systems";
    }

    @PostMapping("/systems/{id}/delete")
    public String deleteSystem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            managementService.deleteSystem(id);
            redirectAttributes.addFlashAttribute("successMessage", "System deleted successfully.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("errorMessage",
                "System cannot be deleted while incidents reference it.");
        }
        return "redirect:/systems";
    }

    @GetMapping("/analysts")
    public String analysts(Model model) {
        model.addAttribute("analysts", managementService.getAnalysts());
        return "analysts";
    }
}
