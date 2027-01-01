# Group 38 - M2 Category Management (Cucumber + Selenium + Rest Assured)

30 test cases from your sheet (15 API + 15 UI), plus 1 extra check for BUG-014.

## Step 1 - Install (once)
- Java 21 : open a terminal, type `java -version`
- MySQL 8
- Google Chrome
- IntelliJ IDEA Community. Plugin: "Cucumber for Java"
You do NOT need to download Maven (IntelliJ has it) or ChromeDriver (Selenium downloads it).
The first run needs internet.

## Step 2 - Start the app under test (every time)
First time only, run in MySQL as admin:

    CREATE DATABASE qa_training_app;
    CREATE USER 'qa_user'@'%' IDENTIFIED BY 'Qa@12345';
    GRANT ALL PRIVILEGES ON qa_training_app.* TO 'qa_user'@'%';
    FLUSH PRIVILEGES;

Put the **Task 3** qa-training-app.jar and application.yml in one folder. In application.yml change
`app.jwt.secret` to your own random text (32+ characters). In that folder run:

    java -jar qa-training-app.jar

Open http://localhost:8080/api/health - it should say "Application is running". Keep the terminal open.

Error "Public Key Retrieval is not allowed": add `&allowPublicKeyRetrieval=true&useSSL=false`
to the end of the url line in application.yml.

**Use a test database.** The tests create, rename and delete categories and plants.
For a clean start: stop the app, `DROP DATABASE qa_training_app; CREATE DATABASE qa_training_app;`, start again.

## Step 3 - Open this project
Copy the contents into ~/Desktop/B22_AI_Group_38 (NOT inside the app folder). IntelliJ: File > Open > that folder.
Click "Load Maven project" and wait for the downloads.

## Step 4 - Run the tests
IntelliJ: open the Maven panel (right side) > the "m" (Execute Maven Goal) button, then type one of:

| What | Command |
|---|---|
| One test | `mvn test "-Dcucumber.filter.tags=@M02-API-001"` |
| All API tests | `mvn test "-Dcucumber.filter.tags=@API"` |
| All UI tests | `mvn test "-Dcucumber.filter.tags=@UI"` |
| My module (M2) | `mvn test "-Dcucumber.filter.tags=@M2"` |
| Everything | `mvn test` |

Start with ONE API test, then one UI test (`@M02-UI-002`), then everything.
Report: open `target/cucumber-report.html` in Chrome. Failed UI tests include a screenshot.

## Step 5 - When something fails
1. Read the first error message in the report.
2. "Connection refused": the app is not running.
3. UI test "TimeoutException": a locator may not match. In Chrome press F12, click the arrow icon,
   click the element, note its id/name, and fix it in `src/test/java/com/group38/pages/`.
4. Expected and actual values differ: check by hand in the app or Swagger
   (http://localhost:8080/swagger-ui.html). If the app is wrong, it is a BUG: do not change the test.
   Tag it `@known-bug` and write it in your bug report.

`@M02-UI-012R` is expected to FAIL (BUG-014: Reset does not clear the search box).

## Step 6 - After running
Change "Not Executed" in your sheet to Pass / Fail using the report.
If your group uses GitHub, push to YOUR group's repository, on your own branch.
Never upload the jar or application.yml (.gitignore already blocks them).

## Folder map
    src/test/resources/features/   test cases in plain English (.feature)
    src/test/java/com/group38/
        steps/    Java code for each English line
        pages/    Selenium code, one class per page (all locators are here)
        api/      Rest Assured calls
        support/  settings, shared data, open/close browser
        runners/  starts Cucumber
