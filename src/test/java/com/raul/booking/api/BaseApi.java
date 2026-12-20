package com.raul.booking.api;

import com.raul.booking.config.TestConfig;
import com.raul.booking.context.ScenarioContext;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.io.PrintStream;

import static io.restassured.RestAssured.given;

public abstract class BaseApi {

    private final ScenarioContext context;

    protected BaseApi(ScenarioContext context) {
        this.context = context;
    }

    protected RequestSpecification request() {
        PrintStream httpLog = context.getHttpLogStream();
        return given()
                .filter(new RequestLoggingFilter(httpLog))
                .filter(new ResponseLoggingFilter(httpLog))
                .baseUri(TestConfig.baseUrl())
                .basePath("/api")
                .accept(ContentType.JSON);
    }
}
