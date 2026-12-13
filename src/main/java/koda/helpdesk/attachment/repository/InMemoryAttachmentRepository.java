package koda.helpdesk.attachment.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import koda.helpdesk.attachment.model.TicketAttachment;

@Repository
public class InMemoryAttachmentRepository implements AttachmentRepository {
  private final Map<String, TicketAttachment> store = new ConcurrentHashMap<>();

  @Override
  public void deleteById(String id) {
    store.remove(id);
  }

  @Override
  public Optional<TicketAttachment> findById(String id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public List<TicketAttachment> findByTicketId(Long ticketId) {
    return store.values().stream()
        .filter(a -> ticketId.equals(a.getTicketId()))
        .sorted(Comparator.comparing(TicketAttachment::getUploadedAt))
        .toList();
  }

  @Override
  public TicketAttachment save(TicketAttachment attachment) {
    store.put(attachment.getId(), attachment);
    return attachment;
  }
}
