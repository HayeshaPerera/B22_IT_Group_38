@member01 @API
Feature: Client registration and account access

  @M01-API-001
  Scenario: M01-API-001 Register a client as a guest
    When a guest registers a new client through the API
    Then the API creates an active client without signing them in
