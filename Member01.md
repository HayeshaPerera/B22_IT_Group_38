# Group 38 · Member 01 (225102C)

## Running the tests

Use Java 21, Maven, Chrome and the Task 3 app with its default seeded admin
and client accounts. Check that GET /api/health reports both the app and
database as UP. Use a test database. Successful registrations create unique
accounts, and the logout cases invalidate their own client tokens.

From the repository root, run the 30 assigned cases with:

```powershell
mvn test "-DbaseUrl=http://127.0.0.1:8080" "-Dheadless=true" "-Dcucumber.filter.tags=@member01 and not @BUG-001"
```

Use `@member01` to include the known defect, or select a single original ID
such as `@M01-UI-006`. Replace the base URL if the app runs on another port.
The shared runner writes HTML and JSON to `target/cucumber-reports/`.
Surefire can count other members' filtered scenarios as skipped.

| Scope | Result on the supplied JAR |
| --- | --- |
| M01-API-001 through M01-API-015 | 15 passed |
| M01-UI-001 through M01-UI-015 | 15 passed |
| Additional BUG-001 regression | 1 failed |

## BUG-001 — Login after direct API registration

Reproduced with the supplied Task 3 JAR and MySQL 8 on 2027-01-02.
The original M01-API-001 registration assertions pass. The separate
`@BUG-001` scenario submits a new account without an X-Requested-With
header, verifies HTTP 201 and ACTIVE status, then uses the same credentials
at POST /api/client/public/auth/login.

Expected HTTP 200, "Login successful" and a non-empty token.
Observed HTTP 404, "User not found". The test keeps the expected result
and fails until the application is fixed.

Run just the reproduction with `mvn test "-DbaseUrl=http://127.0.0.1:8080" "-Dcucumber.filter.tags=@BUG-001"`.
