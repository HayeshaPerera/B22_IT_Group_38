@member05 @API
Feature: Member 05 - User Management and Dashboard API (225011V)

  @M05-API-001
  Scenario: M05-API-001 Verify Admin can retrieve Dashboard summary
    Given M05 admin is authenticated
    When M05 sends GET request to the Dashboard summary endpoint
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API response message is "Dashboard summary retrieved successfully"
    And M05 Dashboard summary contains categories, plants, sales, and users sections

  @M05-API-002
  Scenario: M05-API-002 Verify low-stock count includes plants with zero quantity
    Given M05 admin is authenticated
    And M05 plants exist with stock quantities 0, 2, 4, and 5
    When M05 sends GET request to the Dashboard summary endpoint
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 Dashboard low-stock count equals plants with quantity below 5 including zero

  @M05-API-003
  Scenario: M05-API-003 Verify Dashboard calculates total revenue correctly
    Given M05 admin is authenticated
    And M05 sample Admin sale and Client purchase are recorded
    When M05 sends GET request to the Dashboard summary endpoint
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 Dashboard total revenue reflects both Admin sale and Client purchase

  @M05-API-004
  Scenario: M05-API-004 Verify Dashboard excludes Admin accounts from Client user count
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 sends GET request to the Dashboard summary endpoint
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 Dashboard user counts exclude Admin accounts and match Client user records

  @M05-API-005
  Scenario: M05-API-005 Verify User Management API rejects requests without an Admin token
    Given M05 no authentication token is provided
    When M05 sends GET request to the Users endpoint with no token
    Then M05 API response status is 401
    And M05 API 401 or 403 error message matches "Authentication required" when body is present

  @M05-API-006
  Scenario: M05-API-006 Verify active Client token cannot access User Management
    Given M05 an active client token is available
    When M05 sends GET request to the Users endpoint with the client token
    Then M05 API response status is 403
    And M05 API 401 or 403 error message matches "You do not have permission to access this resource" when body is present

  @M05-API-007
  Scenario: M05-API-007 Verify User Management returns only Client accounts
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 sends GET request to the Users endpoint with page 1 and size 10
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API returned users are all CLIENT accounts with no ADMIN

  @M05-API-008
  Scenario: M05-API-008 Verify user search supports partial username matching
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 searches Users via API for "LOVER"
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API returned users contain username "plantlover25"

  @M05-API-009
  Scenario: M05-API-009 Verify user search supports email matching
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 searches Users via API for "GREENWORLD"
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API returned users contain email "greenworld@example.com"

  @M05-API-010
  Scenario: M05-API-010 Verify user list can be filtered by Active status
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 filters Users via API by status "ACTIVE"
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API returned users all have status "ACTIVE"

  @M05-API-011
  Scenario: M05-API-011 Verify user list can be filtered by Inactive status
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 filters Users via API by status "INACTIVE"
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API returned users all have status "INACTIVE"

  @M05-API-012
  Scenario: M05-API-012 Verify users can be sorted by username ascending
    Given M05 admin is authenticated
    And M05 key client accounts exist
    When M05 sorts Users via API by "username" in direction "asc"
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API returned usernames are sorted alphabetically ascending

  @M05-API-013
  Scenario: M05-API-013 Verify User Management pagination displays the next set of records
    Given M05 admin is authenticated
    And M05 at least 12 client accounts exist
    When M05 requests Users API page 1 and page 2 with size 10
    Then M05 API page 1 and page 2 return different non-overlapping user records

  # Known defect from Task 3 (BUG-004): Deactivated Client JWT gains Admin access on /api/admin/*
  @M05-API-014 @BUG-004 @known-bug
  Scenario: M05-API-014 [BUG-004] Verify deactivation ends an existing Client session
    Given M05 admin is authenticated
    And M05 an active dedicated client account exists with a valid token
    When M05 admin deactivates the dedicated client and reuses its old token on client and admin endpoints
    Then M05 deactivated client token is rejected on both client and admin endpoints

  @M05-API-015
  Scenario: M05-API-015 Verify an Inactive Client account can be reactivated
    Given M05 admin is authenticated
    And M05 an inactive dedicated client account exists
    When M05 admin activates the dedicated client account
    Then M05 API response status is 200
    And M05 API response success is true
    And M05 API response message is "User activated successfully."
    And M05 dedicated client account status is now "ACTIVE"
