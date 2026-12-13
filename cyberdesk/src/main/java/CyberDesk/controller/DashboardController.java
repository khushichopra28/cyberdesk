
package CyberDesk.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import CyberDesk.service.DashboardService;

@Controller
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("recentIncidents", dashboardService.getRecentIncidents());
        model.addAttribute("severityDistribution", dashboardService.getSeverityDistribution());
        model.addAttribute("statusDistribution", dashboardService.getStatusDistribution());
        return "dashboard";
    }
}
