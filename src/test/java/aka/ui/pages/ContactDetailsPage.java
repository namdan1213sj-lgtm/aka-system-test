package aka.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ContactDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By editButton = By.id("edit-contact");
    private final By deleteButton = By.id("delete");
    private final By returnButton = By.id("return");
    private final By firstNameValue = By.id("firstName");
    private final By lastNameValue = By.id("lastName");
    private final By phoneValue = By.id("phone");
    private final By cityValue = By.id("city");

    public ContactDetailsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public ContactDetailsPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/contactDetails"));
        wait.until(d -> !d.findElement(firstNameValue).getText().trim().isEmpty());
        return this;
    }

    public String getFirstName() {
        waitUntilLoaded();
        return driver.findElement(firstNameValue).getText().trim();
    }

    public String getLastName() {
        waitUntilLoaded();
        return driver.findElement(lastNameValue).getText().trim();
    }

    public String getPhone() {
        waitUntilLoaded();
        return driver.findElement(phoneValue).getText().trim();
    }

    public String getCity() {
        waitUntilLoaded();
        return driver.findElement(cityValue).getText().trim();
    }

    public EditContactPage clickEdit() {
        wait.until(ExpectedConditions.elementToBeClickable(editButton)).click();
        return new EditContactPage(driver, wait);
    }

    public ContactListPage clickDeleteAndConfirm() {
        wait.until(ExpectedConditions.elementToBeClickable(deleteButton)).click();
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        wait.until(ExpectedConditions.urlContains("/contactList"));
        return new ContactListPage(driver, wait);
    }

    public ContactListPage clickReturn() {
        wait.until(ExpectedConditions.elementToBeClickable(returnButton)).click();
        return new ContactListPage(driver, wait);
    }
}
