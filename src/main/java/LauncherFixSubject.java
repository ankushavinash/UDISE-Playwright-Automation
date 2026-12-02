import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.Random;

public class LauncherFixSubject {
    public static void main(String[] args) {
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
                System.out.println("FAILED URL: " + request.url());
                System.out.println("ERROR: " + request.failure());
            });

            // 1. Login
            page.navigate("https://auth.udiseplus.gov.in/login?response_type=code&client_id=udise-sdms-g0&scope=read%20user_info&state=cdbd1296-664b-43b9-8364-36af5eb323e8&redirect_uri=https://sdms.udiseplus.gov.in/p0/oauth2/callback&loginTxnId=a8d03e4d-b509-4e2a-b7a9-df77fc62ae3d",
                new Page.NavigateOptions()
                    .setTimeout(90000)
                    .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
            );

            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username"))
                .fill(System.getenv().getOrDefault("UDISE_USER", "10222201107"));
            page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Password"))
                .fill(System.getenv().getOrDefault("UDISE_PASS", "24uat#MH"));
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
            System.out.println("Login button clicked");

            // 2. Navigate to Dashboard & Open Students Module Popup
            page.navigate("https://sdms.udiseplus.gov.in/one-view/dashboard");
            assertThat(page.getByText("Students Module")).isVisible();

            Page page1 = page.waitForPopup(() -> {
                page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go")).nth(3).click();
            });
            page1.setDefaultTimeout(25000);

            // 3. Dismiss School Info Modal & Open Incomplete Students List
            page1.locator(".shadow-sm").first().waitFor();
            page1.locator(".clearfix").first().click();
            page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close")).click();

            page1.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("View Section Wise")).click();
            page1.locator("tr:nth-child(17) > td.cdk-column-action > .btn").click();
            assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Last Updated (On/By)"))).isVisible();

            // 4. Loop Through Incomplete Students
            for (int i = 1; i <= 10; i++) {
                System.out.println("GP EP FP STARTED : " + i);

                // --- STEP 1: General Profile (GP) ---
                page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Edit Student Details")).waitFor();
                page1.locator("#bloodGroup").selectOption("9");
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();

                assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("General data updated"))).isVisible();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close")).click();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();

                // --- STEP 2: Enrolment Profile (EP) ---
                int randomNum = random.nextInt(admissionNoMax - admissionNoMin + 1) + admissionNoMin;
                System.out.println("Admission Number: " + randomNum);
                page1.locator("#admNo").fill(String.valueOf(randomNum));
                page1.locator("#admDate").fill("13/04/2023");

                page1.locator("#medium").selectOption("4");
                page1.getByLabel("Default select example").nth(1).selectOption("2");

                selectSubject(page1, "#subject1", "HINDI");
                selectSubject(page1, "#subject2", "ENGLISH");
                selectSubject(page1, "#subject3", "PHYSICS");
                selectSubject(page1, "#subject4", "CHEMISTRY");
                selectSubject(page1, "#subject5", "MATHEMATICS");

                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
                assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Enrolment data saved"))).isVisible();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();

                // --- STEP 3: Facility Profile (FP) ---
                page1.getByText("4.3.1 Whether Facilities").waitFor();

                // Facilities Provided -> Yes (click visible label & center in viewport to avoid sticky header)
                safeClick(page1, "label[for='facProvY']");

                // Facility Type -> Other
                Locator otherCheckbox = page1.locator("#other");
                otherCheckbox.waitFor();
                if (!otherCheckbox.isChecked()) {
                    safeClick(page1, "label[for='other']");
                }

                // 4.3.3 Olympiad / NLC -> No
                safeClick(page1, "label[for='olympdsNlcN']");

                // NCC, NSS, Scouts and Guides -> No
                selectNoByRowText(page1, "(a) NCC*");
                selectNoByRowText(page1, "(b) NSS*");
                safeClick(page1, "label[for='scoutsN']");

                // Height & Weight
                int randomHeight = random.nextInt(heightMax - heightMin + 1) + heightMin;
                int randomWeight = random.nextInt(weightMax - weightMin + 1) + weightMin;
                System.out.println("Height: " + randomHeight + " | Weight: " + randomWeight);

                page1.locator("#height").fill(String.valueOf(randomHeight));
                page1.locator("#weight").fill(String.valueOf(randomWeight));

                // School Distance
                page1.locator("#schoolDistance").selectOption("2");

                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
                assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Facility data has been saved"))).isVisible();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();

                // --- STEP 4: Finalize ---
                page1.getByText("General Information of Student").nth(1).waitFor();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();

                assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Data completion is complete."))).isVisible();
                page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next Student")).click();
                System.out.println("GP EP FP ENDED : " + i);
            }
        }
    }

    private static void selectSubject(Page page, String selector, String subjectName) {
        Locator dropdown = page.locator(selector);
        dropdown.evaluate("node => node.scrollIntoView({ behavior: 'instant', block: 'center' })");
        dropdown.getByRole(AriaRole.TEXTBOX).click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(subjectName).setExact(true)).click();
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