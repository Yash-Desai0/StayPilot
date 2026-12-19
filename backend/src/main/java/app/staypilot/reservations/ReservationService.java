package app.staypilot.reservations;

import app.staypilot.access.HotelAccess;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static app.staypilot.access.HotelAccess.Role.*;
import static app.staypilot.reservations.Booking.*;
import static app.staypilot.reservations.BookingError.*;

@Service
@Transactional(readOnly = true)
public class ReservationService {
    private final ReservationStore store;
    private final HotelAccess access;
    private static final ZoneId HOTEL_ZONE = ZoneId.of("Asia/Kolkata");
    private static final Set<String> READINESS = Set.of("READY", "DIRTY", "MAINTENANCE");

    ReservationService(ReservationStore store, HotelAccess access) {
        this.store = store;
        this.access = access;
    }

    private static void validateSearch(LocalDate arrival, LocalDate departure, Integer guests) {
        if (arrival == null || departure == null || !departure.isAfter(arrival)
                || arrival.getYear() < 1 || departure.getYear() > 9999) {
            throw invalid("Choose a departure after arrival.");
        }
        if (guests == null || guests < 1 || guests > 20) {
            throw invalid("Enter a party size from 1 to 20.");
        }
    }

    public List<Room> rooms(Principal user, UUID hotel, LocalDate arrival, LocalDate departure, int guests) {
        access.require(user, hotel, OWNER, RECEPTIONIST);
        validateSearch(arrival, departure, guests);
        return store.rooms(hotel, arrival, departure, guests);
    }

    public List<Stay> stays(Principal user, UUID hotel, LocalDate date) {
        access.require(user, hotel, OWNER, RECEPTIONIST);
        return store.stays(hotel, date);
    }

    @Transactional
    public Stay reserve(Principal user, UUID hotel, NewStay request) {
        access.require(user, hotel, OWNER, RECEPTIONIST);
        validateSearch(request.arrival(), request.departure(), request.guests());
        if (request.arrival().isBefore(LocalDate.now(HOTEL_ZONE))) throw invalid("Arrival is in the past.");
        if (request.roomId() == null || request.arrivalTime() == null) throw invalid("Select a room and time.");
        String guest = request.guestName();
        if (guest == null || guest.isBlank() || guest.strip().length() > 80
                || guest.chars().anyMatch(Character::isISOControl)) {
            throw invalid("Enter a guest name of 1 to 80 characters.");
        }
        Room room = store.lockRoom(hotel, request.roomId());
        if (room.capacity() < request.guests()) throw invalid("Party exceeds room capacity.");
        if ("MAINTENANCE".equals(room.readiness())) throw conflict("Room is under maintenance.");
        Stay stay = store.create(hotel, request, room.ratePaise());
        store.event(hotel, stay.id(), user.getName(), "RESERVED", null);
        return stay;
    }

    @Transactional
    public Stay cancel(Principal user, UUID hotel, UUID id, Change change) {
        access.require(user, hotel, OWNER, RECEPTIONIST);
        if (change.reason() == null || change.reason().isBlank() || change.reason().length() > 200) {
            throw invalid("Give a cancellation reason of 1 to 200 characters.");
        }
        Stay updated = store.transition(hotel, id, version(change), "CANCELLED");
        store.event(hotel, id, user.getName(), "CANCELLED", change.reason().strip());
        return updated;
    }

    @Transactional
    public Stay checkIn(Principal user, UUID hotel, UUID id, Change change) {
        access.require(user, hotel, OWNER, RECEPTIONIST);
        Stay stay = store.stay(hotel, id);
        if (!stay.arrival().equals(LocalDate.now(HOTEL_ZONE))) throw conflict("Check in on arrival day.");
        Room room = store.lockRoom(hotel, stay.roomId());
        if (!"READY".equals(room.readiness())) throw conflict("Room is not ready.");
        Stay updated = store.transition(hotel, id, version(change), "CHECKED_IN");
        store.event(hotel, id, user.getName(), "CHECKED_IN", null);
        return updated;
    }

    private static int version(Change change) {
        if (change.version() == null || change.version() < 0) throw invalid("Reservation version required.");
        return change.version();
    }

    @Transactional
    public void editRoom(Principal user, UUID hotel, UUID id, RoomChange change) {
        access.require(user, hotel, OWNER);
        if (change.capacity() == null || change.capacity() < 1 || change.capacity() > 20
                || change.ratePaise() == null || change.ratePaise() < 1 || change.ratePaise() > 100000000L
                || change.readiness() == null || !READINESS.contains(change.readiness())) {
            throw invalid("Check capacity, nightly rate and room status.");
        }
        Room room = store.lockRoom(hotel, id);
        if (!Integer.valueOf(room.version()).equals(change.version())) throw conflict("Room changed. Refresh first.");
        if (store.incompatible(id, change)) throw conflict("Room change conflicts with an active stay.");
        store.updateRoom(hotel, id, change);
        store.event(hotel, id, user.getName(), "ROOM_UPDATED", null);
    }
}
