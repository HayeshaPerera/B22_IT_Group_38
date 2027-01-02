@M2 @UI
Feature: M02 Category Management - Admin App

  @M02-UI-001
  Scenario: M02-UI-001 Category list loads with default settings
    Given I am logged in to the Admin App
    And at least 11 categories exist
    When I open the category list
    Then at most 10 rows are shown sorted by ID
    And pagination, the Add Category button and row actions are shown

  @M02-UI-002
  Scenario: M02-UI-002 Admin adds a main category
    Given the category "Lotus" does not exist
    And I am logged in to the Admin App
    When I open the page "/admin/categories/add"
    And I enter the category name "Lotus"
    And I click Save
    Then I see the message "Category created successfully"
    When I search for "Lotus"
    Then "Lotus" has no parent in the list

  @M02-UI-003
  Scenario: M02-UI-003 Parent dropdown lists only main categories
    Given the category "Orchid" does not exist
    And the main category "Garden" exists
    And the main category "Outdoor" exists
    And the sub-category "Succulent" exists under "Indoor"
    And I am logged in to the Admin App
    When I open the page "/admin/categories/add"
    Then the parent dropdown lists "Garden"
    And the parent dropdown lists "Indoor"
    And the parent dropdown lists "Outdoor"
    And the parent dropdown does not list "Succulent"
    When I enter the category name "Orchid"
    And I select the parent "Garden"
    And I click Save
    Then I see the message "Category created successfully"
    When I search for "Orchid"
    Then the list shows "Orchid" with parent "Garden"

  @M02-UI-004
  Scenario: M02-UI-004 Category name is required
    Given I am logged in to the Admin App
    And I remember the number of categories
    When I open the page "/admin/categories/add"
    And I enter the category name ""
    And I click Save
    Then I see the message "Category name is required"
    And I am on a page containing "/admin/categories/add"
    And the number of categories has not changed

  @M02-UI-005
  Scenario: M02-UI-005 Name shorter than 3 characters
    Given I am logged in to the Admin App
    And I remember the number of categories
    When I open the page "/admin/categories/add"
    And I enter the category name "ab"
    And I click Save
    Then I see the message "Category name must be between 3 and 10 characters"
    And I am on a page containing "/admin/categories/add"
    And the number of categories has not changed

  @M02-UI-006
  Scenario: M02-UI-006 Name longer than 10 characters
    Given I am logged in to the Admin App
    And I remember the number of categories
    When I open the page "/admin/categories/add"
    And I enter the category name "Indoorplant"
    And I click Save
    Then I see the message "Category name must be between 3 and 10 characters"
    And I am on a page containing "/admin/categories/add"
    And the number of categories has not changed

  @M02-UI-007
  Scenario: M02-UI-007 Leading and trailing spaces are trimmed
    Given the category "Bonsai" does not exist
    And I am logged in to the Admin App
    When I open the page "/admin/categories/add"
    And I enter the category name "  Bonsai  "
    And I click Save
    Then I see the message "Category created successfully"
    When I search for "Bonsai"
    Then the list shows "Bonsai"

  @M02-UI-008
  Scenario: M02-UI-008 Duplicate name is rejected
    Given the main category "Indoor" exists
    And I am logged in to the Admin App
    And I remember the number of categories
    When I open the page "/admin/categories/add"
    And I enter the category name "INDOOR"
    And I click Save
    Then I see the message "Category name already exists"
    And I am on a page containing "/admin/categories/add"
    And the number of categories has not changed

  @M02-UI-009
  Scenario: M02-UI-009 Admin edits a category
    Given the category "Vines" does not exist
    And the sub-category "Vine" exists under "Outdoor"
    And I am logged in to the Admin App
    When I open the page "/admin/categories/edit/{id:Vine}"
    And the form shows the name "Vine"
    Then the parent dropdown lists "Outdoor"
    And the parent dropdown does not list "Vine"
    When I enter the category name "Vines"
    And I click Save
    Then I see the message "Category updated successfully"
    When I search for "Vines"
    Then the list shows "Vines" with parent "Outdoor"

  @M02-UI-010
  Scenario: M02-UI-010 Edit page for an unknown ID
    Given I am logged in to the Admin App
    When I open the page "/admin/categories/edit/9999"
    Then I see the message "Category not found"

  @M02-UI-011
  Scenario: M02-UI-011 Guest is redirected to login
    When I open the page "/admin/categories"
    Then I am on a page containing "/admin/login"

  @M02-UI-012
  Scenario: M02-UI-012 Search is partial and ignores case
    Given the main category "Indoor" exists
    And the main category "Outdoor" exists
    And I am logged in to the Admin App
    When I open the category list
    And I search for "DOOR"
    Then the list shows "Indoor"
    And the list shows "Outdoor"
    When I search for "zzzz"
    Then I see the message "No category found"

  # Extra check for the bug found in Task 3. It is EXPECTED TO FAIL.
  @M02-UI-012R @known-bug @BUG-014
  Scenario: M02-UI-012R Reset clears the search box
    Given the main category "Indoor" exists
    And I am logged in to the Admin App
    When I open the category list
    And I search for "DOOR"
    And I click Reset
    Then the search box is empty

  @M02-UI-013
  Scenario: M02-UI-013 Filter the list by parent
    Given the sub-category "Succulent" exists under "Indoor"
    And "Indoor" has no sub-category except "Succulent"
    And the sub-category "Shrub" exists under "Outdoor"
    And I am logged in to the Admin App
    When I open the category list
    And I filter by parent "Indoor"
    Then only "Succulent" is listed

  @M02-UI-014
  Scenario: M02-UI-014 Delete asks for confirmation
    Given the category "Temp2" does not exist
    And the main category "Temp2" exists
    And I am logged in to the Admin App
    When I open the category list
    And I search for "Temp2"
    And I click Delete on "Temp2"
    And I cancel the prompt
    Then the list shows "Temp2"
    When I click Delete on "Temp2"
    And I confirm the prompt
    Then I see the message "Category deleted successfully"
    And the list does not show "Temp2"

  @M02-UI-015
  Scenario: M02-UI-015 Delete blocked when the category has plants
    Given the sub-category "Succulent" exists under "Indoor"
    And "Succulent" has exactly 3 plants
    And I am logged in to the Admin App
    When I open the category list
    And I search for "Succulent"
    And I click Delete on "Succulent" with parent "Indoor"
    And I confirm the prompt
    Then I see the message "Category cannot be deleted because it has 3 plants."
    And the list shows "Succulent" with parent "Indoor"
