package com.raul.booking.hooks;

import com.raul.booking.api.TestSupportApi;
import com.raul.booking.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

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
        assertEquals(200, testSupportApi.reset().statusCode(), "test data reset failed");
    }

    @After
    public void attachHttpLogOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.attach(context.getHttpLog(), "text/plain", "HTTP requests and responses");
        }
    }
}
