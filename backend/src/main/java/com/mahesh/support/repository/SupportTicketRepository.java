package com.mahesh.support.repository;

import com.mahesh.support.domain.SupportTicket;
import com.mahesh.support.domain.TicketStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    List<SupportTicket> findByCustomerUsernameOrderByUpdatedAtDesc(String customerUsername);
    List<SupportTicket> findAllByOrderByUpdatedAtDesc();
    List<SupportTicket> findByStatusOrderByUpdatedAtDesc(TicketStatus status);
}
