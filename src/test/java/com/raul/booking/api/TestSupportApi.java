package com.raul.booking.api;

import com.raul.booking.context.ScenarioContext;
import io.restassured.response.Response;

public class TestSupportApi extends BaseApi {

    public TestSupportApi(ScenarioContext context) {
        super(context);
    }

    public Response reset() {
        return request().post("/test/reset");
    }
}
