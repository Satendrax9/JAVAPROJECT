package in.alomgooddeals.shop.model;

import java.time.LocalDateTime;

/**
 * Post-purchase technical support or AMC issue raised by a registered customer.
 */
public class SupportTicket {
    private Long id;
    private Long userId;
    private String subject;
    private String description;
    private TicketStatus status = TicketStatus.OPEN;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
