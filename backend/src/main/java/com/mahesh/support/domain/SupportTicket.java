package com.mahesh.support.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "support_tickets")
public class SupportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String customerUsername;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketUrgency urgency = TicketUrgency.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.PENDING_REVIEW;

    @Column(nullable = false)
    private double aiConfidence;

    @Column(nullable = false)
    private boolean injectionFlagged;

    @Column(columnDefinition = "TEXT")
    private String handoverSummary;

    private String assignedAgent;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getId() { return id; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public TicketUrgency getUrgency() { return urgency; }
    public void setUrgency(TicketUrgency urgency) { this.urgency = urgency; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public double getAiConfidence() { return aiConfidence; }
    public void setAiConfidence(double aiConfidence) { this.aiConfidence = aiConfidence; }
    public boolean isInjectionFlagged() { return injectionFlagged; }
    public void setInjectionFlagged(boolean injectionFlagged) { this.injectionFlagged = injectionFlagged; }
    public String getHandoverSummary() { return handoverSummary; }
    public void setHandoverSummary(String handoverSummary) { this.handoverSummary = handoverSummary; }
    public String getAssignedAgent() { return assignedAgent; }
    public void setAssignedAgent(String assignedAgent) { this.assignedAgent = assignedAgent; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
