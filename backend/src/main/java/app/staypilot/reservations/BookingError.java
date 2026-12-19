package app.staypilot.reservations;

import org.springframework.http.HttpStatus;

final class BookingError extends RuntimeException {
    final HttpStatus status;

    private BookingError(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    static BookingError invalid(String message) {
        return new BookingError(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }

    static BookingError missing(String type) {
        return new BookingError(HttpStatus.NOT_FOUND, type + " not found.");
    }

    static BookingError conflict(String message) {
        return new BookingError(HttpStatus.CONFLICT, message);
    }
}
