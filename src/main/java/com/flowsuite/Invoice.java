package com.flowsuite;

import javax.persistence.*;

@Entity
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String invoiceNumber;
    private Long clientId;
    private String clientName;
    private String projectName;
    private String issueDate;
    private String dueDate;
    private Double subtotal;
    private Double taxPercent;
    private Double totalAmount;
    private String status; // UNPAID, PAID, OVERDUE

    public Invoice() {}
    public Invoice(String invoiceNumber, Long clientId, String clientName, String projectName, String issueDate, String dueDate, Double subtotal, Double taxPercent, String status) {
        this.invoiceNumber = invoiceNumber; this.clientId = clientId; this.clientName = clientName;
        this.projectName = projectName; this.issueDate = issueDate; this.dueDate = dueDate;
        this.subtotal = subtotal; this.taxPercent = taxPercent;
        this.totalAmount = Math.round(subtotal * (1.0 + taxPercent / 100.0) * 100.0) / 100.0;
        this.status = status;
    }
    public Long getId() { return id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public Long getClientId() { return clientId; }
    public String getClientName() { return clientName; }
    public String getProjectName() { return projectName; }
    public String getIssueDate() { return issueDate; }
    public String getDueDate() { return dueDate; }
    public Double getSubtotal() { return subtotal; }
    public Double getTaxPercent() { return taxPercent; }
    public Double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
