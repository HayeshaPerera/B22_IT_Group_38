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

  @M01-UI-003
  Scenario: M01-UI-003 Full name is required
    Given a guest opens client registration
    When the guest submits the form with fullName set to ""
    Then a red fullName error reads "Full name is required" on the registration form

  @M01-UI-004
  Scenario: M01-UI-004 Full name must be between 2 and 50 characters
    Given a guest opens client registration
    When the guest submits the form with fullName set to "A"
    Then a red fullName error reads "Full name must be between 2 and 50 characters" on the registration form

  @M01-UI-005
  Scenario: M01-UI-005 Please enter a valid email address
    Given a guest opens client registration
    When the guest submits the form with email set to "m01.ui05@example.c"
    Then a red email error reads "Please enter a valid email address" on the registration form

  @M01-UI-006
  Scenario: M01-UI-006 Email is already registered
    Given a guest opens client registration
    When the guest submits the form with email set to "USER@QATRAINING.LOCAL"
    Then a red email error reads "Email is already registered" on the registration form
