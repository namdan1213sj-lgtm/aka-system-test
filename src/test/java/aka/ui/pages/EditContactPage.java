package aka.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class EditContactPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By firstNameInput = By.id("firstName");
    private final By phoneInput = By.id("phone");
    private final By cityInput = By.id("city");
    private final By submitButton = By.id("submit");

    public EditContactPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public EditContactPage waitForFormPopulated() {
        wait.until(ExpectedConditions.urlContains("/editContact"));
        wait.until(d -> {
            String val = d.findElement(firstNameInput).getAttribute("value");
            return val != null && !val.trim().isEmpty();
        });
        return this;
    }

    public ContactDetailsPage updateContact(String newFirstName, String newPhone, String newCity) {
        waitForFormPopulated();

        WebElement firstName = driver.findElement(firstNameInput);
        firstName.clear();
        firstName.sendKeys(newFirstName);

        WebElement phone = driver.findElement(phoneInput);
        phone.clear();
        phone.sendKeys(newPhone);

        WebElement city = driver.findElement(cityInput);
        city.clear();
        city.sendKeys(newCity);

        driver.findElement(submitButton).click();
        return new ContactDetailsPage(driver, wait).waitUntilLoaded();
    }
}
