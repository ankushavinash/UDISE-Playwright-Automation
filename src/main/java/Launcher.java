import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.Random;

public class Launcher {
    	public static void main(String[] args) {

			int addmissionNoMin = 25;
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

		        page.onRequestFailed(request -> {
		            System.out.println("FAILED URL: " + request.url());
		            System.out.println("ERROR: " + request.failure());
		        });

		 
		        page.navigate("https://auth.udiseplus.gov.in/login?response_type=code&client_id=udise-sdms-g0&scope=read%20user_info&state=cdbd1296-664b-43b9-8364-36af5eb323e8&redirect_uri=https://sdms.udiseplus.gov.in/p0/oauth2/callback&loginTxnId=a8d03e4d-b509-4e2a-b7a9-df77fc62ae3d",
		        	    new Page.NavigateOptions()
		        	        .setTimeout(90000)
		        	        .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
		        	);
		       
		        System.out.println("Final URL: " + page.url());
		        System.out.println("Title: " + page.title());

		        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username")).click();
		        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Username")).fill("10222201107");
		        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Password")).click();
		        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Password")).fill("24uat#MH");
		        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In"))).isVisible();
    //page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enter captcha code")).click();
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
	System.out.println("Login button clicked");
    page.navigate("https://sdms.udiseplus.gov.in/one-view/");
    page.navigate("https://sdms.udiseplus.gov.in/one-view/dashboard/");
    page.navigate("https://sdms.udiseplus.gov.in/one-view/dashboard");
    assertThat(page.getByText("Students Module")).isVisible();
    assertThat(page.getByText("Students ModuleTotal")).isVisible();
    assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go")).nth(3)).isVisible();
    Page page1 = page.waitForPopup(() -> {
      page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go")).nth(3).click();
    });
	page.waitForTimeout(2000);
    

// Wait up to 30 seconds instead of the default 5 seconds
assertThat(page1.locator(".shadow-sm").first())
    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(30000));

    //assertThat(page1.locator(".shadow-sm").first()).isVisible();
    page1.locator(".clearfix").first().click();

    assertThat(page1.getByText("School InformationCategory :").locator("visible=true"))
    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(15000));

    //assertThat(page1.getByText("School InformationCategory :")).isVisible();
    //assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("School Information"))).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close")).click();
    assertThat(page1.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("View Section Wise"))).isVisible();
    page1.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("View Section Wise")).click();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Incomplete Students"))).isVisible();
    page1.locator("tr:nth-child(17) > .mat-mdc-cell.mdc-data-table__cell.cdk-cell.cdk-column-action > .btn").click();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Last Updated (On/By)"))).isVisible();
    //assertThat(page1.getByText("GP").nth(1)).isVisible();
    //page1.getByText("GP").nth(1).click();
for(int i=1;i<10;i++){
    // Applies to all page1 actions (clicks, fills, etc.)
    page1.setDefaultTimeout(25000);
// Applies to all assertThat(...) checks globally
    PlaywrightAssertions.setDefaultAssertionTimeout(25000);
	System.out.println("----------GP EP FP STARTED : " + (i)+ " -----------");
    //page.pause();
	page1.waitForLoadState(LoadState.DOMCONTENTLOADED);
	page1.waitForTimeout(2000);

     page1.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("Edit Student Details"))
        .waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.VISIBLE)
            .setTimeout(30000));

	assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Edit Student Details"))).isVisible();
	assertThat(page1.getByText("Blood Group*")).isVisible();
    assertThat(page1.locator("#bloodGroup")).isVisible();
	System.out.println("Blood Group is field");
    page1.locator("#bloodGroup").selectOption("9");
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
	page1.waitForLoadState(LoadState.DOMCONTENTLOADED);

    // Wait up to 20 seconds for the confirmation message text regardless of its HTML role
assertThat(page1.getByRole(AriaRole.DIALOG, new Page.GetByRoleOptions().setName("General data updated")))
    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(20000));

assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("General data updated")))
    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(20000));


   // assertThat(page1.getByRole(AriaRole.DIALOG, new Page.GetByRoleOptions().setName("General data updated"))).isVisible();
  //  assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("General data updated"))).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Close")).click();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
	page1.waitForLoadState(LoadState.LOAD);
    assertThat(page1.getByText("Admission Number in Present School*")).isVisible();
    page1.locator("#admNo").click();
	int randomNum = random.nextInt(admissionNoMax - addmissionNoMin + 1) + addmissionNoMin;
    System.out.println("Admission Number: " + randomNum);
    page1.locator("#admNo").fill(String.valueOf(randomNum));
    assertThat(page1.getByText("Admission Date (DD/ MM/ YYYY) in Present School*")).isVisible();
    page1.locator("#admDate").click();
    page1.locator("#admDate").fill("13/04/2023");

        // Option 2: Match the first occurrence
