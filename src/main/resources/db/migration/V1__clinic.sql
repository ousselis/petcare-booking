CREATE TABLE staff (
    id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(80) NOT NULL
);

CREATE TABLE appointment (
    id UUID PRIMARY KEY,
    staff_id VARCHAR(32) NOT NULL REFERENCES staff(id),
    slot_start TIMESTAMP WITH TIME ZONE NOT NULL,
    pet_name VARCHAR(80) NOT NULL,
    UNIQUE (staff_id, slot_start)
);

INSERT INTO staff(id, name) VALUES ('VET-01', 'Sam Morgan'), ('VET-02', 'Alex Benali');
