package in.alomgooddeals.shop.exception;

/**
 * Thrown when a requested product, order, quote, or ticket does not exist (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
