package net.epiclanka.apiautomation.reporting;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import net.epiclanka.apiautomation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.RingPlot;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Renders a branded, detailed, modern PDF from the collected {@link TestCaseResult}s.
 *
 * <p>Layout: a coloured title band, a row of metric cards, a JFreeChart donut with legend,
 * an environment table, a zebra-striped results table, and a "Detailed Evidence" section that
 * embeds the captured request/response payloads for every test. Built with OpenPDF (LGPL/MPL -
 * safe for commercial use, unlike AGPL iText).
 */
public final class PdfReportGenerator {

    private static final Logger log = LogManager.getLogger(PdfReportGenerator.class);

    static {
        // JFreeChart renders via AWT; force headless so it works on CI / servers.
        System.setProperty("java.awt.headless", "true");
    }

    // ---- Modern palette (Tailwind-inspired) ----
    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color AMBER = new Color(217, 119, 6);
    private static final Color SLATE = new Color(100, 116, 139);
    private static final Color LIGHT = new Color(241, 245, 249);
    private static final Color CODE_BG = new Color(248, 250, 252);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color SUBTLE = new Color(148, 163, 184);

    private static final Color GREEN_TINT = new Color(240, 253, 244);
    private static final Color RED_TINT = new Color(254, 242, 242);
    private static final Color AMBER_TINT = new Color(255, 251, 235);

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_BODY_CHARS = 2000;

    private PdfReportGenerator() {
    }

