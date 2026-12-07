package aka.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ContactListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By headerTitle = By.tagName("h1");
    private final By addContactButton = By.id("add-contact");
    private final By logoutButton = By.id("logout");
    private final By contactRows = By.cssSelector("tr.contactTableBodyRow");

    public ContactListPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public boolean isLoaded() {
        wait.until(ExpectedConditions.urlContains("/contactList"));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(headerTitle))
                .getText().trim().equals("Contact List")
                && driver.findElement(logoutButton).isDisplayed();
    }

    public AddContactPage clickAddContact() {
        wait.until(ExpectedConditions.elementToBeClickable(addContactButton)).click();
        return new AddContactPage(driver, wait);
    }

    public LoginPage logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
        return new LoginPage(driver, wait);
    }

    public boolean hasContactNamed(String fullName) {
        wait.until(ExpectedConditions.urlContains("/contactList"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table.contactTable")));
        List<WebElement> rows = driver.findElements(contactRows);
        return rows.stream().anyMatch(row -> row.getText().contains(fullName));
    }

    public ContactDetailsPage openContactByName(String fullName) {
        wait.until(driver -> hasContactNamed(fullName));
        List<WebElement> rows = driver.findElements(contactRows);
        for (WebElement row : rows) {
            if (row.getText().contains(fullName)) {
                row.click();
                return new ContactDetailsPage(driver, wait);
            }
        }
        throw new IllegalStateException("Contact not found: " + fullName);
    }
}
