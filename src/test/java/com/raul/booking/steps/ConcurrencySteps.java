package com.raul.booking.steps;

import com.raul.booking.api.ReservationsApi;
import com.raul.booking.model.ReservationRequest;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Sends bookings from many threads at the same moment.
 * The responses live in this class: PicoContainer creates a new instance for every scenario, so they never leak.
 */
public class ConcurrencySteps {

    private final ReservationsApi reservationsApi;
    private final List<Response> responses = new ArrayList<>();

    public ConcurrencySteps(ReservationsApi reservationsApi) {
        this.reservationsApi = reservationsApi;
    }

    /** Every employee books the same slot, all at once. */
    @When("{int} employees book room {long} from {string} to {string} at the same time")
    public void bookTheSameSlotAtTheSameTime(int employees, long roomId, String start, String end) throws Exception {
        List<ReservationRequest> requests = new ArrayList<>();
        for (int i = 1; i <= employees; i++) {
            requests.add(new ReservationRequest(roomId, "employee" + i + "@example.com", start, end));
        }
        sendAtTheSameTime(requests);
    }

    /** Every employee books a slot shifted by the given minutes from the previous one, all at once. */
    @When("{int} employees book room {long} from {string} to {string} at the same time, each slot {int} minute(s) later than the one before")
    public void bookShiftedSlotsAtTheSameTime(int employees, long roomId, String start, String end, int minutesApart) throws Exception {
        OffsetDateTime firstStart = OffsetDateTime.parse(start);
        OffsetDateTime firstEnd = OffsetDateTime.parse(end);
        List<ReservationRequest> requests = new ArrayList<>();
        for (int i = 0; i < employees; i++) {
            long shift = (long) i * minutesApart;
            requests.add(new ReservationRequest(roomId, "employee" + (i + 1) + "@example.com",
                    ISO_OFFSET_DATE_TIME.format(firstStart.plusMinutes(shift)),
                    ISO_OFFSET_DATE_TIME.format(firstEnd.plusMinutes(shift))));
        }
        sendAtTheSameTime(requests);
    }

    /** Sends each request from its own thread, releases them together and keeps the responses. */
    private void sendAtTheSameTime(List<ReservationRequest> requests) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(requests.size());
        CountDownLatch startSignal = new CountDownLatch(1);
        try {
            List<Future<Response>> results = new ArrayList<>();
            for (ReservationRequest request : requests) {
                results.add(pool.submit(() -> {
                    startSignal.await();   // every thread waits here...
                    return reservationsApi.create(request);
                }));
            }
            startSignal.countDown();       // ...until all are released at once
            for (Future<Response> result : results) {
                responses.add(result.get(30, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /** Counts the accepted (201) bookings. */
    @Then("exactly {int} of the bookings is accepted")
    public void assertAccepted(int expected) {
        long accepted = responses.stream().filter(response -> response.statusCode() == 201).count();
        assertEquals(expected, accepted, () -> "accepted bookings, all status codes: " + statusCodes());
    }

    /** Checks every booking that wasn't accepted is the expected error. */
    @Then("all other bookings are rejected with status {int} and the message {string}")
    public void assertOthersRejected(int expectedStatus, String expectedMessage) {
        responses.stream()
                .filter(response -> response.statusCode() != 201)
                .forEach(response -> CommonSteps.assertErrorResponse(response, expectedStatus, expectedMessage));
    }

    /** The status codes of all responses, for failure messages. */
    private List<Integer> statusCodes() {
        return responses.stream().map(Response::statusCode).toList();
    }
}
