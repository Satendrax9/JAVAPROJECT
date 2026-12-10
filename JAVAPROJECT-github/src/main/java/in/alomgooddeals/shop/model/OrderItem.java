package in.alomgooddeals.shop.model;

import java.math.BigDecimal;

/**
 * Snapshot of a purchased product line inside an {@link Order}, preserving the unit
 * price and GST rate at checkout time so historical invoices never mutate.
 */
public class OrderItem {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal gstRate;

    public OrderItem() { }

    public OrderItem(Long productId, String productName, int quantity,
                     BigDecimal unitPrice, BigDecimal gstRate) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.gstRate = gstRate;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getGstRate() { return gstRate; }
}
