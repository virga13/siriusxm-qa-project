package com.raul.booking.steps;

import com.raul.booking.api.ReservationsApi;
import com.raul.booking.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** "The reservation" means the one saved by the last successful booking (lastReservationId). */
public class CancellationSteps {

    private final ScenarioContext context;
    private final ReservationsApi reservationsApi;

    public CancellationSteps(ScenarioContext context, ReservationsApi reservationsApi) {
        this.context = context;
        this.reservationsApi = reservationsApi;
    }

    /** Cancels "the reservation". */
    @When("the employee cancels the reservation")
    public void cancelReservation() {
        context.setLastResponse(reservationsApi.cancel(context.getLastReservationId()));
    }

    /** Setup: cancels "the reservation" and stops the scenario if that fails. */
    @Given("the reservation has been cancelled")
    public void reservationHasBeenCancelled() {
        cancelReservation();
        Response response = context.getLastResponse();
        assertEquals(200, response.statusCode(), () -> "setup cancellation failed, response body: " + response.asString());
    }

    /** Cancels a reservation by ID, e.g. one that doesn't exist. */
    @When("the employee cancels reservation {long}")
    public void cancelReservationById(long id) {
        context.setLastResponse(reservationsApi.cancel(id));
    }
}
