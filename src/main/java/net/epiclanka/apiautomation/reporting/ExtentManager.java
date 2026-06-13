package net.epiclanka.apiautomation.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import net.epiclanka.apiautomation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lazily builds and shares the single {@link ExtentReports} instance for the run,
 * wiring up the Spark (HTML) reporter with a dark theme and rich system info.
 */
public final class ExtentManager {

    private static final Logger log = LogManager.getLogger(ExtentManager.class);
    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            extent = build();
        }
        return extent;
    }

    private static ExtentReports build() {
        String htmlPath = ConfigManager.htmlReportPath();
        ensureParentDir(htmlPath);

        ExtentSparkReporter spark = new ExtentSparkReporter(htmlPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle(ConfigManager.reportTitle());
        spark.config().setReportName("Epic Lanka • API Automation");
        spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
        spark.config().setEncoding("UTF-8");

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        reports.setSystemInfo("Project", "API Automation - Rest Assured");
        reports.setSystemInfo("Owner", ConfigManager.reportAuthor());
        reports.setSystemInfo("System Under Test", ConfigManager.baseUri());
        reports.setSystemInfo("Environment", System.getProperty("env", "default"));
        reports.setSystemInfo("Java", System.getProperty("java.version"));
        reports.setSystemInfo("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        reports.setSystemInfo("Executed By", System.getProperty("user.name"));

        log.info("Extent HTML report will be written to {}", new File(htmlPath).getAbsolutePath());
        return reports;
    }

    private static void ensureParentDir(String filePath) {
        try {
            Path parent = Path.of(filePath).toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception e) {
            log.warn("Could not create report directory for {}: {}", filePath, e.getMessage());
        }
    }
}
