package com.flowsuite;

import javax.persistence.*;

@Entity
public class TaskItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long projectId;
    private String projectName;
    private String title;
    private String assignee;
    private String priority; // LOW, MEDIUM, HIGH
    private String status; // TODO, IN_PROGRESS, DONE

    public TaskItem() {}
    public TaskItem(Long projectId, String projectName, String title, String assignee, String priority, String status) {
        this.projectId = projectId; this.projectName = projectName; this.title = title;
        this.assignee = assignee; this.priority = priority; this.status = status;
    }
    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAssignee() { return assignee; }
    public void setAssignee(String assignee) { this.assignee = assignee; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
