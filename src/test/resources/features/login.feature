# ============================================================================
# Feature: Terabank LoginByPassword API
# Terabank ინტერნეტ-ბანკის ავტორიზაცია ორ-ეტაპიანი LoginByPassword API-ით.
#
# Step 1: POST /api/Auth/LoginByPassword  (X-Bank-SendOtp: true)
#         → სერვერი აგზავნის OTP-ს დარეგისტრირებულ ნომერზე
#
# Step 2: POST /api/Auth/LoginByPassword  (X-Bank-Otp: <code>)
#         → OTP-ის გადამოწმება და access-token-ის მიღება
# ============================================================================

@terabank @login
Feature: Terabank LoginByPassword - Two-Step Authentication

  Background:
    Given the API base URL is "https://tst-bbgw.terabank.ge"
    And the culture is "ka"

  # --------------------------------------------------------------------------
  # Step 1 – OTP-ის გაგზავნა (Send OTP)
  # --------------------------------------------------------------------------

  @smoke @step1 @sendOtp
  Scenario: Step 1 - Trigger OTP dispatch with valid credentials
    Given I have credentials with loginName "nukiko" and password "123456"
    And I configure Step 1 headers to send OTP
    When I POST to login endpoint "/api/Auth/LoginByPassword"
    Then the response status should be 200 or 202
    And the response body should not be empty

  # --------------------------------------------------------------------------
  # Step 2 – OTP-ის გადამოწმება (Verify OTP)
  # --------------------------------------------------------------------------

  @regression @step2 @verifyOtp
  Scenario: Step 2 - Verify OTP and obtain authentication token
    Given I have credentials with loginName "nukiko" and password "123456"
    And I configure Step 2 headers with OTP "000000"
    When I POST to login endpoint "/api/Auth/LoginByPassword"
    Then the response status should be 200
    And the response body should not be empty

  # --------------------------------------------------------------------------
  # Negative test – არასწორი პაროლი (Invalid Password)
  # --------------------------------------------------------------------------

  @negative @step1
  Scenario: Step 1 - Attempt login with invalid password
    Given I have credentials with loginName "nukiko" and password "wrong_pass"
    And I configure Step 1 headers to send OTP
    When I POST to login endpoint "/api/Auth/LoginByPassword"
    Then the response status should not be 200
