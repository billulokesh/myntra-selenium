package example.listeners;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import example.tests.BaseUiTest;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestArtifactListener implements ITestListener {
    private static final Logger LOG = Logger.getLogger("MyntraE2E");
    private static final Path ROOT = Path.of("target", "test-artifacts");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    static {
        try {
            Path logs = ROOT.resolve("logs");
            Files.createDirectories(logs);
            FileHandler handler = new FileHandler(logs.resolve("myntra-%u.log").toString(), true);
            handler.setFormatter(new SimpleFormatter());
            LOG.setUseParentHandlers(false);
            LOG.addHandler(handler);
        } catch (Exception error) {
            System.err.println("Could not initialize test log file: " + error.getMessage());
        }
    }

    @Override
    public void onStart(ITestContext context) {
        LOG.info(() -> "Suite started: " + context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info(() -> "Suite finished: " + context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info(() -> "START " + testName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info(() -> "PASS " + testName(result));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.info(() -> "SKIP " + testName(result) + reason(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable failure = result.getThrowable();
        LOG.log(Level.SEVERE, "FAIL " + testName(result) + reason(result), failure);
        saveFailureScreenshot(result);
    }

    private void saveFailureScreenshot(ITestResult result) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseUiTest test) || !(test.getDriver() instanceof TakesScreenshot camera)) {
            LOG.warning("No browser driver available for failure screenshot: " + testName(result));
            return;
        }
        try {
            LOG.severe("Failure browser context: " + test.getDriver().getTitle()
                    + " | " + test.getDriver().getCurrentUrl());
        } catch (Exception error) {
            LOG.log(Level.WARNING, "Could not capture browser context for " + testName(result), error);
        }
        try {
            Path screenshots = ROOT.resolve("screenshots");
            Files.createDirectories(screenshots);
            String filename = safe(testName(result)) + "-" + LocalDateTime.now().format(STAMP) + ".png";
            Files.write(screenshots.resolve(filename), camera.getScreenshotAs(OutputType.BYTES));
            LOG.info("Screenshot saved: " + screenshots.resolve(filename));
        } catch (Exception error) {
            LOG.log(Level.WARNING, "Could not save failure screenshot for " + testName(result), error);
        }
    }

    private static String testName(ITestResult result) {
        return result.getTestClass().getName() + "." + result.getMethod().getMethodName();
    }

    private static String reason(ITestResult result) {
        Throwable failure = result.getThrowable();
        if (failure == null) return "";
        StringWriter stack = new StringWriter();
        failure.printStackTrace(new PrintWriter(stack));
        return System.lineSeparator() + stack;
    }

    private static String safe(String text) {
        return text.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