    public static void generate(List<TestCaseResult> results, String outputPath) {
        try {
            ensureParentDir(outputPath);
            Document doc = new Document(PageSize.A4, 36, 36, 64, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outputPath));
            writer.setPageEvent(new FooterEvent());
            doc.open();

            addTitleBand(doc, results);
            addSummary(doc, results);
            addEnvironment(doc, results);
            addResultsTable(doc, results);
            addDetails(doc, results);

            doc.close();
            log.info("PDF report written to {}", new File(outputPath).getAbsolutePath());
        } catch (Exception e) {
            log.error("Failed to generate PDF report: {}", e.getMessage(), e);
        }
    }

    // ============================ Sections ============================

    private static void addTitleBand(Document doc, List<TestCaseResult> results) throws DocumentException {
        PdfPTable band = new PdfPTable(1);
        band.setWidthPercentage(100);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(NAVY);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(22f);

        cell.addElement(new Paragraph(ConfigManager.reportTitle(), font(22, Font.BOLD, Color.WHITE)));

        Paragraph subtitle = new Paragraph(
                "API Automation  •  restful-booker  •  Rest Assured + TestNG", font(11, Font.NORMAL, SUBTLE));
        subtitle.setSpacingBefore(5);
        cell.addElement(subtitle);

        Paragraph meta = new Paragraph(
                "Generated " + LocalDateTime.now().format(STAMP) + "      Owner: " + ConfigManager.reportAuthor(),
                font(9, Font.NORMAL, SUBTLE));
        meta.setSpacingBefore(10);
        cell.addElement(meta);

        band.addCell(cell);
        doc.add(band);
    }

    private static void addSummary(Document doc, List<TestCaseResult> results) throws DocumentException {
        int total = results.size();
        int passed = (int) results.stream().filter(r -> r.getStatus() == TestStatus.PASSED).count();
        int failed = (int) results.stream().filter(r -> r.getStatus() == TestStatus.FAILED).count();
        int skipped = (int) results.stream().filter(r -> r.getStatus() == TestStatus.SKIPPED).count();
        long duration = results.stream().mapToLong(TestCaseResult::getDurationMs).sum();
        int passRate = total == 0 ? 0 : (int) Math.round(passed * 100.0 / total);

        sectionHeading(doc, "Run Summary");

        PdfPTable cards = new PdfPTable(5);
        cards.setWidthPercentage(100);
        cards.addCell(metricCard(String.valueOf(total), "Total", NAVY));
        cards.addCell(metricCard(String.valueOf(passed), "Passed", GREEN));
        cards.addCell(metricCard(String.valueOf(failed), "Failed", failed > 0 ? RED : SLATE));
        cards.addCell(metricCard(String.valueOf(skipped), "Skipped", skipped > 0 ? AMBER : SLATE));
        cards.addCell(metricCard(passRate + "%", "Pass Rate",
                passRate >= 80 ? GREEN : (passRate >= 50 ? AMBER : RED)));
        doc.add(cards);

        // Donut chart + legend/duration
        byte[] chart = donutChart(passed, failed, skipped);
        PdfPTable row = new PdfPTable(2);
        row.setWidthPercentage(100);
        try {
            row.setWidths(new int[]{45, 55});
        } catch (DocumentException ignored) {
            // keep default widths
        }
        row.setSpacingBefore(14);

        PdfPCell chartCell = new PdfPCell();
        chartCell.setBorder(Rectangle.NO_BORDER);
        chartCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        chartCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (chart != null) {
            try {
                Image img = Image.getInstance(chart);
                img.scaleToFit(230, 180);
                img.setAlignment(Image.ALIGN_CENTER);
                chartCell.addElement(img);
            } catch (Exception e) {
                chartCell.addElement(new Paragraph("(chart unavailable)", font(9, Font.ITALIC, SLATE)));
            }
        }
        row.addCell(chartCell);

        PdfPCell legend = new PdfPCell();
        legend.setBorder(Rectangle.NO_BORDER);
        legend.setVerticalAlignment(Element.ALIGN_MIDDLE);
        legend.setPaddingLeft(10f);
        legend.addElement(legendLine(GREEN, "Passed", passed));
        legend.addElement(legendLine(RED, "Failed", failed));
        legend.addElement(legendLine(AMBER, "Skipped", skipped));
        Paragraph dur = new Paragraph("Total duration:  " + humanizeMs(duration), font(10, Font.BOLD, NAVY));
        dur.setSpacingBefore(10);
        legend.addElement(dur);
        Paragraph outcome = new Paragraph(
                failed == 0 ? "Result:  ALL TESTS PASSED" : "Result:  " + failed + " TEST(S) FAILED",
                font(10, Font.BOLD, failed == 0 ? GREEN : RED));
        outcome.setSpacingBefore(4);
        legend.addElement(outcome);
        row.addCell(legend);

        doc.add(row);
    }

    private static void addEnvironment(Document doc, List<TestCaseResult> results) throws DocumentException {
        sectionHeading(doc, "Environment");

        PdfPTable t = new PdfPTable(2);
        t.setWidthPercentage(100);
        try {
            t.setWidths(new int[]{30, 70});
        } catch (DocumentException ignored) {
            // defaults are fine
        }

        kvRow(t, "System Under Test", ConfigManager.baseUri());
        kvRow(t, "Environment", System.getProperty("env", "default"));
        kvRow(t, "Framework", "Rest Assured 5.5  •  TestNG 7.10  •  Extent 5.1  •  OpenPDF");
        kvRow(t, "Java", System.getProperty("java.version") + "  (" + System.getProperty("java.vendor") + ")");
        kvRow(t, "OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        kvRow(t, "Executed By", System.getProperty("user.name"));
        kvRow(t, "Generated At", LocalDateTime.now().format(STAMP));
        doc.add(t);
    }

    private static void addResultsTable(Document doc, List<TestCaseResult> results) throws DocumentException {
        sectionHeading(doc, "Test Results");

        PdfPTable t = new PdfPTable(5);
        t.setWidthPercentage(100);
        try {
            t.setWidths(new int[]{6, 14, 45, 21, 14});
        } catch (DocumentException ignored) {
            // defaults are fine
        }
        t.setHeaderRows(1);

        headerCell(t, "#");
        headerCell(t, "Status");
        headerCell(t, "Test");
        headerCell(t, "Category");
        headerCell(t, "Duration");

        int idx = 1;
        for (TestCaseResult r : results) {
            Color zebra = (idx % 2 == 0) ? LIGHT : Color.WHITE;

            t.addCell(bodyCell(String.valueOf(idx), font(8.5f, Font.NORMAL, SLATE), Element.ALIGN_CENTER, zebra));

            PdfPCell status = bodyCell(statusLabel(r.getStatus()),
                    font(8.5f, Font.BOLD, statusColor(r.getStatus())), Element.ALIGN_CENTER, zebra);
            t.addCell(status);

            t.addCell(bodyCell(r.getName(), font(8.5f, Font.NORMAL, NAVY), Element.ALIGN_LEFT, zebra));
            t.addCell(bodyCell(r.getCategory(), font(8.5f, Font.NORMAL, SLATE), Element.ALIGN_LEFT, zebra));
            t.addCell(bodyCell(humanizeMs(r.getDurationMs()), font(8.5f, Font.NORMAL, SLATE), Element.ALIGN_RIGHT, zebra));
            idx++;
        }
        doc.add(t);
    }

    private static void addDetails(Document doc, List<TestCaseResult> results) throws DocumentException {
        doc.newPage();
        sectionHeading(doc, "Detailed Evidence");
        Paragraph note = new Paragraph(
                "Each test below shows the captured HTTP request/response pairs. Bodies are pretty-printed and truncated to "
                        + MAX_BODY_CHARS + " characters.", font(8.5f, Font.ITALIC, SLATE));
        note.setSpacingAfter(6);
        doc.add(note);

        for (TestCaseResult r : results) {
            Color tint = r.getStatus() == TestStatus.PASSED ? GREEN_TINT
                    : (r.getStatus() == TestStatus.FAILED ? RED_TINT : AMBER_TINT);
            Color accent = statusColor(r.getStatus());

            // Test header bar with left accent
            PdfPTable bar = new PdfPTable(1);
            bar.setWidthPercentage(100);
            bar.setSpacingBefore(12);
            PdfPCell bc = new PdfPCell();
            bc.setBackgroundColor(tint);
            bc.setBorder(Rectangle.LEFT);
            bc.setBorderColorLeft(accent);
            bc.setBorderWidthLeft(4f);
            bc.setPadding(8f);
            bc.setPaddingLeft(12f);
            Phrase title = new Phrase();
            title.add(new Chunk(statusLabel(r.getStatus()) + "   ", font(10, Font.BOLD, accent)));
            title.add(new Chunk(r.getName(), font(11, Font.BOLD, NAVY)));
            bc.setPhrase(title);
            bar.addCell(bc);
            doc.add(bar);

            Paragraph meta = new Paragraph(
                    r.getClassName() + "   •   " + r.getCategory() + "   •   " + humanizeMs(r.getDurationMs()),
                    font(8, Font.NORMAL, SLATE));
            meta.setSpacingBefore(2);
            meta.setSpacingAfter(2);
            doc.add(meta);

            if (r.getStatus() == TestStatus.FAILED && r.getErrorMessage() != null) {
                doc.add(errorBox(r.getErrorMessage()));
            }

            if (r.getInteractions().isEmpty()) {
                Paragraph none = new Paragraph("No HTTP interactions captured for this test.", font(8, Font.ITALIC, SLATE));
                none.setSpacingBefore(2);
                doc.add(none);
            }

            for (Interaction i : r.getInteractions()) {
                Paragraph line = new Paragraph(i.summary(), font(9, Font.BOLD, PRIMARY));
                line.setSpacingBefore(7);
                line.setSpacingAfter(1);
                doc.add(line);

                if (i.getRequestBody() != null && !i.getRequestBody().isBlank()) {
                    doc.add(miniLabel("REQUEST BODY"));
                    doc.add(codeBox(i.getRequestBody()));
                }
                doc.add(miniLabel("RESPONSE BODY"));
                doc.add(codeBox(i.getResponseBody()));
            }
        }
    }

    // ============================ Helpers ============================

    private static byte[] donutChart(int passed, int failed, int skipped) {
        try {
            DefaultPieDataset<String> ds = new DefaultPieDataset<>();
            ds.setValue("Passed", passed);
            ds.setValue("Failed", failed);
            ds.setValue("Skipped", skipped);

            JFreeChart chart = ChartFactory.createRingChart(null, ds, false, false, false);
            chart.setBackgroundPaint(Color.WHITE);

            RingPlot plot = (RingPlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setShadowPaint(null);
            plot.setSeparatorsVisible(false);
            plot.setLabelGenerator(null);
            plot.setSectionDepth(0.36);
            plot.setSectionPaint("Passed", GREEN);
            plot.setSectionPaint("Failed", RED);
            plot.setSectionPaint("Skipped", AMBER);

            BufferedImage img = chart.createBufferedImage(500, 380);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ChartUtils.writeBufferedImageAsPNG(baos, img);
            return baos.toByteArray();
        } catch (Exception e) {
            log.warn("Could not render donut chart: {}", e.getMessage());
            return null;
        }
    }

    private static PdfPCell metricCard(String number, String label, Color numberColor) {
        PdfPCell c = new PdfPCell();
        c.setBorderColor(BORDER);
        c.setBorderWidth(1f);
        c.setPadding(13f);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph n = new Paragraph(number, font(20, Font.BOLD, numberColor));
        n.setAlignment(Element.ALIGN_CENTER);
        Paragraph l = new Paragraph(label.toUpperCase(), font(8, Font.BOLD, SLATE));
        l.setAlignment(Element.ALIGN_CENTER);
        l.setSpacingBefore(5);

        c.addElement(n);
        c.addElement(l);
        return c;
    }

    private static Paragraph legendLine(Color color, String label, int count) {
        Chunk swatch = new Chunk("    ");
        swatch.setBackground(color);
        Paragraph p = new Paragraph();
        p.add(swatch);
        p.add(new Chunk("   " + label + ":  " + count, font(10, Font.NORMAL, NAVY)));
        p.setSpacingAfter(3);
        return p;
    }

    private static void kvRow(PdfPTable t, String key, String value) {
        PdfPCell k = new PdfPCell(new Phrase(key, font(9, Font.BOLD, NAVY)));
        k.setBackgroundColor(LIGHT);
        k.setBorderColor(BORDER);
        k.setPadding(7f);
        PdfPCell v = new PdfPCell(new Phrase(value, font(9, Font.NORMAL, SLATE)));
        v.setBorderColor(BORDER);
        v.setPadding(7f);
        t.addCell(k);
        t.addCell(v);
    }

    private static void headerCell(PdfPTable t, String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, font(9, Font.BOLD, Color.WHITE)));
        c.setBackgroundColor(NAVY);
        c.setBorderColor(NAVY);
        c.setPadding(7f);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        t.addCell(c);
    }

    private static PdfPCell bodyCell(String text, Font font, int align, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(text == null ? "" : text, font));
        c.setBackgroundColor(bg);
        c.setBorderColor(BORDER);
        c.setPadding(6f);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return c;
    }

    private static PdfPTable codeBox(String text) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingBefore(1);
        t.setSpacingAfter(5);
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(CODE_BG);
        c.setBorderColor(BORDER);
        c.setBorderWidth(0.6f);
        c.setPadding(7f);
        c.addElement(new Paragraph(truncate(text, MAX_BODY_CHARS), mono(7.5f)));
        t.addCell(c);
        return t;
    }

    private static PdfPTable errorBox(String error) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.setSpacingBefore(4);
        t.setSpacingAfter(3);
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(RED_TINT);
        c.setBorderColor(new Color(252, 165, 165));
        c.setBorderWidth(0.7f);
        c.setPadding(8f);
        c.addElement(new Paragraph("ERROR", font(7.5f, Font.BOLD, RED)));
        c.addElement(new Paragraph(truncate(error, 1400), font(8.5f, Font.NORMAL, new Color(153, 27, 27))));
        t.addCell(c);
        return t;
    }

    private static Paragraph miniLabel(String text) {
        Paragraph p = new Paragraph(text, font(7f, Font.BOLD, SUBTLE));
        p.setSpacingBefore(3);
        p.setSpacingAfter(0);
        return p;
    }

    private static void sectionHeading(Document doc, String title) throws DocumentException {
        Paragraph p = new Paragraph(title, font(14, Font.BOLD, NAVY));
        p.setSpacingBefore(18);
        p.setSpacingAfter(3);
        doc.add(p);

        PdfPTable rule = new PdfPTable(1);
        rule.setWidthPercentage(100);
        PdfPCell rc = new PdfPCell();
        rc.setFixedHeight(2.4f);
        rc.setBackgroundColor(PRIMARY);
        rc.setBorder(Rectangle.NO_BORDER);
        rule.addCell(rc);
        rule.setSpacingAfter(9);
        doc.add(rule);
    }

    private static Font font(float size, int style, Color color) {
        return new Font(Font.HELVETICA, size, style, color);
    }

    private static Font mono(float size) {
        return new Font(Font.COURIER, size, Font.NORMAL, new Color(30, 41, 59));
    }

    private static String statusLabel(TestStatus s) {
        return switch (s) {
            case PASSED -> "PASS";
            case FAILED -> "FAIL";
            case SKIPPED -> "SKIP";
        };
    }

    private static Color statusColor(TestStatus s) {
        return switch (s) {
            case PASSED -> GREEN;
            case FAILED -> RED;
            case SKIPPED -> AMBER;
        };
    }

    private static String humanizeMs(long ms) {
        return ms < 1000 ? ms + " ms" : String.format("%.1f s", ms / 1000.0);
    }

    private static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max) + "\n... [truncated " + (text.length() - max) + " chars]";
    }

    private static void ensureParentDir(String filePath) {
        try {
            Path parent = Path.of(filePath).toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception e) {
            log.warn("Could not create PDF directory for {}: {}", filePath, e.getMessage());
        }
    }

    /** Centred footer with brand + page number on every page. */
    private static class FooterEvent extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            Phrase footer = new Phrase(
                    "Epic Lanka   •   API Automation Report   •   Page " + writer.getPageNumber(),
                    font(8, Font.NORMAL, SLATE));
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer,
                    (document.left() + document.right()) / 2, document.bottom() - 22, 0);
        }
    }
}
