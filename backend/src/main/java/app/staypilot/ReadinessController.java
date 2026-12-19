package app.staypilot;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReadinessController {
    private final JdbcClient db;
    private final ApplicationAvailability availability;

    ReadinessController(JdbcClient db, ApplicationAvailability availability) {
        this.db = db;
        this.availability = availability;
    }

    record Readiness(boolean ready) {}

    @GetMapping("/api/v1/ready")
    ResponseEntity<Readiness> readiness() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return response(false);
        }
        try {
            // Check the migrated table even when no hotels have been added.
            db.sql("SELECT 1 FROM hotel LIMIT 1").query(Integer.class).optional();
            return response(true);
        } catch (DataAccessException unavailable) {
            return response(false);
        }
    }

    private ResponseEntity<Readiness> response(boolean ready) {
        return ResponseEntity.status(ready ? 200 : 503)
                .cacheControl(CacheControl.noStore()).body(new Readiness(ready));
    }
}
