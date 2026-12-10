package in.alomgooddeals.shop.exception;

/**
 * Thrown when ordered quantity exceeds available product stock (HTTP 409).
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) { super(message); }
}
