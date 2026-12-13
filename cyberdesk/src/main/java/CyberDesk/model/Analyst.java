package CyberDesk.model;

public class Analyst {
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private Boolean active;
    private Long assignedIncidentCount;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public Long getAssignedIncidentCount() { return assignedIncidentCount; }
    public void setAssignedIncidentCount(Long assignedIncidentCount) { this.assignedIncidentCount = assignedIncidentCount; }
}
