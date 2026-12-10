package in.alomgooddeals.shop.model;

/**
 * Lifecycle states of a customer order; {@code DELIVERED} and {@code CANCELLED} are terminal.
 */
public enum OrderStatus { PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }
