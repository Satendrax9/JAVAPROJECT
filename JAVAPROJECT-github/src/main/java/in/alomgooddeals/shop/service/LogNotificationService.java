package in.alomgooddeals.shop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
/**
 * Default SLF4J-backed {@link NotificationService} implementation suitable for
 * local execution; replaceable with SMTP/SMS providers without touching callers.
 */
public class LogNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationService.class);

    @Override
    public void send(String toEmail, String subject, String body) {
        log.info("Notification to {} | {} | {}", toEmail, subject, body);
    }
}
