package koda.helpdesk.ticket.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import koda.helpdesk.category.model.Category;
import koda.helpdesk.category.repository.CategoryRepository;
import koda.helpdesk.config.TicketProperties;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.ticket.dto.CreateTicketRequest;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketPageResponse;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.dto.UpdateTicketRequest;
import koda.helpdesk.ticket.model.Ticket;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.repository.TicketRepository;

@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

  @Mock
  private TicketRepository ticketRepository;

  @Mock
  private CategoryRepository categoryRepository;

  private TicketServiceImpl ticketService;

  @BeforeEach
  void setUp() {
    TicketProperties props = new TicketProperties("TKT", 10, 50);
    ticketService = new TicketServiceImpl(ticketRepository, categoryRepository, props);
  }

  @Test
  void create_validRequest_returnsOpenTicketWithUniqueNumber() {
    Category cat = Category.builder().id(1L).name("IT & Network").build();
    when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
    when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> {
      Ticket t = inv.getArgument(0);
      t.setId(100L);
      return t;
    });

    CreateTicketRequest req = new CreateTicketRequest(
        "VPN tidak bisa connect",
        "Error timeout saat mencoba konek ke VPN kantor",
        "Budi Santoso",
        "budi@example.com",
        1L,
        TicketPriority.HIGH);

    TicketResponse response = ticketService.create(req);

    assertEquals(100L, response.id());
    assertTrue(response.ticketNumber().startsWith("TKT-"));
    assertEquals(TicketStatus.OPEN, response.status());
    assertEquals(TicketPriority.HIGH, response.priority());
    assertEquals("IT & Network", response.categoryName());
    verify(ticketRepository).save(any(Ticket.class));
  }

  @Test
  void create_unknownCategory_throwsBusinessRuleException() {
    when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

    CreateTicketRequest req = new CreateTicketRequest(
        "Judul valid tiket",
        "Deskripsi valid minimal sepuluh karakter",
        "Sinta",
        "sinta@example.com",
        99L,
        TicketPriority.MEDIUM);

    BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> ticketService.create(req));
    assertEquals("INVALID_CATEGORY", ex.getCode());
    verify(ticketRepository, never()).save(any());
  }

  @Test
  void update_alreadyClosedTicket_throwsBusinessRuleException() {
    Ticket closedTicket = Ticket.builder()
        .id(1L)
        .ticketNumber("TKT-20261212-0001")
        .status(TicketStatus.CLOSED)
        .categoryId(1L)
        .build();
    when(ticketRepository.findById(1L)).thenReturn(Optional.of(closedTicket));
    when(categoryRepository.findById(1L)).thenReturn(Optional.of(Category.builder().id(1L).name("IT").build()));

    UpdateTicketRequest req = new UpdateTicketRequest(
        "Update judul",
        "Deskripsi update yang valid",
        1L,
        TicketPriority.LOW,
        TicketStatus.CLOSED);

    BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> ticketService.update(1L, req));
    assertEquals("TICKET_ALREADY_CLOSED", ex.getCode());
  }

  @Test
  void getById_notFound_throwsResourceNotFoundException() {
    when(ticketRepository.findById(404L)).thenReturn(Optional.empty());
    assertThrows(ResourceNotFoundException.class, () -> ticketService.getById(404L));
  }

  @Test
  void search_filtersByPriorityAndStatusAndPaginates() {
    Instant now = Instant.now();
    when(categoryRepository.findAll()).thenReturn(List.of(Category.builder().id(1L).name("IT").build()));
    when(ticketRepository.findAll()).thenReturn(List.of(
        Ticket.builder().id(1L).ticketNumber("TKT-1").title("A").description("Desc A").reporterName("R1")
            .categoryId(1L).priority(TicketPriority.CRITICAL).status(TicketStatus.OPEN).createdAt(now).build(),
        Ticket.builder().id(2L).ticketNumber("TKT-2").title("B").description("Desc B").reporterName("R2")
            .categoryId(1L).priority(TicketPriority.LOW).status(TicketStatus.OPEN).createdAt(now).build()));

    TicketFilterCriteria criteria = new TicketFilterCriteria(null, 1L, TicketPriority.CRITICAL, TicketStatus.OPEN,
        "createdAt", "desc");
    TicketPageResponse page = ticketService.search(criteria, 1, 10);

    assertEquals(1, page.totalItems());
    assertEquals("TKT-1", page.items().getFirst().ticketNumber());
  }
}