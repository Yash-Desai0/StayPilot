package app.staypilot.access;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HotelAccess {
    public enum Role { OWNER, RECEPTIONIST, HOUSEKEEPING }
    public record Assignment(UUID id, String name, Role role) {}
    private final JdbcClient db;

    HotelAccess(JdbcClient db) {
        this.db = db;
    }

    List<Assignment> assignments(Principal principal) {
        return db.sql("""
                SELECT h.id, h.name, m.role FROM membership m
                JOIN app_user u ON u.id = m.user_id
                JOIN hotel h ON h.id = m.hotel_id
                WHERE u.login = ? AND u.active ORDER BY h.name
                """).param(principal.getName())
                .query((rs, row) -> new Assignment(rs.getObject("id", UUID.class),
                        rs.getString("name"), Role.valueOf(rs.getString("role")))).list();
    }

    // Session selection is a display preference. Recheck membership on each request.
    public Assignment require(Principal principal, UUID hotelId, Role... allowed) {
        return db.sql("""
                SELECT h.name, m.role FROM membership m
                JOIN app_user u ON u.id = m.user_id
                JOIN hotel h ON h.id = m.hotel_id
                WHERE u.login = ? AND u.active AND m.hotel_id = ?
                """).params(principal.getName(), hotelId)
                .query((rs, row) -> new Assignment(hotelId, rs.getString("name"),
                        Role.valueOf(rs.getString("role")))).optional()
                .filter(h -> allowed.length == 0 || Arrays.asList(allowed).contains(h.role()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }
}
