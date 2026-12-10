package in.alomgooddeals.shop.controller;

import in.alomgooddeals.shop.exception.ResourceNotFoundException;
import in.alomgooddeals.shop.model.Order;
import in.alomgooddeals.shop.model.OrderLine;
import in.alomgooddeals.shop.model.OrderStatus;
import in.alomgooddeals.shop.security.AuthUser;
import in.alomgooddeals.shop.service.InvoiceService;
import in.alomgooddeals.shop.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
/**
 * REST controller for placing orders, listing authenticated customer orders,
 * generating text GST tax invoices, and updating order fulfillment status.
 */
public class OrderController {

    public record LineRequest(@NotNull Long productId, @Min(1) int quantity) { }

    public record OrderRequest(@NotEmpty List<@Valid LineRequest> items) { }

    public record StatusRequest(@NotNull OrderStatus status) { }

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public OrderController(OrderService orderService, InvoiceService invoiceService) {
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    @PostMapping
    public ResponseEntity<Order> place(@AuthenticationPrincipal AuthUser user,
                                       @Valid @RequestBody OrderRequest request) {
        List<OrderLine> lines = request.items().stream()
                .map(l -> new OrderLine(l.productId(), l.quantity()))
                .toList();
        Order order = orderService.placeOrder(user.getId(), lines);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/my")
    public List<Order> myOrders(@AuthenticationPrincipal AuthUser user) {
        return orderService.getOrdersOfUser(user.getId());
    }

    @GetMapping(value = "/{id}/invoice", produces = MediaType.TEXT_PLAIN_VALUE)
    public String invoice(@AuthenticationPrincipal AuthUser user, @PathVariable long id) {
        Order order = orderService.getOrder(id);
        boolean owner = order.getUserId().equals(user.getId());
        if (!owner && !user.isAdmin()) {
            // do not reveal that the order exists
            throw new ResourceNotFoundException("Order " + id + " not found");
        }
        return invoiceService.generate(order);
    }

    @PutMapping("/{id}/status")
    public Order changeStatus(@PathVariable long id,
                              @Valid @RequestBody StatusRequest request) {
        return orderService.changeStatus(id, request.status());
    }
}
