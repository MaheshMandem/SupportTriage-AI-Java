package com.mahesh.support.api.dto;

import com.mahesh.support.domain.TicketStatus;
import com.mahesh.support.domain.TicketUrgency;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SupportDtos {
    private SupportDtos() {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    public record AuthResponse(
            String token,
            String username,
            String displayName,
            String role
    ) {}

    public record CreateTicketRequest(
            @NotBlank String subject,
            @NotBlank String message
    ) {}

    public record ReplyRequest(@NotBlank String message) {}

    public record TriageResult(
            String category,
            TicketUrgency urgency,
            double confidence,
            boolean injectionDetected,
            boolean sensitiveActionRequested,
            String suggestedReply,
            String handoverSummary
    ) {}

    public record TicketSummary(
            UUID id,
            String customerUsername,
            String subject,
            String category,
            TicketUrgency urgency,
            TicketStatus status,
            double aiConfidence,
            boolean injectionFlagged,
            String handoverSummary,
            String assignedAgent,
            Instant updatedAt
    ) {}

    public record TicketMessageDto(
            UUID id,
            String senderRole,
            String senderName,
            String content,
            Instant createdAt
    ) {}

    public record TicketDetailResponse(
            TicketSummary ticket,
            List<TicketMessageDto> messages
    ) {}
}
