# IS4600 ITQA Assignment - Group 38 Test Automation (`B22_AI_Group_38`)

Automated API and UI test suite for the **QA Training App** using **Java 21, Maven, Cucumber (BDD), Selenium WebDriver, and Rest Assured**.

## Tech Stack
- **BDD Framework:** Cucumber 7 (Gherkin `.feature` files)
- **API Automation:** Rest Assured 5
- **UI Automation:** Selenium WebDriver 4 (Page Object Model)
- **Test Runner & Reporting:** JUnit 5 Platform Suite (`RunCucumberTest.java`) + Cucumber HTML Report

## Modules Included on `main`
- **Member 02 (`225101X`):** Category Management (`features/m2/`, `com.group38.steps.m2`)
- **Member 03 (`225119J`):** Plant Management (`features/member03/`, `com.group38.qa.steps.member03`)

## How Teammates Should Contribute (PR Workflow)
1. Clone `main`: `git clone https://github.com/HayeshaPerera/B22_AI_Group_38.git`
2. Create your branch from `main`: `git checkout -b memberXX-<index>`
3. Add your `.feature` files under `src/test/resources/features/memberXX/` and step definitions under `src/test/java/com/group38/steps/memberXX/`
4. Push your branch and open a **Pull Request (PR) to `main`**.

## How to Run Tests
Start `qa-training-app.jar` first, then run inside `B22_AI_Group_38`:

```powershell
# Run ALL tests (override port if running on 8081)
mvn test -DbaseUrl=http://localhost:8081

# Run ONLY Member 03 (Plant Management) tests
mvn test -DbaseUrl=http://localhost:8081 "-Dcucumber.filter.tags=@member03"

# Run ONLY Member 02 (Category Management) tests
mvn test -DbaseUrl=http://localhost:8081 "-Dcucumber.filter.tags=@M2"

# Run headless
mvn test -DbaseUrl=http://localhost:8081 -Dheadless=true
```

## Viewing the Test Report
After running `mvn test`, open:
`target/cucumber-reports/cucumber.html`
