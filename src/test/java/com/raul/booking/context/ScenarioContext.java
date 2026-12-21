package com.raul.booking.context;

import io.restassured.response.Response;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class ScenarioContext {

    private Response lastResponse;
    private Long lastReservationId;

    private final ByteArrayOutputStream httpLog = new ByteArrayOutputStream();
    private final PrintStream httpLogStream = new PrintStream(httpLog, true, StandardCharsets.UTF_8);

    public Response getLastResponse() {
        return lastResponse;
    }

    public void setLastResponse(Response lastResponse) {
        this.lastResponse = lastResponse;
    }

    public long getLastReservationId() {
        if (lastReservationId == null) {
            throw new IllegalStateException(
                    "No reservation was booked earlier in this scenario, so there is no \"the reservation\" to use");
        }
        return lastReservationId;
    }

    public void setLastReservationId(Long lastReservationId) {
        this.lastReservationId = lastReservationId;
    }

    public PrintStream getHttpLogStream() {
        return httpLogStream;
    }

    public String getHttpLog() {
        return httpLog.toString(StandardCharsets.UTF_8);
    }
}