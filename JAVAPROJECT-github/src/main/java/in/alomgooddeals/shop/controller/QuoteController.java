package in.alomgooddeals.shop.controller;

import in.alomgooddeals.shop.model.BulkQuote;
import in.alomgooddeals.shop.service.QuoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quotes")
/**
 * REST controller for B2B bulk quotation enquiries (public submission,
 * administrator review).
 */
public class QuoteController {

    public record QuoteRequest(@NotBlank String contactName,
                               String organisation,
                               @NotBlank String phone,
                               @NotBlank String email,
                               @NotBlank String requirement) { }

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> submit(@Valid @RequestBody QuoteRequest r) {
        BulkQuote q = new BulkQuote();
        q.setContactName(r.contactName());
        q.setOrganisation(r.organisation());
        q.setPhone(r.phone());
        q.setEmail(r.email());
        q.setRequirement(r.requirement());
        long id = quoteService.submit(q);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "quoteId", id,
                "message", "Enquiry received. We will send a quotation shortly."));
    }

    @GetMapping
    public List<BulkQuote> all() {
        return quoteService.listAll();
    }
}
