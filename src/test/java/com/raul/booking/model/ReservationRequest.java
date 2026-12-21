package com.raul.booking.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * The body of POST /api/reservations. Jackson turns it into JSON.
 * The times are Strings so a test can send any offset or an invalid value.
 * A null field is left out of the JSON, so a test can send a booking with a required field missing.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReservationRequest(Long roomId, String employeeEmail, String startTime, String endTime) {
}
