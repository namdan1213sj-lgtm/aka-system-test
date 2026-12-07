package aka.ui.report;

import java.io.File;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import aka.ui.base.BaseUiTest;

public class ExtentTestNGListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportDir = new File("target/extent-report");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report/ExtentReport.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("AKA System - Selenium TestNG Report");
            spark.config().setReportName("Automated UI & Regression Report");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "aka.system");
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        ExtentTest test = getExtent().createTest(
                (desc != null && !desc.isBlank()) ? name + " - " + desc : name);
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        testThread.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = testThread.get();
        if (test != null) {
            test.log(Status.PASS, "Test passed successfully");
        }
        testThread.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = testThread.get();
        if (test != null) {
            test.log(Status.FAIL, result.getThrowable());
            Object instance = result.getInstance();
            if (instance instanceof BaseUiTest baseUiTest) {
                WebDriver driver = baseUiTest.getDriver();
                if (driver instanceof TakesScreenshot ts) {
                    try {
                        String base64 = ts.getScreenshotAs(OutputType.BASE64);
                        test.addScreenCaptureFromBase64String(base64, "Failure Screenshot");
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        testThread.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = testThread.get();
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable());
        }
        testThread.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
