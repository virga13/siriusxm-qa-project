package com.raul.booking.steps;

import com.raul.booking.api.RoomsApi;
import com.raul.booking.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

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

    @When("the employee requests the list of meeting rooms")
    public void requestRooms() {
        context.setLastResponse(roomsApi.getAllRooms());
    }

    /**
     * Compares the rooms in the response with the table, matched by id so the order of the list does not matter.
     * Only the columns present in the table are compared.
     */
    @Then("the employee sees exactly these rooms:")
    public void assertRooms(DataTable expectedTable) {
        List<Map<String, String>> expectedRooms = expectedTable.asMaps();
        List<Map<String, Object>> actualRooms = context.getLastResponse().jsonPath().getList("$");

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
