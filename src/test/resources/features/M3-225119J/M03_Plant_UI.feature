@member03 @ui
Feature: Member 03 - Plant Management UI Automation (225119J)

  Background:
    Given admin is logged into the Admin Web App

  @M03-UI-001
  Scenario: M03-UI-001 Verify admin can view the plant list with name, category, price and quantity
    Given 3 UI test plants exist including one with price 25.00
    When admin opens the Admin Plants page and searches for the price 25 plant
    Then the plant row should show its name, category, price "25.00", and quantity

  @M03-UI-002
  Scenario: M03-UI-002 Verify admin can see the Low badge when plant quantity is below 5
    Given a UI test plant with prefix "Aloe Vera" and quantity 2 exists
    When admin opens the Admin Plants page and searches for that UI test plant
    Then the UI test plant row should display the "Low" stock badge

  @M03-UI-003 @BUG-011 @expected-fail
  Scenario: M03-UI-003 [BUG-011] Verify admin cannot see the Low badge when plant quantity is exactly 5
    Given a UI test plant with prefix "Snake Plant" and quantity 5 exists
    When admin opens the Admin Plants page and searches for that UI test plant
    Then the UI test plant row should NOT display the "Low" stock badge

  @M03-UI-004
  Scenario: M03-UI-004 Verify admin can search plants by partial name using lowercase text
    Given a UI test plant with prefix "Money Plant" and quantity 8 exists
    When admin opens the Admin Plants page and searches for "money"
    Then the UI test plant should be listed in the search results

  @M03-UI-005
  Scenario: M03-UI-005 Verify admin sees No plants found when searching with a non-existent name
    When admin opens the Admin Plants page and searches for "Zzzxyz999"
    Then the table should display the empty message "No plants found"

  @M03-UI-006
  Scenario: M03-UI-006 Verify admin can see sub-category plants when filtering by a main category
    Given a UI test main category with two sub-categories and plants exists alongside another main category plant
    When admin opens the Admin Plants page and filters by the test main category
    Then plants from both sub-categories should be listed and the other main category plant should not be listed

  @M03-UI-007
  Scenario: M03-UI-007 Verify admin can sort plants by price ascending and descending
    Given 3 UI test plants exist with different prices 10.00, 50.00, and 30.00
    When admin opens the Admin Plants page and sorts by Price ascending
    Then the displayed plant prices should be in ascending order
    When admin sorts by Price descending
    Then the displayed plant prices should be in descending order

  @M03-UI-008
  Scenario: M03-UI-008 Verify admin can add a plant with valid name, category, price and quantity
    Given a UI test sub-category exists
    When admin adds a new plant via UI with prefix "Jade", price "12.5", and quantity "10"
    Then admin should be redirected to the plant list with alert "Plant created successfully"
    And searching for the newly created UI plant should show price "12.50"

  @M03-UI-009
  Scenario: M03-UI-009 Validate that admin cannot add a plant when the name is empty
    Given a UI test sub-category exists
    When admin submits the Add Plant form with empty name, price "15", and quantity "5"
    Then the Name field error should display "Plant name is required"

  @M03-UI-010
  Scenario: M03-UI-010 Validate that admin cannot add a plant when price is above 10000.00
    Given a UI test sub-category exists
    When admin submits the Add Plant form with valid name, price "10000.01", and quantity "5"
    Then the Price field error should display "Price cannot exceed 10000.00"

  @M03-UI-011
  Scenario: M03-UI-011 Validate that admin cannot add a plant when the name already exists in different case
    Given a UI test plant with prefix "Jade Plant" and quantity 10 exists
    When admin submits the Add Plant form with the same plant name in uppercase, price "20", and quantity "5"
    Then the Name field error should display "Plant name already exists"

  @M03-UI-012
  Scenario: M03-UI-012 Verify admin can edit a plant by changing price and quantity
    Given a UI test plant with prefix "Jade Edit" and quantity 10 exists
    When admin edits that UI test plant to price "18" and quantity "3"
    Then admin should be redirected to the plant list with alert "Plant updated successfully"
    And searching for that UI test plant should show price "18.00", quantity "3", and the "Low" badge

  @M03-UI-013
  Scenario: M03-UI-013 Verify admin can delete a plant when it has no sales records
    Given a UI test plant with prefix "Jade Del" and quantity 6 exists
    When admin deletes that UI test plant from the list and confirms
    Then the plant list alert should display "Plant deleted successfully"
    And that UI test plant should no longer appear in the list

  @M03-UI-014
  Scenario: M03-UI-014 Validate that admin cannot delete a plant when it has sales records
    Given a UI test plant with sales records exists
    When admin deletes that UI test plant from the list and confirms
    Then the plant list alert should display "Plant cannot be deleted because it has sales records."
    And that UI test plant should still appear in the list

  @M03-UI-015
  Scenario: M03-UI-015 Verify admin sees Plant not found when opening the edit page for an unknown plant ID
    When admin navigates directly to the edit page for unknown plant ID 999999
    Then the edit page should display "Plant not found"

  @M03-UI-016 @BUG-006 @expected-fail
  Scenario: M03-UI-016 [BUG-006] Validate that admin cannot add a plant when price is 0
    Given a UI test sub-category exists
    When admin submits the Add Plant form with valid name, price "0", and quantity "5"
    Then the Price field error should display "Price must be greater than 0"

  @M03-UI-017 @BUG-007 @expected-fail
  Scenario: M03-UI-017 [BUG-007] Verify admin plants pagination on page 2 shows all remaining plants
    Given 12 UI test plants exist under a unique search prefix
    When admin opens the Admin Plants page, searches for that unique prefix, and navigates to page 2
    Then page 2 should display 2 plants without skipping any record
