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

  @M01-UI-007
  Scenario: M01-UI-007 Username is required
    Given a guest opens client registration
    When the guest submits the form with username set to ""
    Then a red username error reads "Username is required" on the registration form

  @M01-UI-008
  Scenario: M01-UI-008 Username must be between 4 and 20 characters
    Given a guest opens client registration
    When the guest submits the form with username set to "aaaaaaaaaaaaaaaaaaaaa"
    Then a red username error reads "Username must be between 4 and 20 characters" on the registration form

  @M01-UI-009
  Scenario: M01-UI-009 Username can only contain letters, numbers and underscores
    Given a guest opens client registration
    When the guest submits the form with username set to "member nine"
    Then a red username error reads "Username can only contain letters, numbers and underscores" on the registration form

  @M01-UI-010
  Scenario: M01-UI-010 Password is required
    Given a guest opens client registration
    When the guest submits the form with password set to ""
    Then a red password error reads "Password is required" on the registration form

  @M01-UI-011
  Scenario: M01-UI-011 Password must be between 8 and 20 characters
    Given a guest opens client registration
    When the guest submits the form with password set to "Aa1xxxxxxxxxxxxxxxxxx"
    Then a red password error reads "Password must be between 8 and 20 characters" on the registration form

  @M01-UI-012
  Scenario: M01-UI-012 Please confirm your password
    Given a guest opens client registration
    When the guest submits the form with confirmPassword set to ""
    Then a red confirmPassword error reads "Please confirm your password" on the registration form

  @M01-UI-013
  Scenario: M01-UI-013 Passwords do not match
    Given a guest opens client registration
    When the guest submits the form with confirmPassword set to "Valid@124"
    Then a red confirmPassword error reads "Passwords do not match" on the registration form

  @M01-UI-014
  Scenario: M01-UI-014 Signed-in clients cannot return to registration
    Given the seeded client is signed in on the catalog
    When the client opens registration directly
    Then the catalog replaces the registration form

  @M01-UI-015
  Scenario: M01-UI-015 Logout restores the guest catalog
    Given the seeded client is signed in on the catalog
    When the client selects Logout in the header
    Then the catalog confirms logout and shows guest links
