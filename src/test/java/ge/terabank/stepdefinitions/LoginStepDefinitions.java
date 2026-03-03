package ge.terabank.stepdefinitions;

import ge.terabank.context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions for the Terabank LoginByPassword feature.
 *
 * PicoContainer injects a fresh {@link ScenarioContext} for every scenario,
 * so state is automatically isolated between test runs.
 */
public class LoginStepDefinitions {

    // ---- Constants shared across both steps --------------------------------

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/142.0.0.0 Safari/537.36";

    private static final String SEC_CH_UA =
            "\"Chromium\";v=\"142\", \"Brave\";v=\"142\", \"Not_A Brand\";v=\"99\"";

    private static final String ORIGIN  = "https://test-bb.terabank.ge";
    private static final String REFERER = "https://test-bb.terabank.ge/";

    /**
     * Device token (JWT) that must be present in Step-2 requests.
     * In a real project this would be stored in a config file or
     * retrieved dynamically from a prior device-registration call.
     */
    private static final String DEVICE_TOKEN =
            "eyJhbGciOiJodHRwOi8vd3d3LnczLm9yZy8yMDAxLzA0L3htbGRzaWctbW9yZSNyc2Etc2hhMjU2Iiwia2lkIjoiNEUxQkU5QTNDN0Q0NzhDNTE4OThDNzUyMDExQzY2RDlFREMzRUVFOSIsInR5cCI6IkpXVCJ9" +
            ".eyJDb25uZWN0ZWREZXZpY2VJZCI6IjJlZDhiMGRmLWE4ZjYtNGQ2ZC05YjI4LTNlOTdmMDgxZjUwZSIsIkJhbmtBc3NpZ25lZElkIjoiMWMyMzJiYjAtZDZkNS00ZDY5LWIxMzItZjQ5MzRlYjg5NDhhIiwiRGV2aWNlQWRkVGltZVV0YyI6IlwiMjAyNS0wOC0wNFQwOTowNDo0OC4zNTEwODQ3WlwiIiwibmJmIjoxNzYzOTE2NjA1LCJleHAiOjE3NjY1MDg2MDUsImlzcyI6ImViYW5raW5nLmdlIiwiYXVkIjoiQ29ycG9yYXRlQ3VzdG9tZXJzIn0" +
            ".quW3eGb8wkrKSbLET22NP0Q3omQemCsnx5ZGgeq1h7w6La2ThGTomJK9QoPUqoJ--26TSs88DzTQBtZqZrQfj4Egdv9rsW2KBStSHANJjjuXexEZhYWGKpNE_Gxju0qJSLJyonr34JRcLy8Rquvq2ZtSNiDuFoLLt-qIaNEvaM80VJ8J7zxviBKSUQE78VL6O1nP0OB652brV6uiSWBgghpr2Mg6x4bpmru9VjgvVTsYhA-lMb4WYfXuKaTKEyfEKSiZBfln3VN90nSaUb4E1ZOxRmk-sexCaiHNt0MaU1zArEbUoRqZI6BFok2HaTPoHbTEZCLl-BmgtzdBAKI94A";

    // ---- Injected shared state ---------------------------------------------

    private final ScenarioContext ctx;

