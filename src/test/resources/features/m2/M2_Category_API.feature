@M2 @API
Feature: M02 Category Management - Admin API

  @M02-API-001
  Scenario: M02-API-001 Admin creates a main category
    Given I have an Admin token
    And the category "Fern" does not exist
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Fern", "parentId": null}
      """
    Then the response status is 201
    And the response success is true
    And the response field "message" is "Category created successfully"
    And the response field "data.id" is present
    And the response field "data.name" is "Fern"
    And the response field "data.parentId" is null
    And the response field "data.parentName" is null

  @M02-API-002
  Scenario: M02-API-002 Admin creates a sub-category
    Given I have an Admin token
    And the category "Herb" does not exist
    And the main category "Garden" exists
    And "Garden" has no sub-categories
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Herb", "parentId": {id:Garden}}
      """
    Then the response status is 201
    And the response success is true
    And the response field "message" is "Category created successfully"
    And the response field "data.id" is present
    And the response field "data.name" is "Herb"
    And the response field "data.parentId" is "{id:Garden}"
    And the response field "data.parentName" is "Garden"

  @M02-API-003
  Scenario: M02-API-003 Category name is mandatory
    Given I have an Admin token
    And I remember the number of categories
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "", "categoryId": 2, "price": 250.0, "quantity": 10}
      """
    Then the response status is 400
    And the response success is false
    And the response field "message" is "Validation failed"
    And the response field "errors.name" is "Category name is required"
    And the number of categories has not changed

  @M02-API-004
  Scenario: M02-API-004 Name shorter than 3 characters
    Given I have an Admin token
    And I remember the number of categories
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "ab", "parentId": null}
      """
    Then the response status is 400
    And the response success is false
    And the response field "message" is "Validation failed"
    And the response field "errors.name" is "Category name must be between 3 and 10 characters"
    And the number of categories has not changed

  @M02-API-005
  Scenario: M02-API-005 Name longer than 10 characters
    Given I have an Admin token
    And I remember the number of categories
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Indoorplant", "parentId": null}
      """
    Then the response status is 400
    And the response success is false
    And the response field "message" is "Validation failed"
    And the response field "errors.name" is "Category name must be between 3 and 10 characters"
    And the number of categories has not changed

  @M02-API-006
  Scenario: M02-API-006 Request without a token
    Given the category "Outdoor2" does not exist
    And I remember the number of categories
    And I have no token
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Outdoor2", "parentId": null}
      """
    Then the response status is 401
    And the response success is false
    And the response field "message" is "Authentication required"
    And the number of categories has not changed

  @M02-API-007
  Scenario: M02-API-007 Client token is forbidden
    Given the category "Outdoor2" does not exist
    And I remember the number of categories
    And I have a Client token
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Outdoor2", "parentId": null}
      """
    Then the response status is 403
    And the response success is false
    And the response field "message" is "You do not have permission to access this resource"
    And the number of categories has not changed

  @M02-API-008
  Scenario: M02-API-008 Duplicate name is rejected ignoring case
    Given I have an Admin token
    And the main category "Indoor" exists
    And I remember the number of categories
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "INDOOR", "parentId": null}
      """
    Then the response status is 409
    And the response success is false
    And the response field "errors.name" is "Category name already exists"
    And the number of categories has not changed

  @M02-API-009
  Scenario: M02-API-009 Same name allowed under another parent
    Given I have an Admin token
    And the category "Succulent" does not exist
    And the sub-category "Succulent" exists under "Indoor"
    And the main category "Outdoor" exists
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Succulent", "parentId": {id:Outdoor}}
      """
    Then the response status is 201
    And the response success is true
    And the response field "message" is "Category created successfully"
    And the response field "data.name" is "Succulent"
    And the response field "data.parentId" is "{id:Outdoor}"
    And the response field "data.parentName" is "Outdoor"

  @M02-API-010
  Scenario: M02-API-010 Sub-category cannot be a parent
    Given I have an Admin token
    And the category "Cactus" does not exist
    And the sub-category "Succulent" exists under "Indoor"
    And I remember the number of categories
    When I send POST "/api/admin/categories" with body:
      """
      {"name": "Cactus", "parentId": {id:Succulent}}
      """
    Then the response status is 400
    And the response success is false
    And the response field "errors.parentId" is "Parent category must be a main category"
    And the number of categories has not changed

  @M02-API-011
  Scenario: M02-API-011 Admin updates a category name
    Given I have an Admin token
    And the category "Shrubs" does not exist
    And the sub-category "Shrub" exists under "Outdoor"
    When I send PUT "/api/admin/categories/{id:Shrub}" with body:
      """
      {"name": "Shrubs", "parentId": {id:Outdoor}}
      """
    Then the response status is 200
    And the response success is true
    And the response field "message" is "Category updated successfully"
    And the response field "data.id" is "{id:Shrub}"
    And the response field "data.name" is "Shrubs"
    And the response field "data.parentId" is "{id:Outdoor}"
    And the response field "data.parentName" is "Outdoor"
    When I send GET "/api/admin/categories/{id:Shrub}"
    Then the response status is 200
    And the response field "data.name" is "Shrubs"

  @M02-API-012
  Scenario: M02-API-012 Category cannot be its own parent
    Given I have an Admin token
    And the main category "Indoor" exists
    When I send PUT "/api/admin/categories/{id:Indoor}" with body:
      """
      {"name": "Indoor", "parentId": {id:Indoor}}
      """
    Then the response status is 400
    And the response success is false
    And the response field "errors.parentId" is "A category cannot be its own parent"
    When I send GET "/api/admin/categories/{id:Indoor}"
    And the response field "data.parentId" is null

  @M02-API-013
  Scenario: M02-API-013 Main category with children cannot be moved
    Given I have an Admin token
    And the sub-category "Succulent" exists under "Indoor"
    And the main category "Outdoor" exists
    When I send PUT "/api/admin/categories/{id:Indoor}" with body:
      """
      {"name": "Indoor", "parentId": {id:Outdoor}}
      """
    Then the response status is 400
    And the response success is false
    And the response field "errors.parentId" is "A category with sub-categories cannot be moved under another category"
    When I send GET "/api/admin/categories/{id:Indoor}"
    And the response field "data.parentId" is null

  @M02-API-014
  Scenario: M02-API-014 Delete blocked when a sub-category exists
    Given I have an Admin token
    And the sub-category "Succulent" exists under "Indoor"
    And "Indoor" has no sub-category except "Succulent"
    And "Indoor" has exactly 0 plants
    When I send DELETE "/api/admin/categories/{id:Indoor}"
    Then the response status is 409
    And the response success is false
    And the response field "message" is "Category cannot be deleted because it has 1 sub-category."
    When I send GET "/api/admin/categories/{id:Indoor}"
    Then the response status is 200

  @M02-API-015
  Scenario: M02-API-015 Admin deletes an unused category
    Given I have an Admin token
    And the category "Temp" does not exist
    And the main category "Temp" exists
    When I send DELETE "/api/admin/categories/{id:Temp}"
    Then the response status is 200
    And the response success is true
    And the response field "message" is "Category deleted successfully"
    And the response field "data" is null
    When I send GET "/api/admin/categories/{id:Temp}"
    Then the response status is 404
    And the response success is false
    And the response field "message" is "Category not found"
