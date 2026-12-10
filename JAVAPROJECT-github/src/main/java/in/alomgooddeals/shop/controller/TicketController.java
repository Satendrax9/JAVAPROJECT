package in.alomgooddeals.shop.controller;

import in.alomgooddeals.shop.model.SupportTicket;
import in.alomgooddeals.shop.model.TicketStatus;
import in.alomgooddeals.shop.security.AuthUser;
import in.alomgooddeals.shop.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
/**
 * REST controller for post-purchase technical support and AMC tickets.
 */
public class TicketController {

    public record TicketRequest(@NotBlank String subject, @NotBlank String description) { }

    public record TicketStatusRequest(@NotNull TicketStatus status) { }

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<SupportTicket> raise(@AuthenticationPrincipal AuthUser user,
                                               @Valid @RequestBody TicketRequest r) {
        SupportTicket t = ticketService.raise(user.getId(), r.subject(), r.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(t);
    }

    @GetMapping("/my")
    public List<SupportTicket> mine(@AuthenticationPrincipal AuthUser user) {
        return ticketService.ofUser(user.getId());
    }

    @PutMapping("/{id}/status")
    public SupportTicket move(@PathVariable long id,
                              @Valid @RequestBody TicketStatusRequest r) {
        return ticketService.move(id, r.status());
    }
}
