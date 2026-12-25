package com.portfolio.petcare.schedule;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
public class StaffSchedule {
    private final JdbcClient jdbc;

    public StaffSchedule(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Staff> staff() {
        return jdbc.sql("SELECT id, name FROM staff ORDER BY id")
                .query((row, index) -> new Staff(row.getString("id"), row.getString("name"))).list();
    }

    public boolean exists(String id) {
        return jdbc.sql("SELECT id FROM staff WHERE id = :id")
                .param("id", id).query(String.class).optional().isPresent();
    }

    public boolean isBusinessSlot(Instant start) {
        var time = start.atOffset(ZoneOffset.UTC);
        int minute = time.getMinute();
        return time.getDayOfWeek().getValue() <= DayOfWeek.FRIDAY.getValue()
                && time.getHour() >= 9 && time.getHour() < 17
                && (minute == 0 || minute == 30)
                && time.getSecond() == 0 && time.getNano() == 0;
    }

    public record Staff(String id, String name) {}
}
