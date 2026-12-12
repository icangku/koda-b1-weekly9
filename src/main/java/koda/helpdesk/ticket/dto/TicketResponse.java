package koda.helpdesk.ticket.dto;

import java.time.Instant;

import koda.helpdesk.ticket.model.Ticket;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;

public record TicketResponse(
    Long id,
    String ticketNumber,
    String title,
    String description,
    String reporterName,
    String reporterEmail,
    Long categoryId,
    String categoryName,
    TicketPriority priority,
    TicketStatus status,
    Instant createdAt,
    Instant updatedAt) {
  public static TicketResponse from(Ticket ticket, String categoryName) {
    return new TicketResponse(
        ticket.getId(),
        ticket.getTicketNumber(),
        ticket.getTitle(),
        ticket.getDescription(),
        ticket.getReporterName(),
        ticket.getReporterEmail(),
        ticket.getCategoryId(),
        categoryName,
        ticket.getPriority(),
        ticket.getStatus(),
        ticket.getCreatedAt(),
        ticket.getUpdatedAt());
  }
}