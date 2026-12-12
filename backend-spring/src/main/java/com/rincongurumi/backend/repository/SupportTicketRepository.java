package com.rincongurumi.backend.repository;

import com.rincongurumi.backend.entity.SupportTicket;
import com.rincongurumi.backend.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    List<SupportTicket> findByStatus(TicketStatus status);

    List<SupportTicket> findByOrderId(Long orderId);

    Optional<SupportTicket> findByIdAndContactEmail(Long id, String contactEmail);
}
