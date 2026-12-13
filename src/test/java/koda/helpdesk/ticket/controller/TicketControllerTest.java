package koda.helpdesk.ticket.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import koda.helpdesk.common.interceptor.HandlerLoggingInterceptor;
import koda.helpdesk.config.CorsProperties;
import koda.helpdesk.exception.GlobalExceptionHandler;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.ticket.dto.TicketResponse;
import koda.helpdesk.ticket.model.TicketPriority;
import koda.helpdesk.ticket.model.TicketStatus;
import koda.helpdesk.ticket.service.TicketService;

@WebMvcTest(TicketController.class)
@Import({ GlobalExceptionHandler.class, HandlerLoggingInterceptor.class })
class TicketControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private TicketService ticketService;

  @MockitoBean
  private CorsProperties corsProperties;

  @Test
  void create_validPayload_returns201CreatedAndCorrelationId() throws Exception {
    TicketResponse mockResponse = new TicketResponse(
        1L,
        "TKT-20261212-0001",
        "Laptop tidak menyala",
        "Layar hitam saat tombol power ditekan",
        "Andi",
        "andi@example.com",
        1L,
        "IT & Network",
        TicketPriority.HIGH,
        TicketStatus.OPEN,
        Instant.now(),
        Instant.now());
    when(ticketService.create(any())).thenReturn(mockResponse);

    String body = """
        {
          "title": "Laptop tidak menyala",
          "description": "Layar hitam saat tombol power ditekan",
          "reporterName": "Andi",
          "reporterEmail": "andi@example.com",
          "categoryId": 1,
          "priority": "HIGH"
        }
        """;

    mockMvc.perform(post("/api/tickets")
        .contentType(MediaType.APPLICATION_JSON)
        .content(body))
        .andExpect(status().isCreated())
        .andExpect(header().exists("X-Correlation-ID"))
        .andExpect(jsonPath("$.ticketNumber").value("TKT-20261212-0001"))
        .andExpect(jsonPath("$.status").value("OPEN"));
  }

  @Test
  void create_invalidInput_returns400WithFieldErrors() throws Exception {
    String invalidBody = """
        {
          "title": "Ab",
          "description": "Pendek",
          "reporterName": "",
          "reporterEmail": "bukan-email",
          "categoryId": null,
          "priority": null
        }
        """;

    mockMvc.perform(post("/api/tickets")
        .contentType(MediaType.APPLICATION_JSON)
        .content(invalidBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
        .andExpect(jsonPath("$.fieldErrors.title").exists())
        .andExpect(jsonPath("$.fieldErrors.reporterEmail").exists());
  }

  @Test
  void getById_missingTicket_returns404() throws Exception {
    when(ticketService.getById(999L)).thenThrow(new ResourceNotFoundException("Ticket not found with id: 999"));

    mockMvc.perform(get("/api/tickets/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
  }
}