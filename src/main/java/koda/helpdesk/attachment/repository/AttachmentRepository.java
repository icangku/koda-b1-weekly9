package koda.helpdesk.attachment.repository;

import java.util.List;
import java.util.Optional;

import koda.helpdesk.attachment.model.TicketAttachment;

public interface AttachmentRepository {
  TicketAttachment save(TicketAttachment attachment);

  Optional<TicketAttachment> findById(String id);

  List<TicketAttachment> findByTicketId(Long ticketId);

  void deleteById(String id);
}
