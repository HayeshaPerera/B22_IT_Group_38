# Group 38 · Member 01 (225102C)

## BUG-001 — Login after direct API registration

Reproduced with the supplied Task 3 JAR and MySQL 8 on 2027-01-02.
The original M01-API-001 registration assertions pass. The separate
`@BUG-001` scenario submits a new account without an X-Requested-With
header, verifies HTTP 201 and ACTIVE status, then uses the same credentials
at POST /api/client/public/auth/login.

Expected HTTP 200, "Login successful" and a non-empty token.
Observed HTTP 404, "User not found". The test keeps the expected result
and fails until the application is fixed.

Run just the reproduction with `mvn test "-Dcucumber.filter.tags=@BUG-001"`.
