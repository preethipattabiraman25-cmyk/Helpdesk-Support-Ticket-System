
package com.helpdesk.controller;

import com.helpdesk.model.Ticket;
import com.helpdesk.repository.TicketRepository;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class ReportController {

    private final TicketRepository ticketRepository;

    public ReportController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/admin/reports/tickets")
    public ResponseEntity<byte[]> downloadTicketReport() {

        List<Ticket> tickets = ticketRepository.findAll();

        StringBuilder csv = new StringBuilder();

        csv.append("Ticket ID,Title,Status,Priority,Category,")
           .append("Created Date,Updated Date,Customer,Assigned Agent\n");

        for (Ticket ticket : tickets) {

            String customer = ticket.getCreatedBy() != null
                    ? ticket.getCreatedBy().getName() : "";

            String agent = ticket.getAssignedTo() != null
                    ? ticket.getAssignedTo().getName() : "";

            csv.append(ticket.getId()).append(",")
               .append(escapeCsv(ticket.getTitle())).append(",")
               .append(escapeCsv(ticket.getStatus())).append(",")
               .append(escapeCsv(ticket.getPriority())).append(",")
               .append(escapeCsv(ticket.getCategory())).append(",")
               .append(ticket.getCreatedAt()).append(",")
               .append(ticket.getUpdatedAt()).append(",")
               .append(escapeCsv(customer)).append(",")
               .append(escapeCsv(agent)).append("\n");
        }

        byte[] report = csv.toString()
                .getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=helpdesk-ticket-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(report);
    }

    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
