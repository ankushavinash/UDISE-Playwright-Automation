import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.Random;

public class Demo {
    	public static void main(String[] args) {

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
        page1.pause();
		 
}
		
		
	}

}
