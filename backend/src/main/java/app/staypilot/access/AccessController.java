package app.staypilot.access;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
class AccessController {
    private final JdbcClient db;
    private final HotelAccess access;

    AccessController(JdbcClient db, HotelAccess access) {
        this.db = db;
        this.access = access;
    }

    record Token(String token) {}
    record Profile(String name, List<HotelAccess.Assignment> hotels, UUID selected) {}
    record Room(UUID id, String number, String label) {}

    @GetMapping("/csrf")
    Token csrf(CsrfToken csrf) {
        return new Token(csrf.getToken());
    }

    @GetMapping("/me")
    Profile me(Principal principal, HttpSession session) {
        var name = db.sql("SELECT display_name FROM app_user WHERE login = ? AND active")
                .param(principal.getName()).query(String.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        var hotels = access.assignments(principal);
        UUID selected = (UUID) session.getAttribute("hotel");
        return new Profile(name, hotels, hotels.stream().anyMatch(h -> h.id().equals(selected)) ? selected : null);
    }

    @PostMapping("/hotels/{id}/select")
    HotelAccess.Assignment select(Principal principal, @PathVariable UUID id, HttpSession session) {
        var assignment = access.require(principal, id);
        session.setAttribute("hotel", id);
        return assignment;
    }

    @GetMapping("/hotels/{id}/directory")
    List<Room> directory(Principal principal, @PathVariable UUID id) {
        access.require(principal, id, HotelAccess.Role.OWNER, HotelAccess.Role.RECEPTIONIST);
        return db.sql("SELECT id, number, label FROM room WHERE hotel_id = ? ORDER BY number")
                .param(id).query(Room.class).list();
    }
}
