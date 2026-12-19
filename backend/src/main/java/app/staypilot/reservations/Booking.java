package app.staypilot.reservations;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

final class Booking {
    private Booking() {}

    record NewStay(UUID roomId, String guestName, Integer guests, LocalDate arrival,
                   LocalDate departure, LocalTime arrivalTime) {}
    record Change(Integer version, String reason) {}
    record RoomChange(Integer version, Integer capacity, Long ratePaise, String readiness) {}
    record Room(UUID id, String number, String label, int capacity, long ratePaise,
                String readiness, int version, boolean available, boolean occupied) {}
    record Stay(UUID id, UUID roomId, String guestName, int guests, LocalDate arrival,
                LocalDate departure, LocalTime arrivalTime, long ratePaise, long totalPaise,
                String status, int version) {}
}
