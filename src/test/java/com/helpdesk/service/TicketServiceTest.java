
package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TicketMetricsService ticketMetricsService;

    @Mock
    private TicketActivityService ticketActivityService;

    @InjectMocks
    private TicketService ticketService;

    private User customer;
    private User agent;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        customer = new User();
        customer.setId(1L);
        customer.setName("Test Customer");
        customer.setRole("CUSTOMER");

        agent = new User();
        agent.setId(2L);
        agent.setName("Test Agent");
        agent.setRole("AGENT");

        ticket = new Ticket();
        ticket.setId(101L);
        ticket.setTitle("Login Issue");
        ticket.setDescription("Unable to log in");
        ticket.setCategory("Technical");
        ticket.setPriority("HIGH");
        ticket.setStatus("NEW");
        ticket.setCreatedBy(customer);
    }

    @Test
    void createTicketShouldSaveTicketAndRecordActivity() {

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> {
                    Ticket saved = invocation.getArgument(0);
                    saved.setId(101L);
                    return saved;
                });

        Ticket result = ticketService.createTicket(
                "Login Issue",
                "Unable to log in",
                "Technical",
                "HIGH",
                customer
        );

        assertNotNull(result);
        assertEquals("Login Issue", result.getTitle());
        assertEquals("NEW", result.getStatus());
        assertEquals(customer, result.getCreatedBy());

        verify(ticketRepository).save(any(Ticket.class));
        verify(ticketActivityService).recordActivity(
                eq(101L),
                eq(customer),
                eq("CREATED"),
                contains("Login Issue")
        );
    }

    @Test
    void getAllTicketsShouldReturnAllTickets() {

        when(ticketRepository.findAll())
                .thenReturn(List.of(ticket));

        List<Ticket> result = ticketService.getAllTickets();

        assertEquals(1, result.size());
        assertEquals("Login Issue", result.get(0).getTitle());
    }

    @Test
    void getTicketByIdShouldReturnTicket() {

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        Ticket result = ticketService.getTicketById(101L);

        assertNotNull(result);
        assertEquals(101L, result.getId());
    }

    @Test
    void getTicketByIdShouldThrowExceptionWhenNotFound() {

        when(ticketRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.getTicketById(999L)
        );
    }

    @Test
    void assignTicketShouldAssignValidAgent() {

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(agent));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = ticketService.assignTicket(101L, 2L);

        assertEquals(agent, result.getAssignedTo());

        verify(ticketActivityService).recordActivity(
                eq(101L),
                eq(agent),
                eq("ASSIGNED"),
                contains("Test Agent")
        );
    }

    @Test
    void assignTicketShouldRejectNonAgent() {

        User customerUser = new User();
        customerUser.setId(3L);
        customerUser.setName("Another Customer");
        customerUser.setRole("CUSTOMER");

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(customerUser));

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.assignTicket(101L, 3L)
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateStatusShouldAllowAssignedAgent() {

        ticket.setAssignedTo(agent);

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = ticketService.updateAgentTicketStatus(
                101L, 2L, "IN_PROGRESS"
        );

        assertEquals("IN_PROGRESS", result.getStatus());

        verify(ticketActivityService).recordActivity(
                eq(101L),
                eq(agent),
                eq("STATUS_CHANGED"),
                contains("IN_PROGRESS")
        );
    }

    @Test
    void updateStatusShouldRejectUnauthorizedAgent() {

        ticket.setAssignedTo(agent);

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateAgentTicketStatus(
                        101L, 99L, "IN_PROGRESS"
                )
        );

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateStatusShouldRejectInvalidStatus() {

        ticket.setAssignedTo(agent);

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateAgentTicketStatus(
                        101L, 2L, "INVALID_STATUS"
                )
        );
    }

    @Test
    void resolvingTicketShouldRecordResolution() {

        ticket.setAssignedTo(agent);
        ticket.setStatus("IN_PROGRESS");

        when(ticketRepository.findById(101L))
                .thenReturn(Optional.of(ticket));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = ticketService.updateAgentTicketStatus(
                101L, 2L, "RESOLVED"
        );

        assertEquals("RESOLVED", result.getStatus());

        verify(ticketMetricsService).recordResolution(101L);

        verify(ticketActivityService).recordActivity(
                eq(101L),
                eq(agent),
                eq("RESOLVED"),
                contains("resolved")
        );
    }

    @Test
    void getCustomerTicketsShouldReturnCustomerTickets() {

        when(ticketRepository.findByCreatedById(1L))
                .thenReturn(List.of(ticket));

        List<Ticket> result = ticketService.getCustomerTickets(customer);

        assertEquals(1, result.size());
        assertEquals(customer, result.get(0).getCreatedBy());
    }

    @Test
    void getAgentTicketsShouldReturnAssignedTickets() {

        when(ticketRepository.findByAssignedToId(2L))
                .thenReturn(List.of(ticket));

        List<Ticket> result = ticketService.getAgentTickets(2L);

        assertEquals(1, result.size());
    }
}
