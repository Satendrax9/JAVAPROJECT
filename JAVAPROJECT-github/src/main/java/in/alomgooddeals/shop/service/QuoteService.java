package in.alomgooddeals.shop.service;

import in.alomgooddeals.shop.dao.QuoteDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.exception.ResourceNotFoundException;
import in.alomgooddeals.shop.model.BulkQuote;
import in.alomgooddeals.shop.model.QuoteStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
/**
 * Validates and manages B2B bulk quotation enquiries from submission through closure.
 */
public class QuoteService {

    private final QuoteDao quoteDao;

    public QuoteService(QuoteDao quoteDao) {
        this.quoteDao = quoteDao;
    }

    public long submit(BulkQuote q) {
        if (q.getContactName() == null || q.getContactName().isBlank()) {
            throw new BadRequestException("Contact name is required");
        }
        if (q.getPhone() == null || !q.getPhone().matches("\\+?[0-9]{10,13}")) {
            throw new BadRequestException("Enter a valid phone number");
        }
        if (q.getEmail() == null || !q.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$")) {
            throw new BadRequestException("Enter a valid email address");
        }
        if (q.getRequirement() == null || q.getRequirement().trim().length() < 10) {
            throw new BadRequestException("Please describe the requirement (min 10 characters)");
        }
        return quoteDao.insert(q);
    }

    public List<BulkQuote> listOpen() {
        return quoteDao.findByStatus(QuoteStatus.OPEN);
    }

    public List<BulkQuote> listAll() {
        return quoteDao.findAll();
    }

    public void changeStatus(long id, QuoteStatus status) {
        if (quoteDao.updateStatus(id, status) == 0) {
            throw new ResourceNotFoundException("Quote " + id + " not found");
        }
    }
}
