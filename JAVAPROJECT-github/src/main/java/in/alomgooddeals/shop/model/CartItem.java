package in.alomgooddeals.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Individual line item inside a {@link Cart} with exact {@code HALF_UP} GST rounding.
 */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    /** Computes unit price multiplied by quantity rounded to 2 decimal places (HALF_UP). */
    public BigDecimal lineSubtotal() {
        return product.getPrice()
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Computes line GST at the product's category rate rounded to 2 decimal places (HALF_UP). */
    public BigDecimal lineGst() {
        return lineSubtotal()
                .multiply(product.getGstRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal lineTotal() {
        return lineSubtotal().add(lineGst());
    }
}
