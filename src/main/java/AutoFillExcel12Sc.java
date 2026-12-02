import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.regex.Pattern;

public class AutoFillExcel12Sc {

    private static final String CONFIG_FILE_PATH = "config.properties";
    private static final int MAX_GP_RETRIES = 3;
    private static final DateTimeFormatter LOG_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) throws IOException {
        Properties config = loadConfig(CONFIG_FILE_PATH);

        String username = requireProperty(config, "udise.username");
        String password = requireProperty(config, "udise.password");
        String loginUrl = config.getProperty("udise.login.url");
        String excelFilePath = config.getProperty("excel.file.path", "students_subjects.xlsx").trim();

        File excelFile = new File(excelFilePath);
        log("Reading Excel from: " + excelFile.getAbsolutePath());

        Map<String, List<String>> studentSubjectMap = loadSubjectsFromExcel(excelFile);
        log("Loaded subjects for " + studentSubjectMap.size() + " students from Excel.");

        int admissionNoMin = 25;
        int admissionNoMax = 138;
        int heightMin = 145;
        int heightMax = 156;
        int weightMin = 45;
        int weightMax = 55;
        Random random = new Random();

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                    .setChannel("chrome")
                    .setHeadless(false)
            );

            Page page = browser.newPage();
            page.setDefaultTimeout(30000);
            PlaywrightAssertions.setDefaultAssertionTimeout(25000);

            page.onRequestFailed(request -> {
                log("FAILED URL: " + request.url());
                log("ERROR: " + request.failure());
            });

            // 1. Login using credentials from config.properties (enter captcha manually in browser)
            log("Navigating to login page: " + loginUrl);
            page.navigate(loginUrl,
                new Page.NavigateOptions()
                    .setTimeout(90000)
                    .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
            );

            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username")).fill(username);
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Password")).fill(password);
            log("Filled Username and Password; clicking Sign In...");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
            log("Login button clicked.");

            // 2. Navigate to Dashboard & Open Students Module Popup
            page.navigate("https://sdms.udiseplus.gov.in/one-view/dashboard");
            assertThat(page.getByText("Students Module")).isVisible();
            log("Dashboard loaded; Students Module visible. Opening Students Module popup...");

            Page page1 = page.waitForPopup(() -> {
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go")).nth(3).click();
            });
            page1.setDefaultTimeout(25000);
            log("Students Module popup opened.");

            // 3. Dismiss School Info Modal & Open Incomplete Students List
            page1.locator(".shadow-sm").first().waitFor();
            page1.locator(".clearfix").first().click();
            page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close")).click();
            log("School info modal dismissed.");

            openIncompleteStudentsList(page1);
            log("Opened section-wise student list.");

            // 4. Loop Through Incomplete Students (Up to MAX_GP_RETRIES attempts starting from stored GP URL)
            for (int i = 1; i <= 10; i++) {
                log("GP EP FP STARTED : " + i);

                boolean completedStudent = false;
                Exception lastError = null;
                String storedGpUrl = null;

                for (int attempt = 1; attempt <= MAX_GP_RETRIES; attempt++) {
                    try {
                        if (attempt > 1) {
                            log("Restarting from stored GP URL (Attempt " + attempt + "/" + MAX_GP_RETRIES + ") for student index: " + i);
                        }

                        // --- STEP 1: General Profile (GP) ---
                        page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Edit Student Details")).waitFor();
                        storedGpUrl = page1.url();
                        log("Stored GP URL: " + storedGpUrl);

                        String studentName = getStudentName(page1);
                        log("Portal Student Name: " + studentName);

                        List<String> subjects = studentSubjectMap.get(normalizeName(studentName));
                        if (subjects == null || subjects.size() < 5) {
                            log("WARNING: No matching 5 subjects found in Excel for '" + studentName + "'. Skipping...");
                            skipWhenNextStudentMissing(page1);
                            log("Skipped student '" + studentName + "'.");
                            completedStudent = true;
                            break;
                        }
                        log("Excel Subjects Matched: " + subjects);

                        page1.locator("#bloodGroup").waitFor(
                            new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
                        );
                        page1.locator("#bloodGroup").selectOption("9");
                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();

                        Locator updatedMsg = page1.getByText(
                            Pattern.compile("General data updated|updated successfully", Pattern.CASE_INSENSITIVE)
                        ).first();
                        updatedMsg.waitFor(
                            new Locator.WaitForOptions()
                                .setState(WaitForSelectorState.VISIBLE)
                                .setTimeout(25000)
                        );

                        Locator closeBtn = page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close"));
                        if (closeBtn.count() > 0 && closeBtn.first().isVisible()) {
                            closeBtn.first().click();
                        }
                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
                        log("[STEP 1 - GP COMPLETED] Saved general profile and moved to EP for: " + studentName);

                        // --- STEP 2: Enrolment Profile (EP) ---
                        page1.locator("#admNo").waitFor();

                        int randomNum = random.nextInt(admissionNoMax - admissionNoMin + 1) + admissionNoMin;
                        page1.locator("#admNo").fill(String.valueOf(randomNum));
                        page1.locator("#admDate").fill("13/04/2023");

                        page1.locator("#medium").selectOption("4");
                        page1.getByLabel("Default select example").nth(1).selectOption("2");

                        for (int s = 0; s < 5; s++) {
                            selectSubject(page1, "#subject" + (s + 1), subjects.get(s));
                        }

                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
                        assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Enrolment data saved"))).isVisible();
                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
                        log("[STEP 2 - EP COMPLETED] AdmNo=" + randomNum + " and 5 subjects saved; moved to FP for: " + studentName);

                        // --- STEP 3: Facility Profile (FP) ---
                        page1.getByText("4.3.1 Whether Facilities").waitFor();

                        safeClick(page1, "label[for='facProvY']");

                        Locator otherCheckbox = page1.locator("#other");
                        otherCheckbox.waitFor();
                        if (!otherCheckbox.isChecked()) {
                            safeClick(page1, "label[for='other']");
                        }

                        safeClick(page1, "label[for='olympdsNlcN']");
                        selectNoByRowText(page1, "(a) NCC*");
                        selectNoByRowText(page1, "(b) NSS*");
                        safeClick(page1, "label[for='scoutsN']");

                        int randomHeight = random.nextInt(heightMax - heightMin + 1) + heightMin;
                        int randomWeight = random.nextInt(weightMax - weightMin + 1) + weightMin;

                        page1.locator("#height").fill(String.valueOf(randomHeight));
                        page1.locator("#weight").fill(String.valueOf(randomWeight));

                        page1.locator("#schoolDistance").selectOption("2");

                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
                        assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Facility data has been saved"))).isVisible();
                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
                        log("[STEP 3 - FP COMPLETED] Height=" + randomHeight + ", Weight=" + randomWeight + " saved; moved to Finalize for: " + studentName);

                        // --- STEP 4: Finalize ---
                        page1.getByText("General Information of Student").nth(1).waitFor();
                        Locator finalSaveBtn = page1.locator("button:visible").filter(
                            new Locator.FilterOptions().setHasText(Pattern.compile("Save|Complete", Pattern.CASE_INSENSITIVE))
                        ).last();
                        finalSaveBtn.scrollIntoViewIfNeeded();
                        finalSaveBtn.click();

                        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();

                        assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Data completion is complete."))).isVisible();
                        clickNextStudentIfVisible(page1);
                        log("[STEP 4 - FINALIZE COMPLETED] Data completion confirmed for: " + studentName);

                        completedStudent = true;
                        break;
                    } catch (Exception ex) {
                        lastError = ex;
                        log("Attempt " + attempt + "/" + MAX_GP_RETRIES + " failed (locator missing or step error) for student index "
                            + i + ": " + ex.getMessage());
                        if (attempt < MAX_GP_RETRIES) {
                            navigateBackToGpIfNeeded(page1, storedGpUrl);
                        }
                    }
                }

                if (!completedStudent) {
                    throw new RuntimeException("Failed after " + MAX_GP_RETRIES + " attempts from GP for student index: " + i, lastError);
                }

                log("GP EP FP ENDED : " + i);
            }

            log("All student iterations completed.");
        }
    }

    private static void openIncompleteStudentsList(Page page) {
        page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("View Section Wise")).click();
        page.locator("tr:nth-child(16) > td.cdk-column-action > .btn").click();
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Last Updated (On/By)"))).isVisible();
    }

    private static void skipWhenNextStudentMissing(Page page) {
        Locator nextStudentBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next Student"));
        if (nextStudentBtn.count() > 0 && nextStudentBtn.first().isVisible()) {
            nextStudentBtn.first().click();
            return;
        }
        Locator backBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Back"));
        if (backBtn.count() > 0 && backBtn.first().isVisible()) {
            backBtn.first().click();
        }
    }

    private static void clickNextStudentIfVisible(Page page) {
        Locator nextStudentBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next Student"));
        if (nextStudentBtn.count() > 0 && nextStudentBtn.first().isVisible()) {
            nextStudentBtn.first().click();
        } else {
            log("'Next Student' button not shown after completion; continuing.");
        }
    }

    private static void log(String message) {
        System.out.println("[" + LocalTime.now().format(LOG_TIME_FMT) + "] " + message);
    }

    private static Properties loadConfig(String configPath) throws IOException {
        Properties props = new Properties();
        File file = new File(configPath);
        if (!file.exists()) {
            throw new IOException("Configuration file not found at: " + file.getAbsolutePath());
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
        }
        return props;
    }

    private static String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing required property '" + key + "' in " + CONFIG_FILE_PATH);
        }
        return value.trim();
    }

    /**
     * Resets the Angular SPA state via about:blank and navigates back to the stored GP URL.
     */
    private static void navigateBackToGpIfNeeded(Page page, String storedGpUrl) {
        try {
            if (storedGpUrl != null && !storedGpUrl.isBlank()) {
                log("Resetting SPA state and navigating back to GP URL: " + storedGpUrl);

                page.navigate("about:blank");
                page.waitForTimeout(500);

                page.navigate(storedGpUrl,
                    new Page.NavigateOptions()
                        .setTimeout(60000)
                        .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                );

                page.locator("#bloodGroup").waitFor(
                    new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(25000)
                );
                log("Successfully returned to GP profile.");
                return;
            }

            Locator gpHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Edit Student Details"));
            for (int stepBack = 0; stepBack < 4; stepBack++) {
                if (gpHeading.isVisible()) {
                    return;
                }
                Locator prevBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Previous"));
                if (prevBtn.count() > 0 && prevBtn.first().isVisible()) {
                    prevBtn.first().click();
                    page.waitForTimeout(800);
                } else {
                    break;
                }
            }
        } catch (Exception ex) {
            log("Error while returning to GP URL: " + ex.getMessage());
        }
    }

    private static Map<String, List<String>> loadSubjectsFromExcel(File file) throws IOException {
        Map<String, List<String>> map = new HashMap<>();
        DataFormatter formatter = new DataFormatter();

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String name = formatter.formatCellValue(row.getCell(0));
                if (name.isBlank()) continue;

                List<String> subjects = new ArrayList<>();
                for (int c = 1; c <= 5; c++) {
                    String subject = formatter.formatCellValue(row.getCell(c)).trim().toUpperCase();
                    if (!subject.isEmpty()) {
                        subjects.add(subject);
                    }
                }
                map.put(normalizeName(name), subjects);
            }
        }
        return map;
    }

    private static String getStudentName(Page page) {
        long deadline = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < deadline) {
            Locator nameLoc = page.locator(".mb-0.fw-bold");
            int count = nameLoc.count();
            for (int idx = 0; idx < count; idx++) {
                Locator item = nameLoc.nth(idx);
                if (item.isVisible()) {
                    String txt = item.innerText().trim()
                        .replaceAll("(?i)^student\\s*name\\s*:?\\s*", "")
                        .trim();
                    if (!txt.isEmpty()) {
                        return txt;
                    }
                }
            }
            page.waitForTimeout(300);
        }
        throw new RuntimeException("Could not find a non-empty student name with locator '.mb-0.fw-bold'.");
    }

    private static String normalizeName(String name) {
        return name == null ? "" : name.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    private static void selectSubject(Page page, String selector, String subjectName) {
        Locator dropdown = page.locator(selector);
        dropdown.evaluate("node => node.scrollIntoView({ behavior: 'instant', block: 'center' })");
        dropdown.locator(".ng-select-container").click();
        Locator panel = page.locator("ng-dropdown-panel");
        panel.waitFor();

        String normalized = subjectName.trim().toUpperCase();
        Locator exactOption = panel.getByRole(AriaRole.OPTION,
            new Locator.GetByRoleOptions().setName(normalized).setExact(true));

        if (exactOption.count() > 0) {
            exactOption.first().click();
            return;
        }

        String fallbackPattern = "MATH".equals(normalized) ? ".*MATH.*" : ".*" + Pattern.quote(normalized) + ".*";
        panel.locator("[role='option'], .ng-option")
            .filter(new Locator.FilterOptions().setHasText(Pattern.compile(fallbackPattern, Pattern.CASE_INSENSITIVE)))
            .first()
            .click();
    }

    private static void safeClick(Page page, String selector) {
        Locator el = page.locator(selector).first();
        el.evaluate("node => node.scrollIntoView({ behavior: 'instant', block: 'center' })");
        el.click();
    }

    private static void selectNoByRowText(Page page, String rowLabelText) {
        Locator row = page.locator("div.d-flex").filter(new Locator.FilterOptions().setHasText(rowLabelText)).first();
        Locator noLabel = row.locator(".yn label").filter(new Locator.FilterOptions().setHasText("No")).first();
        noLabel.evaluate("node => node.scrollIntoView({ behavior: 'instant', block: 'center' })");
        noLabel.click();
    }
}