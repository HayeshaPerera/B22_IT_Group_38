@member01 @API
Feature: Client registration and account access

  @M01-API-001
  Scenario: M01-API-001 Register a client as a guest
    When a guest registers a new client through the API
    Then the API creates an active client without signing them in

  @M01-API-002
  Scenario: M01-API-002 Full name is required
    When a guest registers through the API with fullName set to ""
    Then registration returns 400 with fullName error "Full name is required"

  @M01-API-003
  Scenario: M01-API-003 Full name must be between 2 and 50 characters
    When a guest registers through the API with fullName set to "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
    Then registration returns 400 with fullName error "Full name must be between 2 and 50 characters"

  @M01-API-004
  Scenario: M01-API-004 Please enter a valid email address
    When a guest registers through the API with email set to "not-an-email"
    Then registration returns 400 with email error "Please enter a valid email address"

  @M01-API-005
  Scenario: M01-API-005 Email is already registered
    When a guest registers through the API with email set to "USER@QATRAINING.LOCAL"
    Then registration returns 409 with email error "Email is already registered"

  @M01-API-006
  Scenario: M01-API-006 Username must be between 4 and 20 characters
    When a guest registers through the API with username set to "abc"
    Then registration returns 400 with username error "Username must be between 4 and 20 characters"

  @M01-API-007
  Scenario: M01-API-007 Username can only contain letters, numbers and underscores
    When a guest registers through the API with username set to "m01-name"
    Then registration returns 400 with username error "Username can only contain letters, numbers and underscores"

  @M01-API-008
  Scenario: M01-API-008 Username is already taken
    When a guest registers through the API with username set to "ADMIN"
    Then registration returns 409 with username error "Username is already taken"
