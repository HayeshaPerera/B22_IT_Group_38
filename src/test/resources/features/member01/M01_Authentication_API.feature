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

  @M01-API-009
  Scenario: M01-API-009 Password must be between 8 and 20 characters
    When a guest registers through the API with password set to "Abc1234"
    Then registration returns 400 with password error "Password must be between 8 and 20 characters"

  @M01-API-010
  Scenario: M01-API-010 Password must contain at least one uppercase letter, one lowercase letter and one number
    When a guest registers through the API with password set to "lowercase123"
    Then registration returns 400 with password error "Password must contain at least one uppercase letter, one lowercase letter and one number"

  @M01-API-011
  Scenario: M01-API-011 Please confirm your password
    When a guest registers through the API with confirmPassword set to ""
    Then registration returns 400 with confirmPassword error "Please confirm your password"

  @M01-API-012
  Scenario: M01-API-012 Passwords do not match
    When a guest registers through the API with confirmPassword set to "Valid@124"
    Then registration returns 400 with confirmPassword error "Passwords do not match"

  @M01-API-013
  Scenario: M01-API-013 Guests cannot read client details
    When the guest requests the client profile
    Then the profile is withheld with 401 and "Authentication required"

  @M01-API-014
  Scenario: M01-API-014 An admin token cannot read a client profile
    When the administrator requests the client profile
    Then the profile is withheld with 403 and "You do not have permission to access this resource"

  @M01-API-015
  Scenario: M01-API-015 Logout revokes the client token
    When a signed-in client logs out through the API
    Then logout succeeds and the same token is rejected

  @BUG-001
  Scenario: BUG-001 A direct API registration allows subsequent login (M01-API-001)
    When a guest registers a new client through the API
    Then the API creates an active client without signing them in
    And the newly registered client can sign in through the API
