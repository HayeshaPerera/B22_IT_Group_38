@member01 @UI
Feature: Client registration and session controls

  @M01-UI-001
  Scenario: M01-UI-001 Registration displays five fields and masks passwords
    Given a guest opens client registration
    Then all five fields are visible and both passwords are masked

  @M01-UI-002
  Scenario: M01-UI-002 Successful registration redirects to login
    Given a guest opens client registration
    When the guest submits valid client details
    Then the guest sees registration confirmation on the login page
