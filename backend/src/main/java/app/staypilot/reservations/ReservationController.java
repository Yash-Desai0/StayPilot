package app.staypilot.reservations;

import java.security.Principal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import static app.staypilot.reservations.Booking.*;

@RestController
@RequestMapping("/api/v1/hotels/{hotel}")
class ReservationController {
    private final ReservationService service;

    ReservationController(ReservationService service) {
        this.service = service;
    }

    @GetMapping("/rooms")
    List<Room> rooms(Principal user, @PathVariable UUID hotel, @RequestParam LocalDate arrival,
                     @RequestParam LocalDate departure, @RequestParam int guests) {
        return service.rooms(user, hotel, arrival, departure, guests);
    }

    @GetMapping("/stays")
    List<Stay> stays(Principal user, @PathVariable UUID hotel, @RequestParam LocalDate date) {
        return service.stays(user, hotel, date);
    }

    @PostMapping("/stays")
    @ResponseStatus(HttpStatus.CREATED)
    Stay reserve(Principal user, @PathVariable UUID hotel, @RequestBody NewStay input) {
        return service.reserve(user, hotel, input);
    }

    @PostMapping("/stays/{id}/cancel")
    Stay cancel(Principal user, @PathVariable UUID hotel, @PathVariable UUID id, @RequestBody Change change) {
        return service.cancel(user, hotel, id, change);
    }

    @PostMapping("/stays/{id}/check-in")
    Stay checkIn(Principal user, @PathVariable UUID hotel, @PathVariable UUID id, @RequestBody Change change) {
        return service.checkIn(user, hotel, id, change);
    }

    @PutMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void editRoom(Principal user, @PathVariable UUID hotel, @PathVariable UUID id, @RequestBody RoomChange change) {
        service.editRoom(user, hotel, id, change);
    }

    @ExceptionHandler(BookingError.class)
    ProblemDetail invalidBooking(BookingError error) {
        return ProblemDetail.forStatusAndDetail(error.status, error.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail collision(DataIntegrityViolationException error) {
        if (error.getMostSpecificCause() instanceof SQLException sql) {
            if ("23P01".equals(sql.getSQLState())) return invalidBooking(BookingError.conflict("Dates already reserved."));
            if ("23505".equals(sql.getSQLState())) return invalidBooking(BookingError.conflict("Room already occupied."));
        }
        throw error;
    }
}
