Feature: Terabank LoginByPassword
  როგორც Terabank-ის მომხმარებელი
  მინდა ვერიფიკაცია OTP-ით
  რათა უსაფრთხოდ შევიდე სისტემაში

  Background:
    Given Terabank API-ის base URL არის "https://tst-bbgw.terabank.ge"
    And მომხმარებლის სახელია "nukiko" და პაროლია "123456"

  Scenario: Step 1 - OTP-ის გაგზავნა (Send OTP)
    Given მომზადებულია სტანდარტული browser headers
    And X-Bank-SendOtp header-ი არის "true"
    And X-Bank-DeviceToken header-ი ცარიელია
    And X-Bank-GetAuthMethod header-ი არის "false"
    When POST მოთხოვნა გაიგზავნება "/api/Auth/LoginByPassword" endpoint-ზე "ka" culture-ით
    Then სტატუს კოდი უნდა იყოს 200 ან 202

  Scenario: Step 2 - OTP-ის დადასტურება (Verify OTP)
    Given მომზადებულია სტანდარტული browser headers
    And X-Bank-DeviceToken header-ი არის Postman-იდან JWT ტოკენი
    And X-Bank-Otp header-ი არის "000000"
    When POST მოთხოვნა გაიგზავნება "/api/Auth/LoginByPassword" endpoint-ზე "ka" culture-ით
    Then სტატუს კოდი უნდა იყოს 200
