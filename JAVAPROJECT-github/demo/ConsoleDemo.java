import in.alomgooddeals.shop.model.Cart;
import in.alomgooddeals.shop.model.CartItem;
import in.alomgooddeals.shop.model.Product;

import java.math.BigDecimal;

/**
 * Standalone console demonstration of the AlomGoodDeals cart, GST calculation,
 * and inventory validation logic without requiring Spring Boot or MySQL.
 */
public class ConsoleDemo {

    public static void main(String[] args) {
        Product laptop = new Product(1L, "Dell Latitude", "Dell", 1,
                new BigDecimal("55000.00"), 10);
        laptop.setGstRate(new BigDecimal("18.00"));

        Product mouse = new Product(2L, "HP Wireless Mouse", "HP", 5,
                new BigDecimal("800.00"), 50);
        mouse.setGstRate(new BigDecimal("18.00"));

        Cart cart = new Cart();
        cart.add(laptop, 2);
        cart.add(mouse, 2);
        cart.add(mouse, 1);          // same product again: quantity becomes 3

        System.out.println("----- CART -----");
        for (CartItem item : cart.getItems()) {
            System.out.printf("%-20s x%d  subtotal=%s  gst=%s%n",
                    item.getProduct().getName(), item.getQuantity(),
                    item.lineSubtotal(), item.lineGst());
        }
        System.out.println("Subtotal : " + cart.subtotal());
        System.out.println("GST      : " + cart.gst());
        System.out.println("Total    : " + cart.total());

        System.out.println("\n----- STOCK CHECK -----");
        System.out.println("Can buy 10 laptops? " + laptop.isInStock(10));
        System.out.println("Can buy 11 laptops? " + laptop.isInStock(11));

        try {
            laptop.reduceStock(50);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
