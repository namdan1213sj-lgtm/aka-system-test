package aka.ui.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import aka.ui.report.ExtentTestNGListener;

@Listeners(ExtentTestNGListener.class)
public abstract class BaseUiTest {

    protected static final String BASE_URL = "https://thinking-tester-contact-list.herokuapp.com";

    private final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();
    private final ThreadLocal<WebDriverWait> waitThread = new ThreadLocal<>();

    protected WebDriver driver() {
        return driverThread.get();
    }

    protected WebDriverWait waitFor() {
        return waitThread.get();
    }

    public WebDriver getDriver() {
        return driverThread.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpBrowser() {
        ChromeOptions options = new ChromeOptions();
        boolean isCi = "true".equalsIgnoreCase(System.getenv("CI"));
        boolean isHeadlessProp = "true".equalsIgnoreCase(System.getProperty("headless"));

        if (isCi || isHeadlessProp) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }

        WebDriver webDriver = new ChromeDriver(options);
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driverThread.set(webDriver);
        waitThread.set(new WebDriverWait(webDriver, Duration.ofSeconds(15)));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser() {
        WebDriver webDriver = driverThread.get();
        if (webDriver != null) {
            try {
                webDriver.quit();
            } finally {
                driverThread.remove();
                waitThread.remove();
            }
        }
    }
}
