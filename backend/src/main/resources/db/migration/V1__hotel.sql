CREATE TABLE hotel (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL CHECK (length(trim(name)) > 0),
    time_zone VARCHAR(64) NOT NULL DEFAULT 'Asia/Kolkata'
);
