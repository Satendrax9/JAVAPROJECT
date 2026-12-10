package in.alomgooddeals.shop;

import in.alomgooddeals.shop.model.Cart;
import in.alomgooddeals.shop.model.CartItem;
import in.alomgooddeals.shop.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying cart line merging, GST calculation, HALF_UP rounding, and edge cases.
 */
class CartTest {

    private Product laptop;
    private Product cable;

    @BeforeEach
    void setUp() {
        laptop = new Product(1L, "Dell Latitude", "Dell", 1, new BigDecimal("55000.00"), 10);
        laptop.setGstRate(new BigDecimal("18.00"));
        cable = new Product(2L, "HDMI Cable", "Generic", 6, new BigDecimal("99.99"), 100);
        cable.setGstRate(new BigDecimal("18.00"));
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but was " + actual);
    }

    @Test
    void addingSameProductTwiceMergesQuantity() {
        Cart cart = new Cart();
        cart.add(laptop, 2);
        cart.add(laptop, 1);
        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().iterator().next().getQuantity());
    }

    @Test
    void totalsIncludeGst() {
        Cart cart = new Cart();
        cart.add(laptop, 2);
        assertMoney("110000.00", cart.subtotal());
        assertMoney("19800.00", cart.gst());
        assertMoney("129800.00", cart.total());
    }

    @Test
    void gstIsRoundedHalfUpToTwoDecimals() {
        Cart cart = new Cart();
        cart.add(cable, 3);                       // 299.97 x 18% = 53.9946
        assertMoney("299.97", cart.subtotal());
        assertMoney("53.99", cart.gst());
        assertMoney("353.96", cart.total());
    }

    @Test
    void zeroQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CartItem(laptop, 0));
    }

    @Test
    void settingQuantityToZeroRemovesTheLine() {
        Cart cart = new Cart();
        cart.add(laptop, 2);
        cart.updateQuantity(1L, 0);
        assertTrue(cart.isEmpty());
    }

    @Test
    void emptyCartHasZeroTotal() {
        Cart cart = new Cart();
        assertMoney("0.00", cart.total());
    }
}
