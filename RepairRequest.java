package com.library.repair;

import java.time.LocalDate;

// Stores details of a repair request for a damaged book
public class RepairRequest {

    private int requestId;
    private String accessionId;
    private String severity;       // MINOR, MODERATE, SEVERE, CRITICAL
    private String priority;       // LOW, MEDIUM, HIGH, URGENT
    private double estimatedCost;
    private String status;         // INSPECTION, REPAIR_APPROVED, UNDER_REPAIR, RETURNED_TO_SHELF
    private LocalDate requestDate;
    private LocalDate completionDate;

    // Used when creating a new request (database assigns requestId later)
    public RepairRequest(String accessionId, String severity, String priority,
                         double estimatedCost, String status, LocalDate requestDate) {
        this.accessionId = accessionId;
        this.severity = severity;
        this.priority = priority;
        this.estimatedCost = estimatedCost;
        this.status = status;
        this.requestDate = requestDate;
        this.completionDate = null;
    }

    // Used when loading an existing request from the database
    public RepairRequest(int requestId, String accessionId, String severity, String priority,
                         double estimatedCost, String status, LocalDate requestDate, LocalDate completionDate) {
        this.requestId = requestId;
        this.accessionId = accessionId;
        this.severity = severity;
        this.priority = priority;
        this.estimatedCost = estimatedCost;
        this.status = status;
        this.requestDate = requestDate;
        this.completionDate = completionDate;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public String getAccessionId() {
        return accessionId;
    }

    public void setAccessionId(String accessionId) {
        this.accessionId = accessionId;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    @Override
    public String toString() {
        return "Request #" + requestId + " | Book: " + accessionId
                + " | Priority: " + priority + " | Severity: " + severity
                + " | Cost: Rs." + String.format("%.2f", estimatedCost)
                + " | Status: " + status;
    }
}
