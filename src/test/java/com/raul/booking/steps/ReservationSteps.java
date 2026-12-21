package com.raul.booking.steps;

import com.raul.booking.api.ReservationsApi;
import com.raul.booking.context.ScenarioContext;
import com.raul.booking.model.ReservationRequest;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReservationSteps {

    private final ScenarioContext context;
    private final ReservationsApi reservationsApi;

    public ReservationSteps(ScenarioContext context, ReservationsApi reservationsApi) {
        this.context = context;
        this.reservationsApi = reservationsApi;
    }

    /** Sends a booking and keeps the response; on 201, remembers its ID as "the reservation". */
    @When("{string} books room {long} from {string} to {string}")
    public void book(String email, long roomId, String start, String end) {
        Response response = reservationsApi.create(new ReservationRequest(roomId, email, start, end));
        context.setLastResponse(response);
        if (response.statusCode() == 201) {
            context.setLastReservationId(response.jsonPath().getLong("id"));
        }
    }

    /** Setup: books a room and stops the scenario if the booking fails. */
    @Given("{string} has booked room {long} from {string} to {string}")
    public void hasBooked(String email, long roomId, String start, String end) {
        book(email, roomId, start, end);
        Response response = context.getLastResponse();
        assertEquals(201, response.statusCode(), () -> "setup booking failed, response body: " + response.asString());
    }

    /** Check: books a room and requires it to be accepted (201). */
    @Then("{string} can book room {long} from {string} to {string}")
    public void canBook(String email, long roomId, String start, String end) {
        book(email, roomId, start, end);
        Response response = context.getLastResponse();
        assertEquals(201, response.statusCode(), () -> "booking should be accepted, response body: " + response.asString());
    }

    /** Gets one reservation by ID. */
    @When("the employee requests reservation {long}")
    public void requestReservation(long id) {
        context.setLastResponse(reservationsApi.getById(id));
    }

    /** Sends a valid booking with one field left out of the JSON. */
    @When("an otherwise valid booking is sent without the {string} field")
    public void bookWithoutField(String field) {
        String email = "alice@example.com";
        String start = "2030-06-10T10:00:00Z";
        String end = "2030-06-10T11:00:00Z";
        ReservationRequest request = switch (field) {
            case "roomId" -> new ReservationRequest(null, email, start, end);
            case "employeeEmail" -> new ReservationRequest(1L, null, start, end);
            case "startTime" -> new ReservationRequest(1L, email, null, end);
            case "endTime" -> new ReservationRequest(1L, email, start, null);
            default -> throw new IllegalArgumentException("Unknown booking field: " + field);
        };
        context.setLastResponse(reservationsApi.create(request));
    }

    // The checks below read data with their own requests and never overwrite the response under test.

    /** Looks up "the reservation" by ID and checks it equals the last response. */
    @Then("the same reservation is returned when it is looked up by ID")
    public void assertLookupReturnsSameReservation() {
        Map<String, Object> expected = context.getLastResponse().jsonPath().getMap("$");
        Response lookup = reservationsApi.getById(context.getLastReservationId());
        assertEquals(200, lookup.statusCode(), () -> "lookup status, response body: " + lookup.asString());
        assertEquals(expected, lookup.jsonPath().getMap("$"), "reservation returned by the lookup");
    }

    /** Checks the reservation list includes the reservation from the last response. */
    @Then("the reservation list contains the same reservation")
    public void assertListContainsSameReservation() {
        Map<String, Object> expected = context.getLastResponse().jsonPath().getMap("$");
        List<Map<String, Object>> all = reservationsApi.getAll().jsonPath().getList("$");
        assertTrue(all.contains(expected), "reservation list " + all + " does not contain " + expected);
    }

    /** Counts the room's ACTIVE reservations. "reservation(s)" matches both singular and plural. */
    @Then("room {long} has {int} active reservation(s)")
    public void assertActiveReservations(long roomId, int expected) {
        List<Map<String, Object>> all = reservationsApi.getAll().jsonPath().getList("$");
        long active = all.stream()
                .filter(r -> String.valueOf(roomId).equals(String.valueOf(r.get("roomId"))))
                .filter(r -> "ACTIVE".equals(r.get("status")))
                .count();
        assertEquals(expected, active, "active reservations in room " + roomId + ", all reservations: " + all);
    }

    /** Checks there are this many reservations and no ID repeats. */
    @Then("the {int} reservations have different IDs")
    public void assertUniqueIds(int expectedCount) {
        List<Object> ids = reservationsApi.getAll().jsonPath().getList("id");
        assertEquals(expectedCount, ids.size(), "number of reservations, IDs: " + ids);
        assertEquals(expectedCount, new HashSet<>(ids).size(), "reservation IDs are not unique: " + ids);
    }

    /** Checks the reservation list is empty. */
    @Then("no reservation has been created")
    public void assertNoReservations() {
        List<Object> all = reservationsApi.getAll().jsonPath().getList("$");
        assertTrue(all.isEmpty(), "expected no reservations, but found: " + all);
    }
}
