package TestSteps;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.bonigarcia.wdm.WebDriverManager;

public class MakeMyTripTest {

	WebDriver driver;
	@BeforeClass
	public void setup()
	{
		WebDriverManager.chromedriver().setup();
		driver = new ChromeDriver();
		driver.get("https://www.makemytrip.com/");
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
		driver.findElement(By.xpath("//*[@class='commonModal__close']")).click();

        Thread.sleep(2000); 
        driver.findElement(By.tagName("body")).click(); 
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // FROM City
        WebElement from = driver.findElement(By.id("fromCity"));
        from.click();
        driver.findElement(By.xpath("//input[@placeholder='From']")).sendKeys("Mumbai");
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//p[contains(text(),'Mumbai, India')]"))).click();

        // TO City
        WebElement to = driver.findElement(By.id("toCity"));
        to.click();
        driver.findElement(By.xpath("//input[@placeholder='To']")).sendKeys("Bangalore");
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//p[contains(text(),'Bengaluru, India')]"))).click();

        // Select today's date
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("d"));
        System.out.println(today);        
        driver.findElement(By.xpath("//div[@aria-label='Tue Dec 02 2025']")).click();
        
       
        // Search Flights
       WebElement search =  driver.findElement(By.xpath("//a[text()='Search']"));
       JavascriptExecutor js = (JavascriptExecutor) driver;
       js.executeScript("arguments[0].click();", search);

        // Wait for flight list
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class,'fli-list')]")));

        // Fetch all flights
        List<WebElement> flights = driver.findElements(By.xpath("//div[contains(@class,'fli-list')]"));

        System.out.println("Total Flights Found: " + flights.size());
        System.out.println("----------------------------------------");

        for (WebElement flight : flights) {
            String airline = flight.findElement(By.xpath(".//p[@class='boldFont blackText airlineName']")).getText();
            String time = flight.findElement(By.xpath(".//div[@class='timingOptionOuter']//p")).getText();
            String price = flight.findElement(By.xpath(".//p[contains(@class,'price')]")).getText();

            System.out.println("Airline: " + airline + " | Time: " + time + " | Price: " + price);
        }
}
}
