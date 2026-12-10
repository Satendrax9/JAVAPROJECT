package in.alomgooddeals.shop;

import in.alomgooddeals.shop.dao.OrderDao;
import in.alomgooddeals.shop.dao.ProductDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.exception.InsufficientStockException;
import in.alomgooddeals.shop.exception.ResourceNotFoundException;
import in.alomgooddeals.shop.model.Order;
import in.alomgooddeals.shop.model.OrderLine;
import in.alomgooddeals.shop.model.OrderStatus;
import in.alomgooddeals.shop.model.Product;
import in.alomgooddeals.shop.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
/**
 * Unit tests using Mockito to validate order placement, stock-race rollback, and terminal states.
 */
class OrderServiceTest {

    @Mock private OrderDao orderDao;
    @Mock private ProductDao productDao;
    @InjectMocks private OrderService service;

    private Product laptopWithStock(int stock) {
        Product p = new Product(1L, "Dell Latitude", "Dell", 1, new BigDecimal("55000.00"), stock);
        p.setGstRate(new BigDecimal("18.00"));
        return p;
    }

    @Test
    void placeOrderSavesOrderAndReducesStock() {
        when(productDao.findById(1L)).thenReturn(Optional.of(laptopWithStock(10)));
        when(orderDao.insertOrder(any(Order.class))).thenReturn(101L);
        when(productDao.decrementStock(1L, 2)).thenReturn(1);

        Order order = service.placeOrder(7L, List.of(new OrderLine(1L, 2)));

        assertEquals(101L, order.getId());
        assertEquals(0, new BigDecimal("129800.00").compareTo(order.getTotal()));
        assertEquals(OrderStatus.PLACED, order.getStatus());
        verify(productDao).decrementStock(1L, 2);
    }

    @Test
    void emptyCartIsRejected() {
        assertThrows(BadRequestException.class, () -> service.placeOrder(7L, List.of()));
    }

    @Test
    void notEnoughStockIsRejectedBeforeAnythingIsSaved() {
        when(productDao.findById(1L)).thenReturn(Optional.of(laptopWithStock(1)));

        assertThrows(InsufficientStockException.class,
                () -> service.placeOrder(7L, List.of(new OrderLine(1L, 5))));
        verify(orderDao, never()).insertOrder(any(Order.class));
    }

    @Test
    void unknownProductIsReported() {
        when(productDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.placeOrder(7L, List.of(new OrderLine(99L, 1))));
    }

    @Test
    void lostStockRaceTriggersFailure() {
        when(productDao.findById(1L)).thenReturn(Optional.of(laptopWithStock(10)));
        when(orderDao.insertOrder(any(Order.class))).thenReturn(102L);
        when(productDao.decrementStock(1L, 2)).thenReturn(0);   // someone else got it first

        assertThrows(InsufficientStockException.class,
                () -> service.placeOrder(7L, List.of(new OrderLine(1L, 2))));
    }

    @Test
    void deliveredOrderCannotChangeStatus() {
        Order delivered = new Order();
        delivered.setId(5L);
        delivered.setStatus(OrderStatus.DELIVERED);
        when(orderDao.findById(5L)).thenReturn(Optional.of(delivered));

        assertThrows(BadRequestException.class,
                () -> service.changeStatus(5L, OrderStatus.CANCELLED));
    }
}
