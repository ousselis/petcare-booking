package com.portfolio.petcare;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:clinic;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password="})
@AutoConfigureMockMvc
class BookingApiTest {
    @Autowired MockMvc http;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;

    @BeforeEach
    void reset() {
        jdbc.update("DELETE FROM appointment");
    }

    @Test
    void cancelledSlotCanBeBookedAgain() throws Exception {
        var result = book("2099-01-05T09:00:00Z").andExpect(status().isCreated()).andReturn();
        String id = json.readTree(result.getResponse().getContentAsString()).get("id").asText();
        book("2099-01-05T09:00:00Z").andExpect(status().isConflict());
        http.perform(delete("/api/appointments/" + id)).andExpect(status().isNoContent());
        book("2099-01-05T09:00:00Z").andExpect(status().isCreated());
    }

    @Test
    void concurrentBookingsClaimOnlyOneSlot() throws Exception {
        var start = new CyclicBarrier(2);
        java.util.concurrent.Callable<Integer> request = () -> {
            start.await(5, TimeUnit.SECONDS);
            return book("2099-01-05T09:00:00Z").andReturn().getResponse().getStatus();
        };
        try (var threads = Executors.newFixedThreadPool(2)) {
            var first = threads.submit(request);
            var second = threads.submit(request);
            assertThat(new int[] {first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(201, 409);
        }
    }

    @Test
    void rejectsTimesBetweenSlots() throws Exception {
        book("2099-01-05T09:10:00Z").andExpect(status().isBadRequest());
    }

    private ResultActions book(String start) throws Exception {
        return http.perform(post("/api/appointments").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"staff":"VET-01","start":"%s","pet":"Miso"}
                        """.formatted(start)));
    }
}
