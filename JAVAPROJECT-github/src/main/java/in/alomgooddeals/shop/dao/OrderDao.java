package in.alomgooddeals.shop.dao;

import in.alomgooddeals.shop.model.Order;
import in.alomgooddeals.shop.model.OrderItem;
import in.alomgooddeals.shop.model.OrderStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
/**
 * Spring JDBC data access object for {@code orders} and {@code order_items} tables.
 * Uses parameterized SQL queries to prevent SQL injection.
 */
public class OrderDao {

    private final JdbcTemplate jdbc;

    public OrderDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insertOrder(Order o) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO orders (user_id, subtotal, gst_amount, total, status) " +
                "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, o.getUserId());
            ps.setBigDecimal(2, o.getSubtotal());
            ps.setBigDecimal(3, o.getGstAmount());
            ps.setBigDecimal(4, o.getTotal());
            ps.setString(5, o.getStatus().name());
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public void insertItem(long orderId, OrderItem item) {
        jdbc.update(
            "INSERT INTO order_items (order_id, product_id, quantity, unit_price, gst_rate) " +
            "VALUES (?, ?, ?, ?, ?)",
            orderId, item.getProductId(), item.getQuantity(),
            item.getUnitPrice(), item.getGstRate());
    }

    public Optional<Order> findById(long orderId) {
        List<Order> list = jdbc.query(
            "SELECT * FROM orders WHERE id = ?", (rs, n) -> {
                Order o = new Order();
                o.setId(rs.getLong("id"));
                o.setUserId(rs.getLong("user_id"));
                o.setSubtotal(rs.getBigDecimal("subtotal"));
                o.setGstAmount(rs.getBigDecimal("gst_amount"));
                o.setTotal(rs.getBigDecimal("total"));
                o.setStatus(OrderStatus.valueOf(rs.getString("status")));
                o.setPlacedAt(rs.getTimestamp("placed_at").toLocalDateTime());
                return o;
            }, orderId);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Order order = list.get(0);
        order.setItems(findItems(orderId));
        return Optional.of(order);
    }

    public List<OrderItem> findItems(long orderId) {
        return jdbc.query(
            "SELECT oi.product_id, p.name, oi.quantity, oi.unit_price, oi.gst_rate " +
            "FROM order_items oi JOIN products p ON p.id = oi.product_id " +
            "WHERE oi.order_id = ?",
            (rs, n) -> new OrderItem(
                rs.getLong("product_id"), rs.getString("name"),
                rs.getInt("quantity"), rs.getBigDecimal("unit_price"),
                rs.getBigDecimal("gst_rate")),
            orderId);
    }

    public List<Long> findOrderIdsByUser(long userId) {
        return jdbc.queryForList(
            "SELECT id FROM orders WHERE user_id = ? ORDER BY placed_at DESC",
            Long.class, userId);
    }

    public int updateStatus(long orderId, OrderStatus status) {
        return jdbc.update("UPDATE orders SET status = ? WHERE id = ?",
                status.name(), orderId);
    }
}
