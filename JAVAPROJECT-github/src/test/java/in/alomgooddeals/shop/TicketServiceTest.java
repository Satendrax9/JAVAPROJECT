package in.alomgooddeals.shop;

import in.alomgooddeals.shop.dao.TicketDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.model.SupportTicket;
import in.alomgooddeals.shop.model.TicketStatus;
import in.alomgooddeals.shop.service.TicketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
/**
 * Unit tests verifying support ticket input validation and terminal RESOLVED state enforcement.
 */
class TicketServiceTest {

    @Mock private TicketDao ticketDao;
    @InjectMocks private TicketService service;

    @Test
    void shortDescriptionIsRejected() {
        assertThrows(BadRequestException.class,
                () -> service.raise(7L, "Laptop issue", "slow"));
    }

    @Test
    void blankSubjectIsRejected() {
        assertThrows(BadRequestException.class,
                () -> service.raise(7L, "  ", "Laptop does not boot after update"));
    }

    @Test
    void resolvedTicketCannotBeReopened() {
        SupportTicket t = new SupportTicket();
        t.setId(3L);
        t.setStatus(TicketStatus.RESOLVED);
        when(ticketDao.findById(3L)).thenReturn(Optional.of(t));

        assertThrows(BadRequestException.class,
                () -> service.move(3L, TicketStatus.OPEN));
    }
}
