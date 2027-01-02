package com.group38.pages.M2_225101X;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/** The category list page: /admin/categories */
public class CategoriesPage extends BasePage {
    private final By rows = By.cssSelector("table tbody tr");
    private final By headers = By.cssSelector("table thead th");
    private final By search = By.cssSelector("#search, input[type='search'], input[name='search'], input[placeholder*='earch']");
    private final By parentFilter = By.cssSelector("#parentId, #parentFilter, select[name*='parent'], select");

    public CategoriesPage(WebDriver driver) {
        super(driver);
    }

    public void openList() {
        open("/admin/categories");
        waitFor(d -> !d.findElements(rows).isEmpty());
    }

    /** Text of one column (found by its heading) for every data row. */
    public List<String> column(String heading) {
        return waitFor(d -> {
            List<String> titles = d.findElements(headers).stream()
                    .map(h -> h.getText().trim().toLowerCase()).toList();
            int index = -1;
            for (int i = 0; i < titles.size() && index < 0; i++) {
                if (titles.get(i).startsWith(heading.toLowerCase())) {
                    index = i;
                }
            }
            if (index < 0) {
                return null;
            }
            final int col = index;
            return d.findElements(rows).stream()
                    .map(r -> r.findElements(By.tagName("td")))
                    .filter(cells -> cells.size() > col)
                    .map(cells -> cells.get(col).getText().trim())
                    .collect(Collectors.toList());
        });
    }

    public void search(String term) {
        type(search, term);
        visible(button("Search")).click();
        waitFor(d -> pageText().contains("No category found") || (!column("Name").isEmpty()
                && column("Name").stream().allMatch(n -> n.toLowerCase().contains(term.toLowerCase()))));
    }

    public void reset() {
        visible(button("Reset")).click();
    }

    public String searchBoxValue() {
        return visible(search).getDomProperty("value");
    }

    public void filterByParent(String parent) {
        waitFor(d -> new Select(visible(parentFilter)).getOptions().stream()
                .anyMatch(o -> o.getText().trim().equals(parent)));
        new Select(visible(parentFilter)).selectByVisibleText(parent);
        // Some pages filter at once, others need the Search button.
        driver.findElements(button("Search")).stream().filter(WebElement::isDisplayed)
                .findFirst().ifPresent(WebElement::click);
        waitFor(d -> column("Parent").stream().allMatch(parent::equals));
    }

    /** The row with this exact name and (if not null) this parent name. */
    public WebElement row(String name, String parent) {
        return waitFor(d -> {
            List<String> names = column("Name");
            List<String> parents = column("Parent");
            for (int i = 0; i < names.size(); i++) {
                if (names.get(i).equals(name) && (parent == null || parents.get(i).equals(parent))) {
                    return d.findElements(rows).get(i);
                }
            }
            return null;
        });
    }

    private By action(String label) {
        return By.xpath(".//*[self::a or self::button][contains(normalize-space(),'" + label + "')"
                + " or contains(@title,'" + label + "') or contains(@aria-label,'" + label + "')]");
    }

    public boolean everyRowHas(String label) {
        return driver.findElements(rows).stream().allMatch(r -> !r.findElements(action(label)).isEmpty());
    }

    public void clickDelete(String name, String parent) {
        row(name, parent).findElement(action("Delete")).click();
    }

    /** Answers the confirmation prompt: browser pop-up or an on-page dialog. */
    public void answerPrompt(boolean confirm) {
        String labels = confirm ? "normalize-space()='Delete' or normalize-space()='Confirm' or normalize-space()='Yes' or normalize-space()='OK'"
                : "normalize-space()='Cancel' or normalize-space()='No'";
        By dialogButton = By.xpath("//*[@role='dialog' or self::dialog]//button[" + labels + "]");
        waitFor(d -> {
            try {
                Alert alert = d.switchTo().alert();
                if (confirm) {
                    alert.accept();
                } else {
                    alert.dismiss();
                }
                return true;
            } catch (NoAlertPresentException e) {
                for (WebElement b : d.findElements(dialogButton)) {
                    if (b.isDisplayed() && b.isEnabled()) {
                        b.click();
                        return true;
                    }
                }
                return false;
            }
        });
        if (!confirm) {
            waitFor(d -> d.findElements(dialogButton).stream().noneMatch(WebElement::isDisplayed));
        }
    }

    public boolean paginationVisible() {
        return driver.findElements(By.cssSelector(".pagination, [class*='pagination'], [class*='pager'], nav[aria-label*='ag']"))
                .stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean hasButton(String text) {
        return driver.findElements(button(text)).stream().anyMatch(WebElement::isDisplayed);
    }
}
