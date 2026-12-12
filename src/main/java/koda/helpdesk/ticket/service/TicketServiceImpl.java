package koda.helpdesk.ticket.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

  private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

  private final TicketRepository ticketRepository;
  private final CategoryRepository categoryRepository;
  private final TicketProperties ticketProperties;
  private final AtomicLong ticketNumberCounter = new AtomicLong(0);

  @Override
  public TicketResponse create(CreateTicketRequest request) {
    Category category = categoryRepository.findById(request.categoryId())
        .orElseThrow(() -> new BusinessRuleException(
            "INVALID_CATEGORY",
            "Category not found with id: " + request.categoryId()));

    Instant now = Instant.now();
    Ticket ticket = Ticket.builder()
        .ticketNumber(generateTicketNumber())
        .title(request.title().trim())
        .description(request.description().trim())
        .reporterName(request.reporterName().trim())
        .reporterEmail(request.reporterEmail().trim().toLowerCase(Locale.ROOT))
        .categoryId(category.getId())
        .priority(request.priority())
        .status(TicketStatus.OPEN) // Status awal wajib OPEN
        .createdAt(now)
        .updatedAt(now)
        .build();

    Ticket saved = ticketRepository.save(ticket);
    log.info("Created ticket number={} id={} priority={}", saved.getTicketNumber(), saved.getId(), saved.getPriority());
    return TicketResponse.from(saved, category.getName());
  }

  @Override
  public TicketPageResponse search(TicketFilterCriteria criteria, int page, int size) {
    int safePage = Math.max(page, 1);
    int defaultSize = ticketProperties.defaultPageSize() > 0 ? ticketProperties.defaultPageSize() : 10;
    int maxSize = ticketProperties.maxPageSize() > 0 ? ticketProperties.maxPageSize() : 50;
    int safeSize = size <= 0 ? defaultSize : Math.min(size, maxSize);

    List<TicketResponse> allFiltered = findFiltered(criteria);
    long totalItems = allFiltered.size();
    int totalPages = totalItems == 0 ? 0 : (int) Math.ceil((double) totalItems / safeSize);

    List<TicketResponse> pageItems = allFiltered.stream()
        .skip((long) (safePage - 1) * safeSize)
        .limit(safeSize)
        .toList();

    return new TicketPageResponse(pageItems, safePage, safeSize, totalItems, totalPages);
  }

  @Override
  public List<TicketResponse> findFiltered(TicketFilterCriteria criteria) {
    Map<Long, String> categoryNames = categoryRepository.findAll().stream()
        .collect(Collectors.toMap(Category::getId, Category::getName));

    String keyword = criteria != null && StringUtils.hasText(criteria.search())
        ? criteria.search().trim().toLowerCase(Locale.ROOT)
        : null;

    Comparator<Ticket> comparator = resolveComparator(
        criteria != null ? criteria.sortBy() : null,
        criteria != null ? criteria.sortDir() : null);

    return ticketRepository.findAll().stream()
        .filter(
            t -> criteria == null || criteria.categoryId() == null || criteria.categoryId().equals(t.getCategoryId()))
        .filter(t -> criteria == null || criteria.priority() == null || criteria.priority() == t.getPriority())
        .filter(t -> criteria == null || criteria.status() == null || criteria.status() == t.getStatus())
        .filter(t -> keyword == null
            || t.getTicketNumber().toLowerCase(Locale.ROOT).contains(keyword)
            || t.getTitle().toLowerCase(Locale.ROOT).contains(keyword)
            || t.getDescription().toLowerCase(Locale.ROOT).contains(keyword)
            || t.getReporterName().toLowerCase(Locale.ROOT).contains(keyword))
        .sorted(comparator)
        .map(t -> TicketResponse.from(t, categoryNames.getOrDefault(t.getCategoryId(), "Unknown")))
        .toList();
  }

  @Override
  public TicketResponse getById(Long id) {
    Ticket ticket = ticketRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
    String categoryName = categoryRepository.findById(ticket.getCategoryId())
        .map(Category::getName)
        .orElse("Unknown");
    return TicketResponse.from(ticket, categoryName);
  }

  @Override
  public TicketResponse update(Long id, UpdateTicketRequest request) {
    Ticket existing = ticketRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

    Category category = categoryRepository.findById(request.categoryId())
        .orElseThrow(() -> new BusinessRuleException(
            "INVALID_CATEGORY",
            "Category not found with id: " + request.categoryId()));

    // Business rule: ticket yang sudah CLOSED tidak bisa diubah kembali tanpa
    // dibuka ulang
    if (existing.getStatus() == TicketStatus.CLOSED && request.status() == TicketStatus.CLOSED) {
      throw new BusinessRuleException("TICKET_ALREADY_CLOSED", "Closed ticket cannot be modified unless reopened");
    }

    existing.setTitle(request.title().trim());
    existing.setDescription(request.description().trim());
    existing.setCategoryId(category.getId());
    existing.setPriority(request.priority());
    existing.setStatus(request.status());
    existing.setUpdatedAt(Instant.now());

    Ticket updated = ticketRepository.save(existing);
    log.info("Updated ticket number={} id={} status={}", updated.getTicketNumber(), updated.getId(),
        updated.getStatus());
    return TicketResponse.from(updated, category.getName());
  }

  @Override
  public void delete(Long id) {
    if (!ticketRepository.existsById(id)) {
      throw new ResourceNotFoundException("Ticket not found with id: " + id);
    }
    ticketRepository.deleteById(id);
    log.info("Deleted ticket id={}", id);
  }

  private String generateTicketNumber() {
    String prefix = StringUtils.hasText(ticketProperties.codePrefix()) ? ticketProperties.codePrefix().trim() : "TKT";
    String datePart = LocalDate.now(ZoneOffset.UTC).format(DATE_FMT);
    long seq = ticketNumberCounter.incrementAndGet();
    return String.format("%s-%s-%04d", prefix, datePart, seq);
  }

  private Comparator<Ticket> resolveComparator(String sortBy, String sortDir) {
    String field = StringUtils.hasText(sortBy) ? sortBy.trim().toLowerCase(Locale.ROOT) : "createdat";
    Comparator<Ticket> base = switch (field) {
      case "title" -> Comparator.comparing(t -> t.getTitle().toLowerCase(Locale.ROOT));
      case "priority" -> Comparator.comparing(Ticket::getPriority);
      case "status" -> Comparator.comparing(Ticket::getStatus);
      case "ticketnumber" -> Comparator.comparing(Ticket::getTicketNumber);
      default -> Comparator.comparing(Ticket::getCreatedAt);
    };

    boolean desc = !"asc".equalsIgnoreCase(sortDir);
    return desc ? base.reversed() : base;
  }
}