package net.epiclanka.apiautomation.reporting;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import net.epiclanka.apiautomation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.util.List;

/**
 * The reporting hub. As a {@link ITestListener} it mirrors every test into the Extent HTML
 * report and records a {@link TestCaseResult} (with captured HTTP evidence) into the
 * {@link ReportStore}; as a {@link ISuiteListener} it flushes the HTML report and builds the
 * PDF once the whole suite finishes.
 *
 * <p>Registered once in {@code testng.xml} - no per-test wiring.
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    // ---------------- Suite lifecycle ----------------

    @Override
    public void onStart(ISuite suite) {
        log.info("===== Suite '{}' starting =====", suite.getName());
        ReportStore.clear();
        ExtentManager.getInstance();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.getInstance().flush();
        PdfReportGenerator.generate(ReportStore.all(), ConfigManager.pdfReportPath());

        log.info("===== Suite '{}' finished =====", suite.getName());
        log.info("HTML report : {}", new File(ConfigManager.htmlReportPath()).getAbsolutePath());
        log.info("PDF report  : {}", new File(ConfigManager.pdfReportPath()).getAbsolutePath());
    }

    // ---------------- Test lifecycle ----------------

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentManager.getInstance().createTest(displayName(result));
        test.assignCategory(category(result));
        test.assignAuthor(ConfigManager.reportAuthor());
        CURRENT.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        finish(result, TestStatus.PASSED, null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        finish(result, TestStatus.FAILED, result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // Intermediate attempts that were retried surface here as SKIP - don't pollute the report.
        if (result.wasRetried()) {
            return;
        }
        finish(result, TestStatus.SKIPPED, result.getThrowable());
    }

    // ---------------- Internals ----------------

    private void finish(ITestResult result, TestStatus status, Throwable error) {
        ExtentTest test = CURRENT.get();
        List<Interaction> interactions = InteractionRecorder.snapshot();
        long duration = Math.max(0, result.getEndMillis() - result.getStartMillis());

        if (test != null) {
            attachInteractions(test, interactions);
            switch (status) {
                case PASSED -> test.pass(MarkupHelper.createLabel("Test passed", ExtentColor.GREEN));
                case FAILED -> {
                    if (error != null) {
                        test.fail(error);
                    } else {
                        test.fail(MarkupHelper.createLabel("Test failed", ExtentColor.RED));
                    }
                }
                case SKIPPED -> test.skip(MarkupHelper.createLabel("Test skipped", ExtentColor.AMBER));
            }
        }

        ReportStore.add(new TestCaseResult(
                displayName(result), className(result), category(result),
                status, duration, errorText(error), interactions));
        CURRENT.remove();
    }

    private void attachInteractions(ExtentTest test, List<Interaction> interactions) {
        if (interactions.isEmpty()) {
            test.info("No HTTP interactions captured for this test.");
            return;
        }
        for (Interaction i : interactions) {
            ExtentColor color = i.getStatusCode() < 400 ? ExtentColor.GREEN : ExtentColor.RED;
            test.info(MarkupHelper.createLabel(i.summary(), color));
            if (i.getRequestBody() != null && !i.getRequestBody().isBlank()) {
                test.info(MarkupHelper.createCodeBlock(i.getRequestBody(), CodeLanguage.JSON));
            }
            test.info(MarkupHelper.createCodeBlock(i.getResponseBody(), CodeLanguage.JSON));
        }
    }

    private static String displayName(ITestResult r) {
        String desc = r.getMethod().getDescription();
        String base = (desc != null && !desc.isBlank()) ? desc : r.getMethod().getMethodName();
        Object[] params = r.getParameters();
        if (params != null && params.length > 0) {
            StringBuilder sb = new StringBuilder();
            for (Object o : params) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                if (o == null) {
                    sb.append("null");
                } else if (o instanceof String || o instanceof Number || o instanceof Boolean) {
                    sb.append(o);
                } else {
                    sb.append(o.getClass().getSimpleName());
                }
            }
            base += "  [" + sb + "]";
        }
        return base;
    }

    private static String className(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName();
    }

    private static String category(ITestResult r) {
        String[] groups = r.getMethod().getGroups();
        if (groups != null && groups.length > 0) {
            return String.join(", ", groups);
        }
        return className(r);
    }

    private static String errorText(Throwable error) {
        if (error == null) {
            return null;
        }
        String message = error.getMessage();
        return error.getClass().getName() + (message == null ? "" : ": " + message);
    }
}
