package TestSteps;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.bonigarcia.wdm.WebDriverManager;

public class DittoInsurance {
	WebDriver driver;
	@BeforeClass
	public void setup()
	{
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver();
		driver.get("https://app.joinditto.in/fq");
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2000));
	}
	@AfterClass
	public void teardown()
	{
		driver.quit();
	}
	
	@Test
	public void MMTTest() throws InterruptedException, IOException
	{
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // Select Health -> Niva Bupa (ReAssure 2.0) not present so taking ICICI Protect 
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[contains(text(),'ICICI iProtect Smart Plus')]"))).click();
        // Fill form: Name, age, pin, etc.
        driver.findElement(By.xpath("//*[text()='Male']/parent::button")).click();
        driver.findElement(By.name("dob")).sendKeys("06/12/1998");
        driver.findElement(By.xpath("(//*[text()='No']/parent::button)[1]")).click();
        driver.findElement(By.xpath("(//*[text()='No']/parent::button)[2]")).click();
        driver.findElement(By.xpath("(//*[text()='No']/parent::button)[3]")).click();
        driver.findElement(By.xpath("//*[text()='Next']/parent::button")).click();
        
        driver.findElement(By.name("pincode")).sendKeys("560037");
        driver.findElement(By.id("select-education")).click();
        driver.findElement(By.xpath("//*[text()='Graduate'][@role='option']")).click();
        driver.findElement(By.xpath("(//*[text()='Yes']/parent::button)[1]")).click();
        driver.findElement(By.name("annInc")).sendKeys("1000000");
        driver.findElement(By.name("mExpenses")).sendKeys("30000");
        driver.findElement(By.xpath("//*[text()='Next']/parent::button")).click();
        
        

        // Wait for premium page
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(text(),'Base Premium')]")));

        // Extract Base Premium
        String baseText = driver.findElement(By.xpath("//div[contains(text(),'Base Premium')]/following-sibling::div")).getText();
        int basePremium = extractAmount(baseText);

        // Extract Rider Premiums
        List<WebElement> riders = driver.findElements(By.xpath("//div[contains(@class,'rider-item')]//span[@class='price']"));

        int riderTotal = 0;
        for (WebElement rider : riders) {
            riderTotal += extractAmount(rider.getText());
        }

        // Extract GST
        String gstText = driver.findElement(By.xpath("//div[contains(text(),'GST')]/following-sibling::div")).getText();
        int gst = extractAmount(gstText);

        // Extract Total Premium shown
        String totalText = driver.findElement(By.xpath("//div[contains(text(),'Total Premium')]/following-sibling::div")).getText();
        int totalPremiumDisplayed = extractAmount(totalText);

        // Expected Total
        int expected = basePremium + riderTotal + gst;

        System.out.println("Base Premium: " + basePremium);
        System.out.println("Rider Premium Total: " + riderTotal);
        System.out.println("GST: " + gst);
        System.out.println("Expected Total: " + expected);
        System.out.println("Displayed Total: " + totalPremiumDisplayed);

        Assert.assertEquals(totalPremiumDisplayed, expected, "Premium mismatch!");
    }

    public int extractAmount(String text) {
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }


}
