package in.alomgooddeals.shop.model;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shopping cart aggregating {@link CartItem} lines keyed by product ID and computing
 * exact {@link BigDecimal} subtotal, per-line GST, and grand total.
 */
public class Cart {
    // key = product id, so adding the same product twice merges the lines
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    /** Adds a product to the cart, merging quantities when the product ID already exists. */
    public void add(Product product, int quantity) {
        CartItem existing = items.get(product.getId());
        if (existing == null) {
            items.put(product.getId(), new CartItem(product, quantity));
        } else {
            existing.setQuantity(existing.getQuantity() + quantity);
        }
    }

    public void updateQuantity(Long productId, int quantity) {
        if (quantity <= 0) {
            items.remove(productId);
        } else if (items.containsKey(productId)) {
            items.get(productId).setQuantity(quantity);
        }
    }

    public void remove(Long productId) { items.remove(productId); }

    public boolean isEmpty() { return items.isEmpty(); }

    public Collection<CartItem> getItems() { return items.values(); }

    /** Returns the sum of pre-GST line subtotals across all cart items. */
    public BigDecimal subtotal() {
        return items.values().stream()
                .map(CartItem::lineSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Returns total GST summed per line item to avoid invoice rounding drift. */
    public BigDecimal gst() {
        return items.values().stream()
                .map(CartItem::lineGst)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Returns the grand total (subtotal + GST). */
    public BigDecimal total() {
        return subtotal().add(gst());
    }
}
