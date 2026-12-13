package koda.helpdesk.report.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketReportServiceImpl implements TicketReportService {

  private static final Set<Character> FORMULA_TRIGGERS = Set.of('=', '+', '-', '@', '\t', '\r');

  private final TicketService ticketService;

  @Override
  public void writeCsv(TicketFilterCriteria criteria, OutputStream outputStream) {
    List<TicketResponse> tickets = ticketService.findFiltered(criteria);

    try (
        OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
        BufferedWriter bw = new BufferedWriter(osw);
        PrintWriter writer = new PrintWriter(bw)) {
      writer
          .println("Ticket Number,Title,Description,Reporter Name,Reporter Email,Category,Priority,Status,Created At");

      for (TicketResponse t : tickets) {
        writer.println(String.join(",",
            toSafeCsvCell(t.ticketNumber()),
            toSafeCsvCell(t.title()),
            toSafeCsvCell(t.description()),
            toSafeCsvCell(t.reporterName()),
            toSafeCsvCell(t.reporterEmail()),
            toSafeCsvCell(t.categoryName()),
            toSafeCsvCell(t.priority().name()),
            toSafeCsvCell(t.status().name()),
            toSafeCsvCell(t.createdAt().toString())));
      }

      writer.flush();
      log.info("Exported {} ticket(s) to CSV report", tickets.size());
    } catch (IOException ex) {
      throw new BusinessRuleException("CSV_EXPORT_ERROR", "Failed to generate CSV report");
    }
  }

  String toSafeCsvCell(String rawValue) {
    if (rawValue == null) {
      return "\"\"";
    }

    String sanitized = rawValue;
    String trimmedStart = sanitized.stripLeading();
    if (!trimmedStart.isEmpty() && FORMULA_TRIGGERS.contains(trimmedStart.charAt(0))) {
      sanitized = "'" + sanitized;
    }

    // Escape tanda kutip ganda sesuai RFC 4180
    String escaped = sanitized.replace("\"", "\"\"");
    return "\"" + escaped + "\"";
  }
}
