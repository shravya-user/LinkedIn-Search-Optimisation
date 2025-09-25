package com.linkedin.automation;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;
import java.util.List;

public class LinkedInAutomation {
    public static void main(String[] args) {

        // Setup ChromeDriver
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            // Step 1: Login
            driver.get("https://www.linkedin.com/login");
            driver.findElement(By.id("username")).sendKeys("saishravya2004@gmail.com");
            driver.findElement(By.id("password")).sendKeys("Shravya@2004");
            driver.findElement(By.xpath("//button[@type='submit']")).click();

            // Step 2: Search for hospitals
            WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Search']")
            ));
            searchBox.sendKeys("hospitals");
            searchBox.sendKeys(Keys.RETURN);

            // Step 3: Click People filter
            WebElement peopleBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[text()='People']"))
            );
            peopleBtn.click();

            // Step 4: Loop through all pages
            int page = 1;
            int profileCount = 1;

            while (true) {
                System.out.println("----- Page " + page + " -----");

                // Wait for names to load
                List<WebElement> names = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//span[@dir='ltr']")
                ));

                for (WebElement name : names) {
                    System.out.println(profileCount + ". " + name.getText());
                    profileCount++;
                }

                // 🔎 DEBUG: Print pagination buttons
                List<WebElement> pagination = driver.findElements(
                        By.xpath("//li[contains(@class,'artdeco-pagination__indicator')]")
                );
                System.out.println("Pagination buttons found: " + pagination.size());
                for (WebElement p : pagination) {
                    System.out.println("Button text: " + p.getText());
                }

                // Try to locate Next button
                List<WebElement> nextBtn = driver.findElements(
                        By.xpath("//button[@aria-label='Next' and not(@disabled)]")
                );

                if (!nextBtn.isEmpty()) {
                    System.out.println("✅ Next button found, clicking...");
                    nextBtn.get(0).click();

                    // Wait for page change
                    wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                            By.xpath("//span[@dir='ltr']")
                    ));
                    page++;
                } else {
                    System.out.println("❌ Next button NOT found on this page.");
                    break;
                }
            }

        } catch (Exception e) {
            System.out.println("⚠ Error occurred: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }
}
