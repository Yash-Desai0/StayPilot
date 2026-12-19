package app.staypilot.reservations;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static app.staypilot.reservations.Booking.*;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class ReservationTest {
    @Autowired ReservationService service;
    @Autowired JdbcClient db;
    private final UUID hotel = UUID.randomUUID();
    private final UUID room = UUID.randomUUID();
    private final Principal owner = () -> hotel.toString();
    private final LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

    @BeforeEach
    void fixture() {
        db.sql("INSERT INTO hotel(id,name) VALUES (?, 'Demo')").param(hotel).update();
        db.sql("INSERT INTO room(id,hotel_id,number,label) VALUES (?, ?, '204','Twin')")
                .params(room, hotel).update();
        UUID user = db.sql("INSERT INTO app_user(login,display_name,password_hash) VALUES (?,'Asha','disabled') RETURNING id")
                .param(owner.getName()).query(UUID.class).single();
        db.sql("INSERT INTO membership(user_id,hotel_id,role) VALUES (?,?,'OWNER')").params(user,hotel).update();
    }

    private NewStay booking(LocalDate from, int nights, int guests) {
        return new NewStay(room, "Mira Shah", guests, from, from.plusDays(nights), LocalTime.NOON);
    }

    @Test
    void adjacentDatesCanBeUsedAndExistingPricesAreFrozen() {
        var first = service.reserve(owner, hotel, booking(today, 2, 2));
        assertThat(service.rooms(owner, hotel, today, today.plusDays(1), 1).getFirst().available()).isFalse();
        assertThat(service.rooms(owner, hotel, today.plusDays(2), today.plusDays(3), 1).getFirst().available()).isTrue();
        service.editRoom(owner, hotel, room, new RoomChange(0, 3, 400000L, "READY"));
        var next = service.reserve(owner, hotel, booking(today.plusDays(2), 1, 3));
        assertThat(next.totalPaise()).isEqualTo(400000);
        assertThat(service.stays(owner, hotel, today).getFirst().totalPaise()).isEqualTo(640000);
        assertThat(first.ratePaise()).isEqualTo(320000);
    }

    @Test
    void validCheckInRecordsEventsAndRejectsCancellation() {
        Stay stay = service.reserve(owner, hotel, booking(today, 1, 1));
        Stay checked = service.checkIn(owner, hotel, stay.id(), new Change(0, null));
        assertThat(checked.status()).isEqualTo("CHECKED_IN");
        assertThat(checked.version()).isOne();
        assertThat(db.sql("SELECT action FROM hotel_event WHERE hotel_id=? ORDER BY id")
                .param(hotel).query(String.class).list()).containsExactly("RESERVED","CHECKED_IN");
        assertThatThrownBy(() -> service.cancel(owner, hotel, stay.id(), new Change(1, "Late")))
                .isInstanceOf(BookingError.class);
    }

    @Test
    void dirtyRoomAllowsReservationButBlocksCheckIn() {
        service.editRoom(owner, hotel, room, new RoomChange(0, 2, 320000L, "DIRTY"));
        Stay stay = service.reserve(owner, hotel, booking(today, 1, 1));
        assertThatThrownBy(() -> service.checkIn(owner, hotel, stay.id(), new Change(0, null)))
                .hasMessageContaining("not ready");
    }

    @Test
    void rejectsInvalidRangesAndCapacity() {
        for (var input : java.util.List.of(booking(today, 0, 1), booking(today, 1, 3),
                booking(today.minusDays(1), 1, 1), booking(today, 1, 0))) {
            assertThatThrownBy(() -> service.reserve(owner, hotel, input)).isInstanceOf(BookingError.class);
        }
    }

    @Test
    void cannotReserveForAnotherProperty() {
        assertThatThrownBy(() -> service.reserve(owner, UUID.randomUUID(), booking(today, 1, 2)))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void maintenanceCannotDisplaceAConfirmedGuest() {
        service.reserve(owner, hotel, booking(today, 1, 2));
        assertThatThrownBy(() -> service.editRoom(owner, hotel, room, new RoomChange(0, 2, 320000L, "MAINTENANCE")))
                .hasMessageContaining("conflicts");
    }
}
