package com.raul.booking.api;

import com.raul.booking.context.ScenarioContext;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

public class RoomsApi extends BaseApi {

    public RoomsApi(ScenarioContext context) {
        super(context);
    }

    public Response getAllRooms() {
        return request().get("/rooms");
    }

    public Response getRoom(long id) {
        return request().get("/rooms/{id}", id);
    }

    public Response checkAvailability(long roomId, String startTime, String endTime) {
        return request()
                .queryParam("startTime", startTime)
                .queryParam("endTime", endTime)
                .get("/rooms/{id}/availability", roomId);
    }

    public Response tryToChange(Method method, String path) {
        RequestSpecification spec = request();
        if (method != Method.DELETE) {
            spec.contentType(ContentType.JSON).body(Map.of("name", "Test room", "capacity", 2, "location", "Floor 9"));
        }
        return spec.request(method, path);
    }
}
