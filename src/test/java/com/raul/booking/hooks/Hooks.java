package com.raul.booking.hooks;

import com.raul.booking.api.TestSupportApi;
import com.raul.booking.config.TestConfig;
import com.raul.booking.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Hooks {

    private final TestSupportApi testSupportApi;
    private final ScenarioContext context;

    public Hooks(TestSupportApi testSupportApi, ScenarioContext context) {
        this.testSupportApi = testSupportApi;
        this.context = context;
    }

    @Before
    public void resetTestData() {
        Response response = sendReset();
        assertEquals(200, response.statusCode(), () -> "test data reset failed, response body: " + response.asString());
    }

    @After
    public void attachHttpLogOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.attach(context.getHttpLog(), "text/plain", "HTTP requests and responses");
        }
    }

    private Response sendReset() {
        try {
            return testSupportApi.reset();
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot reach the API at " + TestConfig.baseUrl() + ". Is the application running?", e);
        }
    }
}
