package in.alomgooddeals.shop.dao;

import in.alomgooddeals.shop.model.BulkQuote;
import in.alomgooddeals.shop.model.QuoteStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
/**
 * Spring JDBC data access object for B2B {@code bulk_quotes} enquiries.
 */
public class QuoteDao {

    private final JdbcTemplate jdbc;

    public QuoteDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<BulkQuote> mapper = (rs, n) -> {
        BulkQuote q = new BulkQuote();
        q.setId(rs.getLong("id"));
        q.setContactName(rs.getString("contact_name"));
        q.setOrganisation(rs.getString("organisation"));
        q.setPhone(rs.getString("phone"));
        q.setEmail(rs.getString("email"));
        q.setRequirement(rs.getString("requirement"));
        q.setStatus(QuoteStatus.valueOf(rs.getString("status")));
        q.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return q;
    };

    public long insert(BulkQuote q) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO bulk_quotes (contact_name, organisation, phone, email, requirement) " +
                "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, q.getContactName());
            ps.setString(2, q.getOrganisation());
            ps.setString(3, q.getPhone());
            ps.setString(4, q.getEmail());
            ps.setString(5, q.getRequirement());
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public List<BulkQuote> findByStatus(QuoteStatus status) {
        return jdbc.query(
            "SELECT * FROM bulk_quotes WHERE status = ? ORDER BY created_at",
            mapper, status.name());
    }

    public List<BulkQuote> findAll() {
        return jdbc.query("SELECT * FROM bulk_quotes ORDER BY created_at DESC", mapper);
    }

    public int updateStatus(long id, QuoteStatus status) {
        return jdbc.update("UPDATE bulk_quotes SET status = ? WHERE id = ?",
                status.name(), id);
    }
}
