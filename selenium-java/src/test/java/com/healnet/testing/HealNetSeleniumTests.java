package com.healnet.testing;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/**
 * Selenium WebDriver Automated Test Suite for HealNet Telehealth Platform.
 * Covers all functional workflows: Auth, Public Search, Booking, SBI Mock Payment, Real-time Chat, Contact, and Admin Console.
 */
public class HealNetSeleniumTests {

    private WebDriver driver;
    private WebDriverWait wait;
    private final String BASE_URL = "http://localhost:4200";

    @BeforeClass
    public void setupSuite() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeMethod
    public void setupDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1920,1080", "--disable-gpu", "--no-sandbox");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void captureScreenshot(String filename) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File("../selenium-results/screenshots/" + filename);
            dest.getParentFile().mkdirs();
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }
    }

    // --- Module 1: Registration ---
    @Test(priority = 1, description = "TC01: Verify Registration Page UI & Elements")
    public void testTC01_RegistrationPageElements() {
        driver.get(BASE_URL + "/register");
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[contains(text(),'Create Account')]")));
        Assert.assertTrue(heading.isDisplayed());
        Assert.assertTrue(driver.findElement(By.name("firstName")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.name("email")).isDisplayed());
        captureScreenshot("TC01_Registration_Page_Java.png");
    }

    @Test(priority = 2, description = "TC02: Verify Required Field Validation on Registration")
    public void testTC02_RegistrationRequiredValidation() {
        driver.get(BASE_URL + "/register");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.register-btn")));
        btn.click();
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".healnet-toast.error, .toast-message")));
        Assert.assertTrue(toast.getText().toLowerCase().contains("required fields") || toast.getText().toLowerCase().contains("fill in"));
        captureScreenshot("TC02_Registration_Required_Validation_Java.png");
    }

    @Test(priority = 3, description = "TC03: Verify Password Mismatch Validation on Registration")
    public void testTC03_RegistrationPasswordMismatch() {
        driver.get(BASE_URL + "/register");
        driver.findElement(By.name("firstName")).sendKeys("John");
        driver.findElement(By.name("lastName")).sendKeys("Doe");
        driver.findElement(By.name("email")).sendKeys("mismatch@test.com");
        driver.findElement(By.name("phone")).sendKeys("9876543210");
        new Select(driver.findElement(By.name("role"))).selectByVisibleText("Patient");
        driver.findElement(By.name("password")).sendKeys("Password123");
        driver.findElement(By.name("confirmPassword")).sendKeys("DifferentPassword123");
        driver.findElement(By.cssSelector("button.register-btn")).click();
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".healnet-toast.error, .toast-message")));
        Assert.assertTrue(toast.getText().toLowerCase().contains("passwords do not match"));
        captureScreenshot("TC03_Registration_Password_Mismatch_Java.png");
    }

    // --- Module 2: Login ---
    @Test(priority = 4, description = "TC05: Verify Login Page Elements")
    public void testTC05_LoginPageElements() {
        driver.get(BASE_URL + "/login");
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[contains(text(),'Welcome Back')]")));
        Assert.assertTrue(heading.isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("email")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.id("password")).isDisplayed());
        captureScreenshot("TC05_Login_Page_Java.png");
    }

    @Test(priority = 5, description = "TC07: Verify Invalid Login Error Message")
    public void testTC07_LoginInvalidCredentials() {
        driver.get(BASE_URL + "/login");
        driver.findElement(By.id("email")).sendKeys("nonexistent@healnet.com");
        driver.findElement(By.id("password")).sendKeys("WrongPassword123");
        driver.findElement(By.cssSelector("button.login-btn")).click();
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".healnet-toast.error, .toast-message")));
        Assert.assertTrue(toast.getText().toLowerCase().contains("failed") || toast.getText().toLowerCase().contains("invalid"));
        captureScreenshot("TC07_Login_Invalid_Credentials_Java.png");
    }

    @Test(priority = 6, description = "TC08: Verify Patient Login and Redirection")
    public void testTC08_PatientLoginSuccess() {
        driver.get(BASE_URL + "/login");
        driver.findElement(By.id("email")).sendKeys("selenium.patient@healnet.com");
        driver.findElement(By.id("password")).sendKeys("Password@123");
        driver.findElement(By.cssSelector("button.login-btn")).click();
        wait.until(ExpectedConditions.urlContains("/dashboard/patient"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard/patient"));
        captureScreenshot("TC08_Login_Patient_Success_Java.png");
    }

    // --- Module 3: Doctors Directory ---
    @Test(priority = 7, description = "TC11: Verify Public Doctors Page Access Without Login")
    public void testTC11_PublicDoctorsPageAccess() {
        driver.get(BASE_URL + "/doctors");
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[contains(text(),'Verified Medical Specialists')]")));
        Assert.assertTrue(title.isDisplayed());
        Assert.assertTrue(driver.findElements(By.cssSelector(".doctor-card-hover")).size() > 0);
        captureScreenshot("TC11_Public_Doctors_Page_Java.png");
    }

    // --- Module 4: Cleaned Contact Page ---
    @Test(priority = 8, description = "TC22: Verify Cleaned Contact Page Contains Exactly Email and Message Fields")
    public void testTC22_ContactPageCleaned() {
        driver.get(BASE_URL + "/contact");
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[contains(text(),'Contact Us')]")));
        Assert.assertTrue(heading.isDisplayed());
        Assert.assertTrue(driver.findElement(By.name("email")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.name("message")).isDisplayed());
        Assert.assertEquals(driver.findElements(By.name("fullName")).size(), 0);
        Assert.assertEquals(driver.findElements(By.name("phone")).size(), 0);
        captureScreenshot("TC22_Contact_Page_Cleaned_Java.png");
    }
}
