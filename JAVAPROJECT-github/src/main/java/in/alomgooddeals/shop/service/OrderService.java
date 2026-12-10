package in.alomgooddeals.shop.service;

import in.alomgooddeals.shop.dao.OrderDao;
import in.alomgooddeals.shop.dao.ProductDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.exception.InsufficientStockException;
import in.alomgooddeals.shop.exception.ResourceNotFoundException;
import in.alomgooddeals.shop.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
/**
 * Transactional order business service coordinating stock verification, GST billing,
 * price snapshotting, atomic inventory decrement, and status transitions.
 */
public class OrderService {

    private final OrderDao orderDao;
    private final ProductDao productDao;

    public OrderService(OrderDao orderDao, ProductDao productDao) {
        this.orderDao = orderDao;
        this.productDao = productDao;
    }

    /**
     * Places an order atomically: validates stock, computes GST via {@link Cart},
     * freezes item unit prices, and decrements inventory within a single transaction.
     */
    @Transactional
    public Order placeOrder(long userId, List<OrderLine> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BadRequestException("The cart is empty");
        }

        // 1. Build the cart and check stock
        Cart cart = new Cart();
        for (OrderLine line : lines) {
            if (line.quantity() <= 0) {
                throw new BadRequestException("Quantity must be at least 1");
            }
            Product product = productDao.findById(line.productId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product " + line.productId() + " not found"));
            if (!product.isInStock(line.quantity())) {
                throw new InsufficientStockException(
                        "Not enough stock for " + product.getName());
            }
            cart.add(product, line.quantity());
        }

        // 2. Build the order with prices frozen at this moment
        Order order = new Order();
        order.setUserId(userId);
        order.setSubtotal(cart.subtotal());
        order.setGstAmount(cart.gst());
        order.setTotal(cart.total());
        order.setStatus(OrderStatus.PLACED);

        List<OrderItem> items = new ArrayList<>();
        for (CartItem ci : cart.getItems()) {
            Product p = ci.getProduct();
            items.add(new OrderItem(p.getId(), p.getName(), ci.getQuantity(),
                                    p.getPrice(), p.getGstRate()));
        }
        order.setItems(items);

        // 3. Save the order, its items, and reduce stock
        long orderId = orderDao.insertOrder(order);
        for (OrderItem item : items) {
            orderDao.insertItem(orderId, item);
            int updated = productDao.decrementStock(item.getProductId(), item.getQuantity());
            if (updated == 0) {
                // someone else bought the last units: roll everything back
                throw new InsufficientStockException(
                        "Stock changed while ordering " + item.getProductName());
            }
        }
        order.setId(orderId);
        return order;
    }

    public Order getOrder(long orderId) {
        return orderDao.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderId + " not found"));
    }

    public List<Order> getOrdersOfUser(long userId) {
        List<Order> result = new ArrayList<>();
        for (Long id : orderDao.findOrderIdsByUser(userId)) {
            orderDao.findById(id).ifPresent(result::add);
        }
        return result;
    }

    /** Updates an order's status unless it has already reached DELIVERED or CANCELLED. */
    public Order changeStatus(long orderId, OrderStatus newStatus) {
        Order order = getOrder(orderId);
        OrderStatus current = order.getStatus();
        if (current == OrderStatus.DELIVERED || current == OrderStatus.CANCELLED) {
            throw new BadRequestException("A " + current + " order cannot be changed");
        }
        orderDao.updateStatus(orderId, newStatus);
        order.setStatus(newStatus);
        return order;
    }
}
