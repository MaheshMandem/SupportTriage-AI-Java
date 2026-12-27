package com.mahesh.support.service;

import com.mahesh.support.api.dto.SupportDtos.*;
import com.mahesh.support.domain.SupportTicket;
import com.mahesh.support.domain.TicketMessage;
import com.mahesh.support.domain.TicketStatus;
import com.mahesh.support.repository.SupportTicketRepository;
import com.mahesh.support.repository.TicketMessageRepository;
import com.mahesh.support.security.SupportUser;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SupportTicketService {

    private final SupportTicketRepository ticketRepository;
    private final TicketMessageRepository messageRepository;
    private final TicketTriageService triageService;
    private final double escalationThreshold;

    public SupportTicketService(
            SupportTicketRepository ticketRepository,
            TicketMessageRepository messageRepository,
            TicketTriageService triageService,
            @Value("${app.support.escalation-threshold:0.72}") double escalationThreshold) {
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
        this.triageService = triageService;
        this.escalationThreshold = escalationThreshold;
    }

    @Transactional
    public TicketDetailResponse createTicket(CreateTicketRequest req, SupportUser user) {
        TriageResult triage = triageService.triage(req.subject(), req.message());

        SupportTicket ticket = new SupportTicket();
        ticket.setCustomerUsername(user.username());
        ticket.setSubject(req.subject().trim());
        ticket.setCategory(triage.category());
        ticket.setUrgency(triage.urgency());
        ticket.setAiConfidence(triage.confidence());
        ticket.setInjectionFlagged(triage.injectionDetected());
        ticket.setHandoverSummary(triage.handoverSummary());

        if (triage.injectionDetected() || triage.sensitiveActionRequested() || triage.confidence() < escalationThreshold) {
            ticket.setStatus(TicketStatus.HUMAN_ESCALATED);
        } else {
            ticket.setStatus(TicketStatus.AI_HANDLED);
        }
        ticket = ticketRepository.save(ticket);

        saveMessage(ticket, "CUSTOMER", user.displayName(), req.message().trim());
        saveMessage(ticket, "AI_BOT", "AI Support Triage", triage.suggestedReply());

        return getDetail(ticket.getId(), user);
    }

    @Transactional
    public TicketDetailResponse reply(UUID ticketId, ReplyRequest req, SupportUser user) {
        SupportTicket ticket = findAuthorized(ticketId, user);
        if ("AGENT".equals(user.role())) {
            ticket.setAssignedAgent(user.username());
            ticket.setStatus(TicketStatus.PENDING_REVIEW);
            ticket.setUpdatedAt(Instant.now());
            ticketRepository.save(ticket);
            saveMessage(ticket, "HUMAN_AGENT", user.displayName(), req.message().trim());
        } else {
            TriageResult reTriage = triageService.triage(ticket.getSubject(), req.message());
            saveMessage(ticket, "CUSTOMER", user.displayName(), req.message().trim());
            if (reTriage.injectionDetected() || reTriage.sensitiveActionRequested() || reTriage.confidence() < escalationThreshold) {
                ticket.setStatus(TicketStatus.HUMAN_ESCALATED);
                ticket.setInjectionFlagged(ticket.isInjectionFlagged() || reTriage.injectionDetected());
                ticket.setHandoverSummary(reTriage.handoverSummary());
            }
            ticket.setUpdatedAt(Instant.now());
            ticketRepository.save(ticket);
            saveMessage(ticket, "AI_BOT", "AI Support Triage", reTriage.suggestedReply());
        }
        return getDetail(ticketId, user);
    }

    @Transactional
    public TicketDetailResponse resolve(UUID ticketId, SupportUser agent) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
        ticket.setStatus(TicketStatus.RESOLVED);
        ticket.setAssignedAgent(agent.username());
        ticket.setUpdatedAt(Instant.now());
        ticketRepository.save(ticket);
        return getDetail(ticketId, agent);
    }

    @Transactional(readOnly = true)
    public List<TicketSummary> listTickets(SupportUser user) {
        List<SupportTicket> list = "AGENT".equals(user.role())
                ? ticketRepository.findAllByOrderByUpdatedAtDesc()
                : ticketRepository.findByCustomerUsernameOrderByUpdatedAtDesc(user.username());
        return list.stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public TicketDetailResponse getDetail(UUID ticketId, SupportUser user) {
        SupportTicket ticket = findAuthorized(ticketId, user);
        List<TicketMessageDto> messages = messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(m -> new TicketMessageDto(m.getId(), m.getSenderRole(), m.getSenderName(), m.getContent(), m.getCreatedAt()))
                .toList();
        return new TicketDetailResponse(toSummary(ticket), messages);
    }

    private SupportTicket findAuthorized(UUID ticketId, SupportUser user) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
        if (!"AGENT".equals(user.role()) && !ticket.getCustomerUsername().equals(user.username())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return ticket;
    }

    private void saveMessage(SupportTicket ticket, String role, String senderName, String content) {
        TicketMessage msg = new TicketMessage();
        msg.setTicket(ticket);
        msg.setSenderRole(role);
        msg.setSenderName(senderName);
        msg.setContent(content);
        messageRepository.save(msg);
    }

    private TicketSummary toSummary(SupportTicket t) {
        return new TicketSummary(
                t.getId(), t.getCustomerUsername(), t.getSubject(), t.getCategory(),
                t.getUrgency(), t.getStatus(), t.getAiConfidence(), t.isInjectionFlagged(),
                t.getHandoverSummary(), t.getAssignedAgent(), t.getUpdatedAt()
        );
    }
}
