package ge.terabank.context;

import io.restassured.response.Response;

/**
 * Shared context that is injected into every step-definition class via
 * PicoContainer (cucumber-picocontainer). A fresh instance is created for
 * each Cucumber scenario, so there is no state leakage between scenarios.
 */
public class ScenarioContext {

    // ---- API configuration ------------------------------------------------
    private String baseUrl;
    private String culture;

    // ---- Credentials ------------------------------------------------------
    private String loginName;
    private String password;

    // ---- Step-specific data -----------------------------------------------
    /** 1 = Send-OTP step,  2 = Verify-OTP step */
    private int step;
    private String otpCode;

    // ---- Response ---------------------------------------------------------
    private Response lastResponse;

    // =====================================================================
    // Getters / Setters
    // =====================================================================

    public String getBaseUrl()               { return baseUrl; }
    public void   setBaseUrl(String v)       { this.baseUrl = v; }

    public String getCulture()               { return culture; }
    public void   setCulture(String v)       { this.culture = v; }

    public String getLoginName()             { return loginName; }
    public void   setLoginName(String v)     { this.loginName = v; }

    public String getPassword()              { return password; }
    public void   setPassword(String v)      { this.password = v; }

    public int    getStep()                  { return step; }
    public void   setStep(int v)             { this.step = v; }

    public String getOtpCode()               { return otpCode; }
    public void   setOtpCode(String v)       { this.otpCode = v; }

    public Response getLastResponse()        { return lastResponse; }
    public void     setLastResponse(Response v) { this.lastResponse = v; }
}
