# PetCare Booking

Spring Boot and JDBC appointment API with two packages: staff scheduling and bookings. Appointment times are 30-minute slots on weekdays from 09:00 to 17:00 UTC. A database constraint guarantees one appointment per staff member and slot. Deleting a booking releases its slot and is safe to repeat.

With Java 21, Maven and Docker Compose, run `docker compose up -d` and then `mvn spring-boot:run`. The app runs at localhost:8080 and the local database on port 5434. Use `mvn test` for the H2 integration suite.

```sh
curl -s http://localhost:8080/api/staff
curl -s -X POST http://localhost:8080/api/appointments \
  -H 'Content-Type: application/json' \
  -d '{"staff":"VET-01","start":"2099-01-05T09:00:00Z","pet":"Miso"}'
```

List bookings at `GET /api/staff/VET-01/appointments` and release a slot with `DELETE /api/appointments/{id}`.

The module boundaries were inspired by [Spring PetClinic Modulith](https://github.com/spring-petclinic/spring-petclinic-modulith). This MVP uses fixed clinic hours and an independent implementation. Appointment reminders and Spring Modulith architecture verification are future extensions.

## Copyright

© 2026 Oussama EL ISMAILI. This notice applies to the original source code and documentation in this repository.
