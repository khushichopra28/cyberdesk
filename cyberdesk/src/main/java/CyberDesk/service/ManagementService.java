package CyberDesk.service;

import CyberDesk.model.Analyst;
import CyberDesk.model.MonitoredSystem;
import CyberDesk.repository.ManagementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManagementService {
    private final ManagementRepository repository;

    public ManagementService(ManagementRepository repository) {
        this.repository = repository;
    }

    public List<MonitoredSystem> getSystems() { return repository.findSystems(); }
    public MonitoredSystem getSystem(Long id) { return repository.findSystem(id); }
    public void createSystem(MonitoredSystem system) {
        validateSystem(system);
        repository.saveSystem(system);
    }
    public void updateSystem(MonitoredSystem system) {
        validateSystem(system);
        repository.updateSystem(system);
    }
    public boolean deleteSystem(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid system ID.");
        return repository.deleteSystem(id);
    }
    public List<Analyst> getAnalysts() { return repository.findAnalysts(); }

    private void validateSystem(MonitoredSystem system) {
        if (system == null || isBlank(system.getHostname()) || isBlank(system.getIpAddress()))
            throw new IllegalArgumentException("Hostname and IP address are required.");
        if (isBlank(system.getSystemType())) throw new IllegalArgumentException("System type is required.");
        if (isBlank(system.getEnvironment())) system.setEnvironment("PRODUCTION");
    }
    private boolean isBlank(String value) { return value == null || value.isBlank(); }
}
