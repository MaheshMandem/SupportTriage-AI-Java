package com.mahesh.support.api;

import com.mahesh.support.api.dto.SupportDtos.*;
import com.mahesh.support.security.SupportUser;
import com.mahesh.support.service.SupportTicketService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TicketController {

    private final SupportTicketService ticketService;

    public TicketController(SupportTicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDetailResponse create(
            @Valid @RequestBody CreateTicketRequest req,
            @AuthenticationPrincipal SupportUser user) {
        return ticketService.createTicket(req, user);
    }

    @GetMapping("/tickets")
    public List<TicketSummary> list(@AuthenticationPrincipal SupportUser user) {
        return ticketService.listTickets(user);
    }

    @GetMapping("/tickets/{id}")
    public TicketDetailResponse detail(
            @PathVariable UUID id,
            @AuthenticationPrincipal SupportUser user) {
        return ticketService.getDetail(id, user);
    }

    @PostMapping("/tickets/{id}/reply")
    public TicketDetailResponse reply(
            @PathVariable UUID id,
            @Valid @RequestBody ReplyRequest req,
            @AuthenticationPrincipal SupportUser user) {
        return ticketService.reply(id, req, user);
    }

    @PostMapping("/agent/tickets/{id}/resolve")
    public TicketDetailResponse resolve(
            @PathVariable UUID id,
            @AuthenticationPrincipal SupportUser agent) {
        return ticketService.resolve(id, agent);
    }
}
