package koda.helpdesk.attachment.dto;

import java.time.Instant;

import koda.helpdesk.attachment.model.TicketAttachment;

public record AttachmentResponse(
    String id,
    Long ticketId,
    String originalFilename,
    String contentType,
    long sizeBytes,
    Instant uploadedAt) {
  public static AttachmentResponse from(TicketAttachment attachment) {
    return new AttachmentResponse(
        attachment.getId(),
        attachment.getTicketId(),
        attachment.getOriginalFilename(),
        attachment.getContentType(),
        attachment.getSizeBytes(),
        attachment.getUploadedAt());
  }
}
