package koda.helpdesk.ticket.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import koda.helpdesk.ticket.model.Ticket;

@Repository
public class InMemoryTicketRepository implements TicketRepository {

  private final Map<Long, Ticket> store = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong(0);

  @Override
  public Ticket save(Ticket ticket) {
    if (ticket.getId() == null) {
      ticket.setId(sequence.incrementAndGet());
    }
    store.put(ticket.getId(), ticket);
    return ticket;
  }

  @Override
  public List<Ticket> findAll() {
    return new ArrayList<>(store.values());
  }

  @Override
  public Optional<Ticket> findById(Long id) {
    return Optional.ofNullable(store.get(id));
  }

  @Override
  public boolean existsById(Long id) {
    return id != null && store.containsKey(id);
  }

  @Override
  public boolean existsByCategoryId(Long categoryId) {
    return categoryId != null && store.values().stream()
        .anyMatch(t -> categoryId.equals(t.getCategoryId()));
  }

  @Override
  public void deleteById(Long id) {
    store.remove(id);
  }
}