package in.alomgooddeals.shop.service;

/**
 * Abstraction for outbound order, quotation, and ticket notifications.
 */
public interface NotificationService {
    void send(String toEmail, String subject, String body);
}
