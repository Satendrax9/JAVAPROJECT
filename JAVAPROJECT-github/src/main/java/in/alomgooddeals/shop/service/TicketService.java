package in.alomgooddeals.shop.service;

import in.alomgooddeals.shop.dao.TicketDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.exception.ResourceNotFoundException;
import in.alomgooddeals.shop.model.SupportTicket;
import in.alomgooddeals.shop.model.TicketStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
/**
 * Business service enforcing validation and non-reopen rules on customer support tickets.
 */
public class TicketService {

    private final TicketDao ticketDao;

    public TicketService(TicketDao ticketDao) {
        this.ticketDao = ticketDao;
    }

    public SupportTicket raise(long userId, String subject, String description) {
        if (subject == null || subject.isBlank()) {
            throw new BadRequestException("Subject is required");
        }
        if (description == null || description.trim().length() < 10) {
            throw new BadRequestException("Please describe the issue (min 10 characters)");
        }
        SupportTicket t = new SupportTicket();
        t.setUserId(userId);
        t.setSubject(subject.trim());
        t.setDescription(description.trim());
        long id = ticketDao.insert(t);
        return get(id);
    }

    public SupportTicket get(long id) {
        return ticketDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket " + id + " not found"));
    }

    public List<SupportTicket> ofUser(long userId) {
        return ticketDao.findByUser(userId);
    }

    public List<SupportTicket> withStatus(TicketStatus status) {
        return ticketDao.findByStatus(status);
    }

    public SupportTicket move(long id, TicketStatus next) {
        SupportTicket t = get(id);
        if (t.getStatus() == TicketStatus.RESOLVED && next != TicketStatus.RESOLVED) {
            throw new BadRequestException("A resolved ticket cannot be reopened");
        }
        ticketDao.updateStatus(id, next);
        return get(id);
    }
}
