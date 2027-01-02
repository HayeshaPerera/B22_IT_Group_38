@member03 @api
Feature: Member 03 - Plant Management API Automation (225119J)

  Background:
    Given admin is authenticated for Plant Management API

  @M03-API-001
  Scenario: M03-API-001 Verify admin can retrieve the plants list sorted by name with default pagination
    Given a test sub-category with a sample plant exists
    When admin sends GET plants request with page 1, size 10, sortBy "name", sortDir "asc"
    Then the API response status should be 200
    And the API response success flag should be true
    And the plants list should include pagination fields and be sorted by name ascending

  @M03-API-002
  Scenario: M03-API-002 Verify admin can see lowStock as true when plant quantity is below 5
    Given a test plant exists with price 25.00 and quantity 3
    When admin sends GET plants request searching for that test plant
    Then the API response status should be 200
    And the returned plant should have quantity 3 and lowStock true

  @M03-API-003
  Scenario: M03-API-003 Verify admin can update a plant using valid name, category, price and quantity
    Given a test plant exists with price 25.00 and quantity 3
    When admin updates the test plant with valid name suffix "Updated", price 35.00, and quantity 12
    Then the API response status should be 200
    And the API response message should be "Plant updated successfully"
    And the updated plant should have price 35.00, quantity 12, and lowStock false

  @M03-API-004
  Scenario: M03-API-004 Verify admin can retrieve a plant using a valid plant ID
    Given a test plant exists with price 25.00 and quantity 3
    When admin sends GET request for the test plant by its ID
    Then the API response status should be 200
    And the API response success flag should be true
    And the returned single plant ID should match the test plant ID

  @M03-API-005
  Scenario: M03-API-005 Verify admin can delete a plant when the plant has no sales records
    Given a test plant exists with price 25.00 and quantity 3
    When admin sends DELETE request for the test plant by its ID
    Then the API response status should be 200
    And the API response success flag should be true
    And the API response message should be "Plant deleted successfully"

  @M03-API-006
  Scenario: M03-API-006 Validate that admin cannot retrieve plants when page is below 1
    When admin sends GET plants request with page -1, size 10, sortBy "name", sortDir "asc"
    Then the API response status should be 400
    And the API response success flag should be false
    And the API response message should be "Page must be 1 or greater"

  @M03-API-007
  Scenario: M03-API-007 Validate that admin cannot retrieve plants when size is above 100
    When admin sends GET plants request with page 1, size 101, sortBy "name", sortDir "asc"
    Then the API response status should be 400
    And the API response success flag should be false
    And the API response message should be "Size must be between 1 and 100"

  @M03-API-008
  Scenario: M03-API-008 Verify admin gets an empty list when requesting a page beyond available records
    When admin sends GET plants request with page 999, size 10, sortBy "name", sortDir "asc"
    Then the API response status should be 200
    And the API response success flag should be true
    And the returned plants content should be empty with page 999 and size 10

  @M03-API-009
  Scenario: M03-API-009 Verify admin can filter plants by main category ID
    Given a test main category with a sub-category and a plant exists
    When admin sends GET plants request filtered by the test main category ID
    Then the API response status should be 200
    And the API response success flag should be true
    And the filtered plants list should contain the test plant

  @M03-API-010
  Scenario: M03-API-010 Verify admin can combine name search and main category filter
    Given a test main category with a sub-category and a plant named with prefix "Peace" exists
    When admin sends GET plants request with search "peace" and the test main category ID
    Then the API response status should be 200
    And the API response success flag should be true
    And the filtered plants list should contain the test plant

  @M03-API-011
  Scenario: M03-API-011 Verify admin gets Plant not found for an unknown plant ID
    When admin sends GET request for unknown plant ID 999999
    Then the API response status should be 404
    And the API response success flag should be false
    And the API response message should be "Plant not found"

  @M03-API-012
  Scenario: M03-API-012 Verify admin can search plants by partial name using capital letters
    Given a test sub-category with a plant named with prefix "Jade" exists
    When admin sends GET plants request with search "JAD"
    Then the API response status should be 200
    And the API response success flag should be true
    And the filtered plants list should contain the test plant

  @M03-API-013
  Scenario: M03-API-013 Verify admin can create a plant with valid name, category, price and quantity
    Given a test sub-category exists
    When admin sends POST request to create a plant with prefix "Jade", price 12.5, and quantity 10
    Then the API response status should be 201
    And the API response success flag should be true
    And the API response message should be "Plant created successfully"
    And the created plant price should be 12.5

  @M03-API-014
  Scenario: M03-API-014 Validate that admin cannot create a plant when the name already exists in different case
    Given a test sub-category with a plant named with prefix "Jade" exists
    When admin sends POST request to create a duplicate plant with the same name in uppercase
    Then the API response status should be 409
    And the API response success flag should be false
    And the API validation error for "name" should be "Plant name already exists"

  @M03-API-015
  Scenario: M03-API-015 Validate that admin cannot create a plant when price is above 10000.00
    Given a test sub-category exists
    When admin sends POST request to create a plant with prefix "Rose", price 10000.01, and quantity 5
    Then the API response status should be 400
    And the API response success flag should be false
    And the API validation error for "price" should be "Price cannot exceed 10000.00"

  @M03-API-016 @BUG-006 @expected-fail
  Scenario: M03-API-016 [BUG-006] Validate that admin cannot create a plant when price is 0.00
    Given a test sub-category exists
    When admin sends POST request to create a plant with prefix "Free", price 0.00, and quantity 5
    Then the API response status should be 400
    And the API response success flag should be false
    And the API validation error for "price" should be "Price must be greater than 0"

  @M03-API-017 @BUG-007 @expected-fail
  Scenario: M03-API-017 [BUG-007] Verify admin plants pagination does not skip any plant on page 2
    Given 12 test plants exist under a unique search prefix
    When admin requests page 1 and page 2 with size 10 for that unique search prefix
    Then page 1 should return 10 plants and page 2 should return 2 plants without skipping any record
