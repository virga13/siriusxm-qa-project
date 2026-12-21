package com.raul.booking.api;

import com.raul.booking.context.ScenarioContext;
import com.raul.booking.model.ReservationRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class ReservationsApi extends BaseApi {

    public ReservationsApi(ScenarioContext context) {
        super(context);
    }

    public Response create(ReservationRequest body) {
        return request().contentType(ContentType.JSON).body(body).post("/reservations");
    }

    public Response getById(long id) {
        return request().get("/reservations/{id}", id);
    }

    public Response getAll() {
        return request().get("/reservations");
    }

    public Response cancel(long id) {
        return request().post("/reservations/{id}/cancel", id);
    }
}
