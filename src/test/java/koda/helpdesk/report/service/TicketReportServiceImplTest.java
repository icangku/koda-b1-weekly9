package koda.helpdesk.report.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.service.TicketService;

@ExtendWith(MockitoExtension.class)
class TicketReportServiceImplTest {

  @Mock
  private TicketService ticketService;

  @InjectMocks
  private TicketReportServiceImpl reportService;

  @Test
  void writeCsv_sanitizesFormulaInjectionCells() {
    TicketResponse maliciousTicket = new TicketResponse(
        1L,
        "TKT-20261212-0001",
        "=cmd|' /C calc'!A0",
        "+SUM(1,2)",
        "@Attacker",
        "attacker@example.com",
        1L,
        "IT",
        TicketPriority.HIGH,
        TicketStatus.OPEN,
        Instant.parse("2026-12-12T10:00:00Z"),
        Instant.parse("2026-12-12T10:00:00Z"));

    when(ticketService.findFiltered(any())).thenReturn(List.of(maliciousTicket));

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    reportService.writeCsv(new TicketFilterCriteria(null, null, null, null, null, null), out);

    String csv = out.toString(StandardCharsets.UTF_8);
    assertTrue(csv.contains("\"'=cmd|' /C calc'!A0\""));
    assertTrue(csv.contains("\"'+SUM(1,2)\""));
    assertTrue(csv.contains("\"'@Attacker\""));
  }
}