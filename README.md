# IS4600 ITQA Assignment - Group 38 Test Automation (`B22_AI_Group_38`)

Automated API and UI test suite for the **QA Training App** using **Java 21, Maven, Cucumber (BDD), Selenium WebDriver, and Rest Assured**.

## Tech Stack
- **BDD Framework:** Cucumber 7 (Gherkin `.feature` files)
- **API Automation:** Rest Assured 5
- **UI Automation:** Selenium WebDriver 4 (Page Object Model)
- **Test Runner & Reporting:** JUnit 5 Platform Suite + Cucumber HTML Report

## Prerequisites
1. **Java 21** and **Maven 3.9+** installed.
2. **MySQL 8.0** running with `qa_training_app` database.
3. **QA Training App** running locally (`java -jar qa-training-app.jar`).
4. **Google Chrome** (or Microsoft Edge) installed.

## Configuration
Edit `src/test/resources/config.properties` (or override via `-D` flags):
```properties
base.url=http://localhost:8081
admin.username=admin
admin.password=Admin@123
browser=chrome
headless=false
```

## How to Run Tests

Run **all** tests:
```bash
mvn test
```

Run **only Member 03 (Plant Management)** tests:
```bash
mvn test -Dcucumber.filter.tags="@member03"
```

Run **only API** tests:
```bash
mvn test -Dcucumber.filter.tags="@api"
```

Run **only UI** tests:
```bash
mvn test -Dcucumber.filter.tags="@ui"
```

Override URL or run headless:
```bash
mvn test -Dbase.url=http://localhost:8080 -Dheadless=true
```

## Viewing the Test Report
After running `mvn test`, open:
`target/cucumber-reports/cucumber.html`

## Expected Failing Tests (Known Bugs — Do Not Fix App)
The following Member 03 automated tests **intentionally fail** against the buggy application, proving the automation detects the defects reported in Task 3:
- `M03-UI-003` (`@BUG-011`): Admin Plants UI shows the `Low` badge when quantity is exactly `5`.
- `M03-API-016` & `M03-UI-016` (`@BUG-006`): Plant creation accepts `price = 0.00` instead of rejecting it.
- `M03-API-017` & `M03-UI-017` (`@BUG-007`): Admin Plants pagination skips 1 plant on Page 2.
