package in.alomgooddeals.shop.dao;

import in.alomgooddeals.shop.model.SupportTicket;
import in.alomgooddeals.shop.model.TicketStatus;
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
 * Spring JDBC data access object for customer {@code support_tickets}.
 */
public class TicketDao {

    private final JdbcTemplate jdbc;

    public TicketDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<SupportTicket> mapper = (rs, n) -> {
        SupportTicket t = new SupportTicket();
        t.setId(rs.getLong("id"));
        t.setUserId(rs.getLong("user_id"));
        t.setSubject(rs.getString("subject"));
        t.setDescription(rs.getString("description"));
        t.setStatus(TicketStatus.valueOf(rs.getString("status")));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return t;
    };

    public long insert(SupportTicket t) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO support_tickets (user_id, subject, description) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, t.getUserId());
            ps.setString(2, t.getSubject());
            ps.setString(3, t.getDescription());
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public Optional<SupportTicket> findById(long id) {
        return jdbc.query("SELECT * FROM support_tickets WHERE id = ?", mapper, id)
                   .stream().findFirst();
    }

    public List<SupportTicket> findByUser(long userId) {
        return jdbc.query(
            "SELECT * FROM support_tickets WHERE user_id = ? ORDER BY created_at DESC",
            mapper, userId);
    }

    public List<SupportTicket> findByStatus(TicketStatus status) {
        return jdbc.query(
            "SELECT * FROM support_tickets WHERE status = ? ORDER BY created_at",
            mapper, status.name());
    }

    public int updateStatus(long id, TicketStatus status) {
        return jdbc.update("UPDATE support_tickets SET status = ? WHERE id = ?",
                status.name(), id);
    }
}
