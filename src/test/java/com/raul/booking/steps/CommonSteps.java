package com.raul.booking.steps;

import com.raul.booking.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CommonSteps {
    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    /** Checks the status code of the last response; on failure, shows its body. */
    @Then("the response status is {int}")
    public void assertStatus(int expected) {
        Response response = context.getLastResponse();
        assertEquals(expected, response.statusCode(), () -> "HTTP status, response body: " + response.asString());
    }

    /** Checks the last response is the expected error. */
    @Then("the request is rejected with status {int} and the message {string}")
    public void assertRejected(int expectedStatus, String expectedMessage) {
        assertErrorResponse(context.getLastResponse(), expectedStatus, expectedMessage);
    }

    /** Checks the status code, the message and the 4 fields the spec requires in an error body. Also used by ConcurrencySteps. */
    static void assertErrorResponse(Response response, int expectedStatus, String expectedMessage) {
        assertEquals(expectedStatus, response.statusCode(), () -> "HTTP status, response body: " + response.asString());
        assertEquals(expectedStatus, response.jsonPath().getInt("status"), "status field in error body");
        assertEquals(expectedMessage, response.jsonPath().getString("message"), "message field in error body");
        assertNotNull(response.jsonPath().getString("timestamp"), "timestamp field in error body");
        assertNotNull(response.jsonPath().getString("error"), "error field in error body");
    }

    /** Compares the table's one row with the response body; other fields are ignored. "room/reservation" matches either word. */
    @Then("the room/reservation details are:")
    public void assertDetails(DataTable expectedTable) {
        Map<String, String> expected = expectedTable.asMaps().get(0);
        Map<String, Object> actual = context.getLastResponse().jsonPath().getMap("$");
        expected.forEach((field, expectedValue) ->
                assertEquals(expectedValue, String.valueOf(actual.get(field)), "field '" + field + "'"));
    }
}
