package ge.terabank.tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Terabank - LoginByPassword API Automation Tests
 *
 * Step 1: Send OTP  - POST /api/Auth/LoginByPassword (X-Bank-SendOtp: true)
 * Step 2: Verify OTP - POST /api/Auth/LoginByPassword (X-Bank-Otp: <code>)
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Terabank LoginByPassword Tests")
public class LoginByPasswordTest {

    // Base configuration
    private static final String BASE_URL      = "https://tst-bbgw.terabank.ge";
    private static final String LOGIN_PATH    = "/api/Auth/LoginByPassword";
    private static final String CULTURE       = "ka";

    // Credentials
    private static final String LOGIN_NAME = "nukiko";
    private static final String PASSWORD   = "123456";

    // Common header values
    private static final String CHANNEL_ID          = "1000012";
    private static final String CULTURE_HEADER      = "ka";
    private static final String DEVICE_DESCRIPTION  = "WINDOWS-10 CHROME";
    private static final String DEVICE_ID           = "";
    private static final String OS_TYPE             = "Windows";
    private static final String USER_AGENT          =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/142.0.0.0 Safari/537.36";
    private static final String SEC_CH_UA           =
            "\"Chromium\";v=\"142\", \"Brave\";v=\"142\", \"Not_A Brand\";v=\"99\"";
    private static final String ORIGIN              = "https://test-bb.terabank.ge";
    private static final String REFERER             = "https://test-bb.terabank.ge/";

    // Step 2 - Device token (JWT obtained after device registration)
    private static final String DEVICE_TOKEN =
            "eyJhbGciOiJodHRwOi8vd3d3LnczLm9yZy8yMDAxLzA0L3htbGRzaWctbW9yZSNyc2Etc2hhMjU2IiwiaWQiOiI" +
            "0RTFCRTVBM0M3RDQ3OEM1MTg5OEM3NTIwMTFDNjZEOUVEQzNFRUU5IiwidHlwIjoiSldUIn0.eyJDb25uZWN0ZWREZX" +
            "ZpY2VJZCI6IjJlZDhiMGRmLWE4ZjYtNGQ2ZC05YjI4LTNlOTdmMDgxZjUwZSIsIkJhbmtBc3NpZ25lZElkIjoiMWMy" +
            "MzJiYjAtZDZkNS00ZDY5LWIxMzItZjQ5MzRlYjg5NDhhIiwiRGV2aWNlQWRkVGltZVV0YyI6IlwiMjAyNS0wOC0wNF" +
            "QwOTowNDo0OC4zNTEwODQ3WlwiIiwibmJmIjoxNzYzOTE2NjA1LCJleHAiOjE3NjY1MDg2MDUsImlzcyI6ImViYW5ra" +
            "W5nLmdlIiwiYXVkIjoiQ29ycG9yYXRlQ3VzdG9tZXJzIn0.quW3eGb8wkrKSbLET22NP0Q3omQemCsnx5ZGgeq1h7w6" +
            "La2ThGTomJK9QoPUqoJ--26TSs88DzTQBtZqZrQfj4Egdv9rsW2KBStSHANJjjuXexEZhYWGKpNE_Gxju0qJSLJyonr" +
            "34JRcLy8Rquvq2ZtSNiDuFoLLt-qIaNEvaM80VJ8J7zxviBKSUQE78VL6O1nP0OB652brV6uiSWBgghpr2Mg6x4bpmr" +
            "u9VjgvVTsYhA-lMb4WYfXuKaTKEyfEKSiZBfln3VN90nSaUb4E1ZOxRmk-sexCaiHNt0MaU1zArEbUoRqZI6BFok2Ha" +
            "TPoHbTEZCLl-BmgtzdBAKI94A";

    // OTP for step 2 (in test environment usually a static/bypass code)
    private static final String OTP_CODE = "000000";

    // Shared request body
    private static final String REQUEST_BODY = String.format(
            "{\"loginName\": \"%s\", \"password\": \"%s\"}", LOGIN_NAME, PASSWORD);

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.useRelaxedHTTPSValidation(); // Bypass SSL verification for test env
    }

    // -------------------------------------------------------------------------
    // Step 1 - Send OTP
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @DisplayName("LoginByPassword - Step 1: Send OTP")
    void testLoginByPasswordSendOtp() {
        Response response = RestAssured
                .given()
                    .log().all()
                    .contentType(ContentType.JSON)
                    .queryParam("Culture", CULTURE)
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
                    // Bank-specific headers
                    .header("X-Bank-ChannelId",          CHANNEL_ID)
                    .header("X-Bank-Culture",            CULTURE_HEADER)
                    .header("X-Bank-DeviceDescription",  DEVICE_DESCRIPTION)
                    .header("X-Bank-DeviceId",           DEVICE_ID)
                    .header("X-Bank-DeviceToken",        "")
                    .header("X-Bank-GetAuthMethod",      "false")
                    .header("X-Bank-IsStrongAuthRequest","true")
                    .header("X-Bank-OsType",             OS_TYPE)
                    .header("X-Bank-SendOtp",            "true")   // <-- OTP trigger
                    .header("X-Bank-UserAgent",          USER_AGENT)
                    .header("X-Bank-UserIp",             "")
                    .body(REQUEST_BODY)
                .when()
                    .post(LOGIN_PATH)
                .then()
                    .log().all()
                    .extract()
                    .response();

        System.out.println("Step 1 Status Code : " + response.getStatusCode());
        System.out.println("Step 1 Response Body: " + response.getBody().asString());

        // The API may return 200 (success) or 202 (OTP sent / pending verification)
        int statusCode = response.getStatusCode();
        assertTrue(
                statusCode == 200 || statusCode == 202,
                "Expected 200 or 202 but got: " + statusCode
        );
    }

    // -------------------------------------------------------------------------
    // Step 2 - Verify OTP
    // -------------------------------------------------------------------------

    @Test
    @Order(2)
    @DisplayName("LoginByPassword - Step 2: Verify OTP")
    void testLoginByPasswordVerifyOtp() {
        Response response = RestAssured
                .given()
                    .log().all()
                    .contentType(ContentType.JSON)
                    .queryParam("Culture", CULTURE)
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
                    // Bank-specific headers
                    .header("X-Bank-ChannelId",          CHANNEL_ID)
                    .header("X-Bank-Culture",            CULTURE_HEADER)
                    .header("X-Bank-DeviceDescription",  DEVICE_DESCRIPTION)
                    .header("X-Bank-DeviceId",           DEVICE_ID)
                    .header("X-Bank-DeviceToken",        DEVICE_TOKEN)  // <-- JWT token
                    .header("X-Bank-IsStrongAuthRequest","true")
                    .header("X-Bank-OsType",             OS_TYPE)
                    .header("X-Bank-Otp",                OTP_CODE)      // <-- OTP code
                    .header("X-Bank-UserAgent",          USER_AGENT)
                    .header("X-Bank-UserIp",             "")
                    .body(REQUEST_BODY)
                .when()
                    .post(LOGIN_PATH)
                .then()
                    .log().all()
                    .extract()
                    .response();

        System.out.println("Step 2 Status Code : " + response.getStatusCode());
        System.out.println("Step 2 Response Body: " + response.getBody().asString());

        // Successful authentication should return 200
        assertEquals(200, response.getStatusCode(),
                "OTP verification failed with status: " + response.getStatusCode());
    }
}
