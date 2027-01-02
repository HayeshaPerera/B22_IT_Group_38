package com.group38.steps.M2_225101X;

import com.group38.pages.M2_225101X.CategoriesPage;
import com.group38.pages.M2_225101X.CategoryFormPage;
import com.group38.pages.M2_225101X.LoginPage;
import com.group38.support.M2_225101X.World;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Steps only call page objects. All locators live in the pages package. */
public class UiSteps {
    private final World world;

    public UiSteps(World world) {
        this.world = world;
    }

    private CategoriesPage list() {
        return new CategoriesPage(world.driver);
    }

    private CategoryFormPage form() {
        return new CategoryFormPage(world.driver);
    }

    @Given("I am logged in to the Admin App")
    public void login() {
        new LoginPage(world.driver).loginAsAdmin();
    }

    @When("I open the page {string}")
    public void openPage(String path) {
        list().open(world.fill(path));
    }

    @When("I open the category list")
    public void openList() {
        list().openList();
    }

    @When("I enter the category name {string}")
    public void enterName(String name) {
        form().enterName(name);
    }

    @When("the form shows the name {string}")
    public void formShows(String name) {
        form().waitForName(name);
    }

    @When("I select the parent {string}")
    public void selectParent(String parent) {
        form().selectParent(parent);
    }

    @When("I click Save")
    public void save() {
        form().save();
    }

    @Then("the parent dropdown lists {string}")
    public void dropdownHas(String name) {
        form().waitFor(d -> form().parentOptions().contains(name));
    }

    @Then("the parent dropdown does not list {string}")
    public void dropdownHasNot(String name) {
        assertFalse(form().parentOptions().contains(name), "Dropdown lists " + name);
    }

    @Then("I see the message {string}")
    public void message(String text) {
        list().waitForText(text);
    }

    @Then("I am on a page containing {string}")
    public void onPage(String part) {
        list().waitForUrl(part);
    }

    @When("I search for {string}")
    public void search(String term) {
        list().search(term);
    }

    @When("I click Reset")
    public void reset() {
        list().reset();
    }

    @Then("the search box is empty")
    public void searchEmpty() {
        list().waitFor(d -> list().searchBoxValue().isEmpty());
    }

    @When("I filter by parent {string}")
    public void filter(String parent) {
        list().filterByParent(parent);
    }

    @Then("the list shows {string}")
    public void shows(String name) {
        list().row(name, null);
    }

    @Then("the list shows {string} with parent {string}")
    public void showsWithParent(String name, String parent) {
        list().row(name, parent);
    }

    @Then("{string} has no parent in the list")
    public void noParent(String name) {
        list().row(name, null);
        int index = list().column("Name").indexOf(name);
        String cell = list().column("Parent").get(index);
        assertTrue(cell.isEmpty() || cell.equals("-") || cell.equals("—"), "Parent is " + cell);
    }

    @Then("the list does not show {string}")
    public void notShown(String name) {
        list().waitFor(d -> !list().column("Name").contains(name));
    }

    @Then("only {string} is listed")
    public void onlyListed(String name) {
        assertEquals(List.of(name), list().column("Name"));
    }

    @Then("at most {int} rows are shown sorted by ID")
    public void sorted(int max) {
        List<Integer> ids = list().column("ID").stream().map(Integer::parseInt).toList();
        assertTrue(ids.size() <= max, "Rows: " + ids.size());
        assertEquals(ids.stream().sorted().toList(), ids);
    }

    @Then("pagination, the Add Category button and row actions are shown")
    public void controls() {
        assertTrue(list().paginationVisible(), "No pagination");
        assertTrue(list().hasButton("Add Category"), "No Add Category button");
        assertTrue(list().everyRowHas("Edit"), "A row has no Edit");
        assertTrue(list().everyRowHas("Delete"), "A row has no Delete");
    }

    @When("I click Delete on {string}")
    public void delete(String name) {
        list().clickDelete(name, null);
    }

    @When("I click Delete on {string} with parent {string}")
    public void deleteSub(String name, String parent) {
        list().clickDelete(name, parent);
    }

    @When("I cancel the prompt")
    public void cancel() {
        list().answerPrompt(false);
    }

    @When("I confirm the prompt")
    public void confirm() {
        list().answerPrompt(true);
    }
}
