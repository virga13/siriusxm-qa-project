package com.raul.booking.steps;

import com.raul.booking.api.RoomsApi;
import com.raul.booking.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.Method;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class RoomSteps {

    private final ScenarioContext context;
    private final RoomsApi roomsApi;

    // PicoContainer creates and injects both objects automatically
    public RoomSteps(ScenarioContext context, RoomsApi roomsApi) {
        this.context = context;
        this.roomsApi = roomsApi;
    }

    /** Gets the list of all rooms. */
    @When("the employee requests the list of meeting rooms")
    public void requestRooms() {
        context.setLastResponse(roomsApi.getAllRooms());
    }

    /** Gets one room by ID. */
    @When("the employee requests room {long}")
    public void requestRoom(long id) {
        context.setLastResponse(roomsApi.getRoom(id));
    }

    /** Sends a POST, PUT or DELETE to a rooms path, trying to change the rooms. */
    @When("the employee sends a {word} request to {string}")
    public void tryToChangeRooms(String method, String path) {
        context.setLastResponse(roomsApi.tryToChange(Method.valueOf(method), path));
    }

    /** Checks the room list in the last response matches the table. */
    @Then("the employee sees exactly these rooms:")
    public void assertRooms(DataTable expectedTable) {
        assertRoomsMatch(context.getLastResponse(), expectedTable);
    }

    /** Gets the room list again and checks it still matches the table. */
    @Then("the room list still shows exactly these rooms:")
    public void assertRoomListUnchanged(DataTable expectedTable) {
        assertRoomsMatch(roomsApi.getAllRooms(), expectedTable);
    }

    /** Compares the rooms with the table, matched by ID so the list order doesn't matter; only the table's columns are compared. */
    private void assertRoomsMatch(Response response, DataTable expectedTable) {
        List<Map<String, String>> expectedRooms = expectedTable.asMaps();
        List<Map<String, Object>> actualRooms = response.jsonPath().getList("$");

        assertEquals(expectedRooms.size(), actualRooms.size(), "number of rooms");

        for (Map<String, String> expected : expectedRooms) {
            String id = expected.get("id");
            Map<String, Object> actual = actualRooms.stream()
                    .filter(room -> id.equals(String.valueOf(room.get("id"))))
                    .findFirst()
                    .orElse(null);
            assertNotNull(actual, "room with id " + id + " is missing from the response");

            expected.forEach((field, expectedValue) ->
                    assertEquals(expectedValue, String.valueOf(actual.get(field)),
                            "room " + id + ", field '" + field + "'"));
        }
    }
}
