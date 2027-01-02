@member05 @UI
Feature: Member 05 - User Management and Dashboard UI (225011V)

  @M05-UI-001
  Scenario: M05-UI-001 Verify User Management displays only Client accounts
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    Then M05 Users UI does not display any Admin account

  @M05-UI-002
  Scenario: M05-UI-002 Verify all required user details are displayed
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    Then M05 Users UI displays all required columns

  # Known defect from Task 3 (BUG-008): Clicking Cancel on Deactivate User dialog still deactivates user
  @M05-UI-003 @BUG-008 @known-bug
  Scenario: M05-UI-003 [BUG-008] Verify Active and Inactive status badges and Deactivate Cancel flow
    Given M05 key client accounts exist
    And M05 an active user exists for deactivate cancel test
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    Then M05 Users UI displays "Active" badge for "plantlover25" and "Inactive" badge for "zebra01"
    When M05 clicks Deactivate on the target user and clicks Cancel in the dialog
    Then M05 target user remains Active in the table and API

  @M05-UI-004
  Scenario: M05-UI-004 Verify user search using partial username
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 searches Users UI for "LOVER"
    Then M05 Users UI results include username "plantlover25"

  @M05-UI-005
  Scenario: M05-UI-005 Verify user search using email address
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 searches Users UI for "greenworld"
    Then M05 Users UI results include email "greenworld@example.com"

  @M05-UI-006
  Scenario: M05-UI-006 Verify the default status filter
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    Then M05 default Users UI filter is "ALL" showing both Active and Inactive users

  @M05-UI-007
  Scenario: M05-UI-007 Verify filtering by Active users
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 filters Users UI by status "ACTIVE"
    Then M05 Users UI displays only "Active" status badges

  @M05-UI-008
  Scenario: M05-UI-008 Verify filtering by Inactive users
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 filters Users UI by status "INACTIVE"
    Then M05 Users UI displays only "Inactive" status badges

  @M05-UI-009
  Scenario: M05-UI-009 Verify user list sorting by username
    Given M05 key client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 sorts Users UI by Username ascending
    Then M05 Users UI usernames are sorted alphabetically ascending

  @M05-UI-010
  Scenario: M05-UI-010 Verify pagination in User Management
    Given M05 at least 12 client accounts exist
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 navigates from page 1 to page 2 on Users UI
    Then M05 Users UI page 2 displays different records with no duplicates

  @M05-UI-011
  Scenario: M05-UI-011 Verify the message when no matching users are available
    Given M05 admin is logged into the Admin App UI
    When M05 opens the Admin Users page
    And M05 searches Users UI for "xyznotfound999"
    Then M05 Users UI displays empty message "No users found"

  # Known defect from Task 3 (BUG-016): Branding typo "QA Traning App" in Admin App top bar
  @M05-UI-012 @BUG-016 @known-bug
  Scenario: M05-UI-012 [BUG-016] Verify Dashboard loads after Admin login with correct branding
    When M05 logs in via Admin login page with valid credentials
    Then M05 Admin Dashboard is displayed
    And M05 Admin header branding contains "QA Training App"

  @M05-UI-013
  Scenario: M05-UI-013 Verify Dashboard category and plant summaries
    Given M05 Dashboard sample data exists
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Dashboard page
    Then M05 Dashboard category and plant counts match the backend records

  @M05-UI-014
  Scenario: M05-UI-014 Verify Dashboard sales and revenue summary
    Given M05 Dashboard sample data exists
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Dashboard page
    Then M05 Dashboard sales count and total revenue match the sales records

  # Known defect from Task 3 (BUG-012): Users card link navigates to /admin/plants instead of /admin/users
  @M05-UI-015 @BUG-012 @known-bug
  Scenario: M05-UI-015 [BUG-012] Verify Dashboard Client user statistics and View users link
    Given M05 Dashboard sample data exists
    And M05 admin is logged into the Admin App UI
    When M05 opens the Admin Dashboard page
    Then M05 Dashboard Client user statistics match the User Management records
    When M05 clicks the View users link on the Dashboard Users card
    Then M05 browser navigates to "/admin/users"
