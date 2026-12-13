package CyberDesk.service;

import CyberDesk.model.DashboardStats;
import CyberDesk.model.Incident;
import CyberDesk.repository.DashboardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {
    private final DashboardRepository repository;

    public DashboardService(DashboardRepository repository) {
        this.repository = repository;
    }

    public DashboardStats getStats() { return repository.getStats(); }
    public List<Incident> getRecentIncidents() { return repository.getRecentIncidents(8); }
    public List<Object[]> getSeverityDistribution() { return repository.getSeverityDistribution(); }
    public List<Object[]> getStatusDistribution() { return repository.getStatusDistribution(); }
}
