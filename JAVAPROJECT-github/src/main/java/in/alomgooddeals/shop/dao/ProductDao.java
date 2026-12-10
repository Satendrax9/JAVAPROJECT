package in.alomgooddeals.shop.dao;

import in.alomgooddeals.shop.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
/**
 * Spring JDBC data access object for the {@code products} table joined with
 * {@code categories} GST rates, including atomic stock decrement updates.
 */
public class ProductDao {

    private static final String SELECT_BASE =
        "SELECT p.id, p.name, p.brand, p.description, p.category_id, " +
        "       c.name AS category_name, c.gst_rate, p.price, p.stock, p.active " +
        "FROM products p JOIN categories c ON c.id = p.category_id ";

    private final JdbcTemplate jdbc;

    public ProductDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Product> mapper = (rs, rowNum) -> {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setBrand(rs.getString("brand"));
        p.setDescription(rs.getString("description"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setGstRate(rs.getBigDecimal("gst_rate"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStock(rs.getInt("stock"));
        p.setActive(rs.getBoolean("active"));
        return p;
    };

    public List<Product> findAllActive() {
        return jdbc.query(SELECT_BASE + "WHERE p.active = TRUE ORDER BY p.name", mapper);
    }

    public List<Product> findByCategory(String categoryName) {
        return jdbc.query(
            SELECT_BASE + "WHERE p.active = TRUE AND c.name = ? ORDER BY p.name",
            mapper, categoryName);
    }

    public List<Product> search(String keyword) {
        String like = "%" + keyword + "%";
        return jdbc.query(
            SELECT_BASE + "WHERE p.active = TRUE AND (p.name LIKE ? OR p.brand LIKE ?)",
            mapper, like, like);
    }

    public Optional<Product> findById(long id) {
        List<Product> list = jdbc.query(SELECT_BASE + "WHERE p.id = ?", mapper, id);
        return list.stream().findFirst();
    }

    public long insert(Product p) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO products (name, brand, description, category_id, price, stock) " +
                "VALUES (?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, p.getName());
            ps.setString(2, p.getBrand());
            ps.setString(3, p.getDescription());
            ps.setInt(4, p.getCategoryId());
            ps.setBigDecimal(5, p.getPrice());
            ps.setInt(6, p.getStock());
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public int update(Product p) {
        return jdbc.update(
            "UPDATE products SET name=?, brand=?, description=?, category_id=?, " +
            "price=?, stock=?, active=? WHERE id=?",
            p.getName(), p.getBrand(), p.getDescription(), p.getCategoryId(),
            p.getPrice(), p.getStock(), p.isActive(), p.getId());
    }

    /** Reduces stock only if enough units remain; returns 1 on success, 0 otherwise. */
    public int decrementStock(long productId, int quantity) {
        return jdbc.update(
            "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?",
            quantity, productId, quantity);
    }

    public int deactivate(long id) {
        return jdbc.update("UPDATE products SET active = FALSE WHERE id = ?", id);
    }
}
