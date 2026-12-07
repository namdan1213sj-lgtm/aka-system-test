package aka.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AddContactPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By firstNameInput = By.id("firstName");
    private final By lastNameInput = By.id("lastName");
    private final By birthdateInput = By.id("birthdate");
    private final By emailInput = By.id("email");
    private final By phoneInput = By.id("phone");
    private final By cityInput = By.id("city");
    private final By countryInput = By.id("country");
    private final By submitButton = By.id("submit");
    private final By errorMessage = By.id("error");

    public AddContactPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void createContact(String firstName, String lastName, String birthdate,
                              String email, String phone, String city, String country) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        if (birthdate != null && !birthdate.isEmpty()) {
            driver.findElement(birthdateInput).sendKeys(birthdate);
        }
        if (email != null && !email.isEmpty()) {
            driver.findElement(emailInput).sendKeys(email);
        }
        if (phone != null && !phone.isEmpty()) {
            driver.findElement(phoneInput).sendKeys(phone);
        }
        if (city != null && !city.isEmpty()) {
            driver.findElement(cityInput).sendKeys(city);
        }
        if (country != null && !country.isEmpty()) {
            driver.findElement(countryInput).sendKeys(country);
        }
        driver.findElement(submitButton).click();
    }

    public String getErrorMessage() {
        return wait.until(d -> {
            String text = d.findElement(errorMessage).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }
}
