package in.alomgooddeals.shop.service;

import in.alomgooddeals.shop.model.Order;
import in.alomgooddeals.shop.model.OrderItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
/**
 * Formats a printable plain-text GST tax invoice for a persisted {@link Order}.
 */
public class InvoiceService {

    /** Renders a formatted plain-text GST tax invoice with frozen line items and totals. */
    public String generate(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALOM VISION TECH PVT. LTD.\n");
        sb.append("Faridabad, Haryana\n");
        sb.append("TAX INVOICE  #").append(order.getId()).append('\n');
        sb.append("Date: ").append(order.getPlacedAt()).append("\n\n");
        sb.append(String.format("%-28s %4s %12s %6s %12s%n",
                "Item", "Qty", "Rate", "GST%", "Amount"));

        for (OrderItem i : order.getItems()) {
            BigDecimal amount = i.getUnitPrice()
                    .multiply(BigDecimal.valueOf(i.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            sb.append(String.format("%-28s %4d %12s %6s %12s%n",
                    shorten(i.getProductName(), 28), i.getQuantity(),
                    i.getUnitPrice(), i.getGstRate(), amount));
        }
        sb.append('\n');
        sb.append(String.format("%-52s %12s%n", "Subtotal", order.getSubtotal()));
        sb.append(String.format("%-52s %12s%n", "GST", order.getGstAmount()));
        sb.append(String.format("%-52s %12s%n", "TOTAL (INR)", order.getTotal()));
        return sb.toString();
    }

    private String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "~";
    }
}