    /** PicoContainer calls this constructor and injects the shared context. */
    public LoginStepDefinitions(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // =========================================================================
    // Given steps
    // =========================================================================

    @Given("the API base URL is {string}")
    public void setBaseUrl(String baseUrl) {
        ctx.setBaseUrl(baseUrl);
        RestAssured.baseURI = baseUrl;
        RestAssured.useRelaxedHTTPSValidation();
    }

    @And("the culture is {string}")
    public void setCulture(String culture) {
        ctx.setCulture(culture);
    }

    @Given("I have credentials with loginName {string} and password {string}")
    public void setCredentials(String loginName, String password) {
        ctx.setLoginName(loginName);
        ctx.setPassword(password);
    }

    /**
     * Prepares context for Step 1 (OTP trigger).
     * Headers: X-Bank-SendOtp=true, X-Bank-GetAuthMethod=false, empty device token.
     */
    @And("I configure Step 1 headers to send OTP")
    public void configureStep1Headers() {
        ctx.setStep(1);
    }

    /**
     * Prepares context for Step 2 (OTP verification).
     * Headers: X-Bank-Otp=<code>, pre-registered device token.
     *
     * @param otp the OTP code received on the registered phone number
     */
    @And("I configure Step 2 headers with OTP {string}")
    public void configureStep2Headers(String otp) {
        ctx.setOtpCode(otp);
        ctx.setStep(2);
    }

    // =========================================================================
    // When steps
    // =========================================================================

    @When("I POST to login endpoint {string}")
    public void postToLoginEndpoint(String path) {
        String requestBody = String.format(
                "{\"loginName\": \"%s\", \"password\": \"%s\"}",
                ctx.getLoginName(), ctx.getPassword()
        );

        // ---- Build common headers -------------------------------------------
        RequestSpecification spec = RestAssured.given()
                .log().all()
                .contentType(ContentType.JSON)
                .queryParam("Culture", ctx.getCulture())
                // Standard browser headers
                .header("Accept",             "application/json, text/plain, */*")
                .header("Accept-Language",    "en-US,en;q=0.7")
                .header("Connection",         "keep-alive")
                .header("Origin",             ORIGIN)
                .header("Referer",            REFERER)
                .header("Sec-Fetch-Dest",     "empty")
                .header("Sec-Fetch-Mode",     "cors")
                .header("Sec-Fetch-Site",     "same-site")
                .header("Sec-GPC",            "1")
                .header("User-Agent",         USER_AGENT)
                .header("sec-ch-ua",          SEC_CH_UA)
                .header("sec-ch-ua-mobile",   "?0")
                .header("sec-ch-ua-platform", "\"Windows\"")
                // Bank-specific common headers
                .header("X-Bank-ChannelId",          "1000012")
                .header("X-Bank-Culture",            ctx.getCulture())
                .header("X-Bank-DeviceDescription",  "WINDOWS-10 CHROME")
                .header("X-Bank-DeviceId",           "")
                .header("X-Bank-IsStrongAuthRequest","true")
                .header("X-Bank-OsType",             "Windows")
                .header("X-Bank-UserAgent",          USER_AGENT)
                .header("X-Bank-UserIp",             "")
                .body(requestBody);

        // ---- Step-specific headers ------------------------------------------
        if (ctx.getStep() == 1) {
            // Step 1: trigger OTP dispatch
            spec = spec
                    .header("X-Bank-DeviceToken",   "")
                    .header("X-Bank-GetAuthMethod", "false")
                    .header("X-Bank-SendOtp",       "true");
        } else {
            // Step 2: submit OTP for verification
            spec = spec
                    .header("X-Bank-DeviceToken", DEVICE_TOKEN)
                    .header("X-Bank-Otp",         ctx.getOtpCode());
        }

        // ---- Send request and store response --------------------------------
        Response response = spec
                .when()
                    .post(path)
                .then()
                    .log().all()
                    .extract()
                    .response();

        ctx.setLastResponse(response);
    }

    // =========================================================================
    // Then steps
    // =========================================================================

    @Then("the response status should be {int} or {int}")
    public void verifyStatusOneOf(int expected1, int expected2) {
        int actual = ctx.getLastResponse().getStatusCode();
        assertTrue(
                actual == expected1 || actual == expected2,
                "Expected HTTP " + expected1 + " or " + expected2 + ", but got: " + actual
        );
    }

    @Then("the response status should be {int}")
    public void verifyStatus(int expected) {
        int actual = ctx.getLastResponse().getStatusCode();
        assertEquals(
                expected, actual,
                "Expected HTTP " + expected + ", but got: " + actual +
                "\nResponse body: " + ctx.getLastResponse().getBody().asString()
        );
    }

    @Then("the response status should not be {int}")
    public void verifyStatusNot(int unexpected) {
        int actual = ctx.getLastResponse().getStatusCode();
        assertNotEquals(
                unexpected, actual,
                "Expected status to differ from " + unexpected + ", but the request unexpectedly succeeded."
        );
    }

    @And("the response body should not be empty")
    public void verifyResponseBodyNotEmpty() {
        String body = ctx.getLastResponse().getBody().asString();
        assertFalse(body == null || body.isEmpty(), "Response body is empty");
    }
}
