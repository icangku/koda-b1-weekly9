package koda.helpdesk.ticket.model;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
  private Long id;
  private String ticketNumber;
  private String title;
  private String description;
  private String reporterName;
  private String reporterEmail;
  private Long categoryId;
  private TicketPriority priority;
  private TicketStatus status;
  private Instant createdAt;
  private Instant updatedAt;
}
