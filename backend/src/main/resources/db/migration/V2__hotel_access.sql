CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    login VARCHAR(64) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    password_hash TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE membership (
    user_id UUID REFERENCES app_user(id),
    hotel_id UUID REFERENCES hotel(id),
    role VARCHAR(20) NOT NULL CHECK (role IN ('OWNER','RECEPTIONIST','HOUSEKEEPING')),
    PRIMARY KEY (user_id, hotel_id)
);

CREATE TABLE room (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hotel_id UUID NOT NULL REFERENCES hotel(id),
    number VARCHAR(12) NOT NULL,
    label VARCHAR(60) NOT NULL,
    UNIQUE (hotel_id, number),
    UNIQUE (hotel_id, id)
);
