package com.flowsuite;

import javax.persistence.*;

@Entity
public class TimeLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long projectId;
    private String projectName;
    private String memberName;
    private String workDate;
    private Double hours;
    private Double rate;
    private String note;
    private boolean billed;

    public TimeLog() {}
    public TimeLog(Long projectId, String projectName, String memberName, String workDate, Double hours, Double rate, String note, boolean billed) {
        this.projectId = projectId; this.projectName = projectName; this.memberName = memberName;
        this.workDate = workDate; this.hours = hours; this.rate = rate; this.note = note; this.billed = billed;
    }
    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getWorkDate() { return workDate; }
    public void setWorkDate(String workDate) { this.workDate = workDate; }
    public Double getHours() { return hours; }
    public void setHours(Double hours) { this.hours = hours; }
    public Double getRate() { return rate; }
    public void setRate(Double rate) { this.rate = rate; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public boolean isBilled() { return billed; }
    public void setBilled(boolean billed) { this.billed = billed; }
    public Double getAmount() { return (hours != null && rate != null) ? Math.round(hours * rate * 100.0) / 100.0 : 0.0; }
}
