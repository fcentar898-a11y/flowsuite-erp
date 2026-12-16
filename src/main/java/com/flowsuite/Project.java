package com.flowsuite;

import javax.persistence.*;

@Entity
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Long clientId;
    private String clientName;
    private String status; // ACTIVE, ON_HOLD, COMPLETED
    private Double budget;
    private Double hourlyRate;
    private String deadline;
    private String description;

    public Project() {}
    public Project(String name, Long clientId, String clientName, String status, Double budget, Double hourlyRate, String deadline, String description) {
        this.name = name; this.clientId = clientId; this.clientName = clientName; this.status = status;
        this.budget = budget; this.hourlyRate = hourlyRate; this.deadline = deadline; this.description = description;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getBudget() { return budget; }
    public void setBudget(Double budget) { this.budget = budget; }
    public Double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(Double hourlyRate) { this.hourlyRate = hourlyRate; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
