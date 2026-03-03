package ge.terabank.hooks;

import ge.terabank.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;

/**
 * Cucumber Before/After hooks.
 *
 * PicoContainer injects the same {@link ScenarioContext} instance that is
 * shared with the step-definition classes in the same scenario.
 */
public class TestHooks {

    private final ScenarioContext ctx;

    public TestHooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        System.out.println("\n========================================");
        System.out.println("START: " + scenario.getName());
        System.out.println("Tags : " + scenario.getSourceTagNames());
        System.out.println("========================================");

        // Ensure SSL relaxation is active for every scenario
        RestAssured.useRelaxedHTTPSValidation();
    }

    @After
    public void afterScenario(Scenario scenario) {
        if (ctx.getLastResponse() != null) {
            System.out.println("Last HTTP status : " + ctx.getLastResponse().getStatusCode());
        }
        System.out.println("FINISH: " + scenario.getName() + " → " + scenario.getStatus());
        System.out.println("========================================\n");
    }
}
