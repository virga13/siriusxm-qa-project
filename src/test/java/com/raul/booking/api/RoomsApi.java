package com.raul.booking.api;

import com.raul.booking.context.ScenarioContext;
import io.restassured.response.Response;

public class RoomsApi extends BaseApi {

    public RoomsApi(ScenarioContext context) {
        super(context);
    }

    public Response getAllRooms() {
        return request().get("/rooms");
    }
}
