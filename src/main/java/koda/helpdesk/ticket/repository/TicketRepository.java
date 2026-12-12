package koda.helpdesk.ticket.repository;

import java.util.List;
import java.util.Optional;

import koda.helpdesk.ticket.model.Ticket;

public interface TicketRepository {
  Ticket save(Ticket ticket);

  List<Ticket> findAll();

  Optional<Ticket> findById(Long id);

  boolean existsById(Long id);

  boolean existsByCategoryId(Long categoryId);

  void deleteById(Long id);
}