assertThat(page1.getByText("Medium of Instruction").first())
    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(20000));


       // assertThat(page.getByText("(a) Medium of Instruction*")).isVisible();
    page1.locator("#medium").selectOption("4");
    assertThat(page1.getByText("(a) Academic Stream opted by").first())
    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(20000));
    page1.getByLabel("Default select example").nth(1).selectOption("2");

	//page1.locator("subject_1 *").scrollIntoViewIfNeeded();
    //assertThat(page1.getByText("subject_1 *")).isVisible();
    page1.locator("#subject1").getByRole(AriaRole.TEXTBOX).click();
    page1.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("HINDI").setExact(true)).click();
    //assertThat(page1.getByText("Subject_2 *")).isVisible();
    page1.locator("#subject2").getByRole(AriaRole.TEXTBOX).click();
    page1.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("ENGLISH").setExact(true)).click();
    //assertThat(page1.getByText("Subject_3 *")).isVisible();
    page1.locator("#subject3").getByRole(AriaRole.TEXTBOX).click();
    page1.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName("PHYSICS")).click();
    //assertThat(page1.getByText("Subject_4 *")).isVisible();
    page1.locator("#subject4 > .ng-select-container > .ng-value-container > .ng-input > input").click();
    page1.getByText("CHEMISTRY").click();
    //assertThat(page1.getByText("Subject_5 *")).isVisible();
    page1.locator("#subject5 > .ng-select-container > .ng-value-container > .ng-input > input").click();
    page1.getByText("MATHEMATICS").click();
    //assertThat(page1.getByText("No. of days Student attended")).isVisible();
    //assertThat(page1.locator("#attendancePy")).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
    assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Enrolment data saved"))).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
    assertThat(page1.getByText("4.3.1 Whether Facilities")).isVisible();
    page1.locator(".d-flex > .d-flex > .yn > label").first().click();
    page1.locator("#facProvided").getByRole(AriaRole.RADIO, new Locator.GetByRoleOptions().setName("Yes")).check();
    assertThat(page1.locator("#facProvided").getByText("Other")).isVisible();
    page1.locator("#other").check();
    assertThat(page1.getByText("4.3.3 Does the student")).isVisible();
    assertThat(page1.locator("#olympds > .gkbody > div > .d-flex.align-items-center > .d-flex > .yn > label:nth-child(4)")).isVisible();
    page1.locator("#olympds > .gkbody > div > .d-flex.align-items-center > .d-flex > .yn > label:nth-child(4)").click();
    page1.locator("#olympdsNlcN").check();
    assertThat(page1.getByText("(a) NCC*")).isVisible();
    assertThat(page1.locator(".ms-0 > div > .d-flex > .yn > label:nth-child(4)")).isVisible();
    page1.locator(".ms-0 > div > .d-flex > .yn > label:nth-child(4)").click();
    page1.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("No")).nth(3).check();
    assertThat(page1.getByText("(b) NSS*")).isVisible();
    page1.locator(".mt-2 > div > .d-flex > .yn > label:nth-child(4)").first().click();
    page1.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("No")).nth(4).check();
    assertThat(page1.getByText("(c) Scouts and Guides*")).isVisible();
    page1.locator("div:nth-child(3) > div > .d-flex > .yn > label:nth-child(4)").click();
    page1.locator("#scoutsN").check();
    assertThat(page1.getByText("(a) Student's Height (in CMs)*")).isVisible();
    page1.locator("#height").click();
	int randomHeight = random.nextInt(heightMax - heightMin + 1) + heightMin;
    System.out.println("Height: " + randomHeight);
    page1.locator("#height").fill(String.valueOf(randomHeight));
    assertThat(page1.getByText("(b) Student's Weight (in KGs)*")).isVisible();
    page1.locator("#weight").click();

	int randomWeight = random.nextInt(weightMax - weightMin + 1) + weightMin;
    System.out.println("Weight: " + randomWeight);
    page1.locator("#weight").fill(String.valueOf(randomWeight));

    assertThat(page1.getByText("4.3.6 Approximate Distance of")).isVisible();
    page1.locator("#schoolDistance").selectOption("2");
    assertThat(page1.getByText("4.3.7 Completed Highest")).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
    assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Facility data has been saved"))).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next")).click();
    assertThat(page1.getByText("General Information of Student").nth(1)).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
    assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Are you sure you want to"))).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();
    assertThat(page1.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Data completion is complete."))).isVisible();
    assertThat(page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next Student"))).isVisible();
    page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next Student")).click();
	System.out.println("-----------GP EP FP ENDED : " + (i) + " -----------");
		 
}
		}
		
	}

}
