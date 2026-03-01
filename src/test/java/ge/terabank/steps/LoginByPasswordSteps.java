package ge.terabank.steps;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static org.junit.jupiter.api.Assertions.*;

public class LoginByPasswordSteps {

    // Common header values (Postman collection)
    private static final String CHANNEL_ID         = "1000012";
    private static final String CULTURE_HEADER     = "ka";
    private static final String DEVICE_DESCRIPTION = "WINDOWS-10 CHROME";
    private static final String OS_TYPE            = "Windows";
    private static final String USER_AGENT         =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/142.0.0.0 Safari/537.36";
    private static final String SEC_CH_UA          =
            "\"Chromium\";v=\"142\", \"Brave\";v=\"142\", \"Not_A Brand\";v=\"99\"";
    private static final String ORIGIN             = "https://test-bb.terabank.ge";
    private static final String REFERER            = "https://test-bb.terabank.ge/";

    // JWT Device Token from Postman collection (Step 2)
    private static final String DEVICE_TOKEN =
            "eyJhbGciOiJodHRwOi8vd3d3LnczLm9yZy8yMDAxLzA0L3htbGRzaWctbW9yZSNyc2Etc2hhMjU2Iiwia2lkIjoiNEUx" +
            "QkU5QTNDN0Q0NzhDNTE4OThDNzUyMDExQzY2RDlFREMzRUVFOSIsInR5cCI6IkpXVCJ9.eyJDb25uZWN0ZWREZXZpY2Vj" +
            "ZCI6IjJlZDhiMGRmLWE4ZjYtNGQ2ZC05YjI4LTNlOTdmMDgxZjUwZSIsIkJhbmtBc3NpZ25lZElkIjoiMWMyMzJiYjAt" +
            "ZDZkNS00ZDY5LWIxMzItZjQ5MzRlYjg5NDhhIiwiRGV2aWNlQWRkVGltZVV0YyI6IlwiMjAyNS0wOC0wNFQwOTowNDo0" +
            "OC4zNTEwODQ3WlwiIiwibmJmIjoxNzYzOTE2NjA1LCJleHAiOjE3NjY1MDg2MDUsImlzcyI6ImViYW5raW5nLmdlIiwiYX" +
            "VkIjoiQ29ycG9yYXRlQ3VzdG9tZXJzIn0.quW3eGb8wkrKSbLET22NP0Q3omQemCsnx5ZGgeq1h7w6La2ThGTomJK9Qo" +
            "PUqoJ--26TSs88DzTQBtZqZrQfj4Egdv9rsW2KBStSHANJjjuXexEZhYWGKpNE_Gxju0qJSLJyonr34JRcLy8Rquvq2Zt" +
            "SNiDuFoLLt-qIaNEvaM80VJ8J7zxviBKSUQE78VL6O1nP0OB652brV6uiSWBgghpr2Mg6x4bpmru9VjgvVTsYhA-lMb4WY" +
            "fXuKaTKEyfEKSiZBfln3VN90nSaUb4E1ZOxRmk-sexCaiHNt0MaU1zArEbUoRqZI6BFok2HaTPoHbTEZCLl-BmgtzdBAKI94A";

    private String loginName;
    private String password;
    private RequestSpecification request;
    private Response response;

    @Before
    public void initRestAssured() {
        RestAssured.useRelaxedHTTPSValidation();
    }

    // -------------------------------------------------------------------------
    // Given steps
    // -------------------------------------------------------------------------

    @Given("Terabank API-ის base URL არის {string}")
    public void setBaseUrl(String baseUrl) {
        RestAssured.baseURI = baseUrl;
    }

    @And("მომხმარებლის სახელია {string} და პაროლია {string}")
    public void setCredentials(String loginName, String password) {
        this.loginName = loginName;
        this.password  = password;
    }

    @Given("მომზადებულია სტანდარტული browser headers")
    public void prepareStandardHeaders() {
        request = RestAssured
                .given()
                    .log().all()
                    .contentType(ContentType.JSON)
                    .header("Accept",              "application/json, text/plain, */*")
                    .header("Accept-Language",     "en-US,en;q=0.7")
                    .header("Connection",          "keep-alive")
                    .header("Origin",              ORIGIN)
                    .header("Referer",             REFERER)
                    .header("Sec-Fetch-Dest",      "empty")
                    .header("Sec-Fetch-Mode",      "cors")
                    .header("Sec-Fetch-Site",      "same-site")
                    .header("Sec-GPC",             "1")
                    .header("User-Agent",          USER_AGENT)
                    .header("sec-ch-ua",           SEC_CH_UA)
                    .header("sec-ch-ua-mobile",    "?0")
                    .header("sec-ch-ua-platform",  "\"Windows\"")
                    .header("X-Bank-ChannelId",          CHANNEL_ID)
                    .header("X-Bank-Culture",            CULTURE_HEADER)
                    .header("X-Bank-DeviceDescription",  DEVICE_DESCRIPTION)
                    .header("X-Bank-DeviceId",           "")
                    .header("X-Bank-IsStrongAuthRequest","true")
                    .header("X-Bank-OsType",             OS_TYPE)
                    .header("X-Bank-UserAgent",          USER_AGENT)
                    .header("X-Bank-UserIp",             "");
    }

    @And("X-Bank-SendOtp header-ი არის {string}")
    public void setSendOtp(String value) {
        request = request.header("X-Bank-SendOtp", value);
    }

    @And("X-Bank-DeviceToken header-ი ცარიელია")
    public void setEmptyDeviceToken() {
        request = request.header("X-Bank-DeviceToken", "");
    }

    @And("X-Bank-GetAuthMethod header-ი არის {string}")
    public void setGetAuthMethod(String value) {
        request = request.header("X-Bank-GetAuthMethod", value);
    }

    @And("X-Bank-DeviceToken header-ი არის Postman-იდან JWT ტოკენი")
    public void setJwtDeviceToken() {
        request = request.header("X-Bank-DeviceToken", DEVICE_TOKEN);
    }

    @And("X-Bank-Otp header-ი არის {string}")
    public void setOtp(String otp) {
        request = request.header("X-Bank-Otp", otp);
    }

    // -------------------------------------------------------------------------
    // When steps
    // -------------------------------------------------------------------------

    @When("POST მოთხოვნა გაიგზავნება {string} endpoint-ზე {string} culture-ით")
    public void sendPostRequest(String path, String culture) {
        String body = String.format("{\"loginName\": \"%s\", \"password\": \"%s\"}", loginName, password);

        response = request
                .queryParam("Culture", culture)
                .body(body)
                .when()
                    .post(path)
                .then()
                    .log().all()
                    .extract()
                    .response();

        System.out.println("Status Code : " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());
    }

    // -------------------------------------------------------------------------
    // Then steps
    // -------------------------------------------------------------------------

    @Then("სტატუს კოდი უნდა იყოს 200 ან 202")
    public void assertStatus200Or202() {
        int status = response.getStatusCode();
        assertTrue(
                status == 200 || status == 202,
                "მოსალოდნელი იყო 200 ან 202, მივიღე: " + status
        );
    }

    @Then("სტატუს კოდი უნდა იყოს 200")
    public void assertStatus200() {
        assertEquals(200, response.getStatusCode(),
                "OTP ვერიფიკაცია ვერ მოხდა, სტატუსი: " + response.getStatusCode());
    }
}
