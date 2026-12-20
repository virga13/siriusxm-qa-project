package com.raul.booking.steps;

import com.raul.booking.context.ScenarioContext;
import io.cucumber.java.en.Then;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommonSteps {
    private final ScenarioContext context;

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the response status is {int}")
    public void assertStatus(int expected) {
        assertEquals(expected, context.getLastResponse().statusCode());
    }
}