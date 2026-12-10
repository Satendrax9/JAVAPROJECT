package in.alomgooddeals.shop.model;

/**
 * Immutable request line pairing a product ID with a requested order quantity.
 */
public record OrderLine(Long productId, int quantity) { }
