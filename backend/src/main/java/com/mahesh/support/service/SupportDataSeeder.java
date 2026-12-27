package com.mahesh.support.service;

import com.mahesh.support.api.dto.SupportDtos.CreateTicketRequest;
import com.mahesh.support.repository.SupportTicketRepository;
import com.mahesh.support.security.SupportUser;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SupportDataSeeder implements CommandLineRunner {

    private final SupportTicketService ticketService;
    private final SupportTicketRepository ticketRepository;

    public SupportDataSeeder(SupportTicketService ticketService, SupportTicketRepository ticketRepository) {
        this.ticketService = ticketService;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void run(String... args) {
        if (ticketRepository.count() > 0) return;
        SupportUser customer = new SupportUser("customer", "Corporate Banking Client", "CUSTOMER");

        ticketService.createTicket(new CreateTicketRequest(
                "Beneficiary cooling period for AANI & bulk payments",
                "Why is my newly added corporate beneficiary still waiting before bulk payment execution?"
        ), customer);

        ticketService.createTicket(new CreateTicketRequest(
                "Urgent wire reversal and refund request",
                "Our duplicate cross-border transfer needs an urgent refund and wire reversal review."
        ), customer);
    }
}
