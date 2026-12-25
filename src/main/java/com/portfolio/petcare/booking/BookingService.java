package com.portfolio.petcare.booking;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import com.portfolio.petcare.schedule.StaffSchedule;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class BookingService {
    private final StaffSchedule schedule;
    private final JdbcClient jdbc;
    private final Clock clock;

    BookingService(StaffSchedule schedule, JdbcClient jdbc, Clock clock) {
        this.schedule = schedule;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    Appointment book(String staff, Instant start, String pet) {
        if (!schedule.exists(staff)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown staff member");
        }
        if (!start.isAfter(clock.instant()) || !schedule.isBusinessSlot(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a future 30-minute business slot in UTC");
        }

        var appointment = new Appointment(UUID.randomUUID(), staff, start, pet);
        try {
            jdbc.sql("""
                    INSERT INTO appointment(id, staff_id, slot_start, pet_name)
                    VALUES (:id, :staff, :start, :pet)
                    """)
                    .param("id", appointment.id()).param("staff", staff)
                    .param("start", start.atOffset(ZoneOffset.UTC)).param("pet", pet).update();
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slot is already booked", exception);
        }
        return appointment;
    }

    List<Appointment> appointments(String staff) {
        if (!schedule.exists(staff)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown staff member");
        }
        return jdbc.sql("""
                SELECT id, staff_id, slot_start, pet_name FROM appointment
                WHERE staff_id = :staff ORDER BY slot_start
                """)
                .param("staff", staff)
                .query((row, index) -> new Appointment(row.getObject("id", UUID.class),
                        row.getString("staff_id"), row.getObject("slot_start", OffsetDateTime.class).toInstant(),
                        row.getString("pet_name"))).list();
    }

    void cancel(UUID id) {
        jdbc.sql("DELETE FROM appointment WHERE id = :id").param("id", id).update();
    }

    record Appointment(UUID id, String staff, Instant start, String pet) {}
}
