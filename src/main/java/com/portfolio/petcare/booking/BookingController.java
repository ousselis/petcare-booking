package com.portfolio.petcare.booking;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.portfolio.petcare.schedule.StaffSchedule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class BookingController {
    private final StaffSchedule schedule;
    private final BookingService bookings;

    BookingController(StaffSchedule schedule, BookingService bookings) {
        this.schedule = schedule;
        this.bookings = bookings;
    }

    @GetMapping("/staff")
    List<StaffSchedule.Staff> staff() {
        return schedule.staff();
    }

    @GetMapping("/staff/{id}/appointments")
    List<BookingService.Appointment> appointments(@PathVariable String id) {
        return bookings.appointments(id);
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    BookingService.Appointment book(@Valid @RequestBody Booking request) {
        return bookings.book(request.staff(), request.start(), request.pet());
    }

    @DeleteMapping("/appointments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable UUID id) {
        bookings.cancel(id);
    }

    record Booking(@NotBlank String staff, @NotNull Instant start, @NotBlank @Size(max = 80) String pet) {}
}
