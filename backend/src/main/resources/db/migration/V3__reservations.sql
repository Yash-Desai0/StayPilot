CREATE EXTENSION IF NOT EXISTS btree_gist WITH SCHEMA public;

ALTER TABLE room
    ADD COLUMN capacity SMALLINT NOT NULL DEFAULT 2 CHECK (capacity BETWEEN 1 AND 20),
    ADD COLUMN rate_paise BIGINT NOT NULL DEFAULT 320000 CHECK (rate_paise BETWEEN 1 AND 100000000),
    ADD COLUMN readiness TEXT NOT NULL DEFAULT 'READY'
        CHECK (readiness IN ('READY', 'DIRTY', 'MAINTENANCE')),
    ADD COLUMN version INTEGER NOT NULL DEFAULT 0;

CREATE TABLE stay (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hotel_id UUID NOT NULL,
    room_id UUID NOT NULL,
    guest_name VARCHAR(80) NOT NULL CHECK (btrim(guest_name) <> ''),
    guests SMALLINT NOT NULL CHECK (guests BETWEEN 1 AND 20),
    arrival DATE NOT NULL,
    departure DATE NOT NULL,
    arrival_time TIME NOT NULL,
    rate_paise BIGINT NOT NULL CHECK (rate_paise BETWEEN 1 AND 100000000),
    total_paise BIGINT GENERATED ALWAYS AS (rate_paise * (departure - arrival)) STORED,
    status TEXT NOT NULL DEFAULT 'CONFIRMED'
        CHECK (status IN ('CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED')),
    version INTEGER NOT NULL DEFAULT 0,
    UNIQUE (hotel_id, id),
    FOREIGN KEY (hotel_id, room_id) REFERENCES room(hotel_id, id),
    CHECK (departure > arrival),
    -- Departure is exclusive so the next guest may arrive that day.
    CONSTRAINT no_double_booking EXCLUDE USING gist (
        room_id public.gist_uuid_ops WITH =,
        daterange(arrival, departure, '[)') WITH &&
    ) WHERE (status IN ('CONFIRMED','CHECKED_IN'))
);

CREATE UNIQUE INDEX one_occupant ON stay(room_id) WHERE status = 'CHECKED_IN';
CREATE INDEX hotel_arrivals ON stay(hotel_id, arrival, arrival_time, id);
CREATE INDEX active_room_stays ON stay(room_id, departure) WHERE status IN ('CONFIRMED','CHECKED_IN');

CREATE TABLE hotel_event (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    hotel_id UUID NOT NULL REFERENCES hotel(id),
    actor_id UUID NOT NULL REFERENCES app_user(id),
    resource_id UUID NOT NULL,
    action TEXT NOT NULL,
    reason VARCHAR(200),
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
);
CREATE INDEX hotel_event_history ON hotel_event(hotel_id, resource_id, id);
