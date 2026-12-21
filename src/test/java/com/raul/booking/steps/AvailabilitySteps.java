package com.raul.booking.steps;

import com.raul.booking.api.RoomsApi;
import com.raul.booking.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AvailabilitySteps {

    private final ScenarioContext context;
    private final RoomsApi roomsApi;

    public AvailabilitySteps(ScenarioContext context, RoomsApi roomsApi) {
        this.context = context;
        this.roomsApi = roomsApi;
    }

    /** Asks whether the room is free for the slot. */
    @When("the employee checks if room {long} is available from {string} to {string}")
    public void checkAvailability(long roomId, String start, String end) {
        context.setLastResponse(roomsApi.checkAvailability(roomId, start, end));
    }

    /** Checks the availability response is for this room and says "available" or "unavailable". */
    @Then("room {long} is reported as {word}")
    public void assertAvailability(long roomId, String result) {
        boolean expectedAvailable = switch (result) {
            case "available" -> true;
            case "unavailable" -> false;
            default -> throw new IllegalArgumentException("Use 'available' or 'unavailable', not: " + result);
        };
        Response response = context.getLastResponse();
        assertEquals(roomId, response.jsonPath().getLong("roomId"), "roomId");
        assertEquals(expectedAvailable, response.jsonPath().getBoolean("available"), "available");
    }
}
