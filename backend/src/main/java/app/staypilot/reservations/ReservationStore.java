package app.staypilot.reservations;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import static app.staypilot.reservations.Booking.*;

@Repository
class ReservationStore {
    private final JdbcClient db;

    ReservationStore(JdbcClient db) {
        this.db = db;
    }

    List<Room> rooms(UUID hotel, LocalDate start, LocalDate end, int party) {
        return db.sql("""
                SELECT r.*,
                    r.capacity >= ? AND r.readiness <> 'MAINTENANCE' AND NOT EXISTS (
                        SELECT 1 FROM stay s WHERE s.room_id = r.id
                        AND s.status IN ('CONFIRMED','CHECKED_IN')
                        AND daterange(s.arrival,s.departure,'[)') && daterange(?,?,'[)')
                    ) AS available,
                    EXISTS (SELECT 1 FROM stay s WHERE s.room_id = r.id
                            AND s.status = 'CHECKED_IN') AS occupied
                FROM room r WHERE r.hotel_id = ? ORDER BY r.number
                """).params(party, start, end, hotel).query(Room.class).list();
    }

    List<Stay> stays(UUID hotel, LocalDate day) {
        return db.sql("""
                SELECT * FROM stay WHERE hotel_id = ? AND arrival <= ? AND departure >= ?
                ORDER BY arrival, arrival_time, id
                """).params(hotel, day, day).query(Stay.class).list();
    }

    Room lockRoom(UUID hotel, UUID id) {
        return db.sql("""
                SELECT r.*, false AS available, false AS occupied
                FROM room r WHERE hotel_id = ? AND id = ? FOR UPDATE
                """).params(hotel, id).query(Room.class).optional()
                .orElseThrow(() -> BookingError.missing("Room"));
    }

    Stay create(UUID hotel, NewStay input, long rate) {
        return db.sql("""
                INSERT INTO stay(hotel_id, room_id, guest_name, guests, arrival, departure, arrival_time, rate_paise)
                VALUES (?,?,?,?,?,?,?,?) RETURNING *
                """).params(hotel, input.roomId(), input.guestName().strip(), input.guests(),
                        input.arrival(), input.departure(), input.arrivalTime(), rate)
                .query(Stay.class).single();
    }

    Stay stay(UUID hotel, UUID id) {
        return db.sql("SELECT * FROM stay WHERE hotel_id = ? AND id = ?")
                .params(hotel, id).query(Stay.class).optional()
                .orElseThrow(() -> BookingError.missing("Reservation"));
    }

    Stay transition(UUID hotel, UUID id, int version, String status) {
        return db.sql("""
                UPDATE stay SET status = ?, version = version + 1
                WHERE hotel_id = ? AND id = ? AND version = ? AND status = 'CONFIRMED'
                RETURNING *
                """).params(status, hotel, id, version).query(Stay.class).optional()
                .orElseThrow(() -> BookingError.conflict("Reservation changed. Refresh before retrying."));
    }

    boolean incompatible(UUID room, RoomChange change) {
        return db.sql("""
                SELECT EXISTS (SELECT 1 FROM stay WHERE room_id = ?
                AND status IN ('CONFIRMED','CHECKED_IN')
                AND (guests > ? OR ? = 'MAINTENANCE' OR (status = 'CHECKED_IN' AND ? = 'DIRTY')))
                """).params(room, change.capacity(), change.readiness(), change.readiness())
                .query(Boolean.class).single();
    }

    void updateRoom(UUID hotel, UUID room, RoomChange change) {
        db.sql("""
                UPDATE room SET capacity = ?, rate_paise = ?, readiness = ?, version = version + 1
                WHERE hotel_id = ? AND id = ?
                """).params(change.capacity(), change.ratePaise(), change.readiness(), hotel, room).update();
    }

    void event(UUID hotel, UUID resource, String login, String action, String reason) {
        db.sql("""
                INSERT INTO hotel_event(hotel_id,resource_id,actor_id,action,reason)
                VALUES (?, ?, (SELECT id FROM app_user WHERE login = ?), ?, ?)
                """).param(hotel).param(resource).param(login).param(action)
                .param(new org.springframework.jdbc.core.SqlParameterValue(java.sql.Types.VARCHAR, reason)).update();
    }
}
