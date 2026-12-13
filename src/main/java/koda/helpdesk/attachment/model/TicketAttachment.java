package koda.helpdesk.attachment.model;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketAttachment {
  private String id;
  private Long ticketId;
  private String originalFilename;
  private String storedFilename;
  private String contentType;
  private long sizeBytes;
  private Instant uploadedAt;
}
