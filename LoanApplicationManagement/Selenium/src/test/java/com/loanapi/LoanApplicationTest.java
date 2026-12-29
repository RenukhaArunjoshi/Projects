package com.loanapi;

import java.time.Duration;
import java.util.UUID;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoanApplicationTest {

    @Test
    public void submitsLoanAndSavesApplicantDetails() {
        String baseUrl = System.getProperty("loan.baseUrl", "http://localhost:51842").replaceAll("/+$", "");
        String runId = UUID.randomUUID().toString().substring(0, 8);
        String customerName = "Taylor Fiction " + runId;
        String email = "taylor." + runId + "@example.test";
        String status = "Pending";

        WebDriver driver = new ChromeDriver();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.get(baseUrl + "/Default.aspx");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loanForm")));
            driver.findElement(By.id("customerName")).sendKeys(customerName);
            driver.findElement(By.id("email")).sendKeys(email);
            driver.findElement(By.id("amount")).sendKeys("15000");
            driver.findElement(By.id("term")).sendKeys("48");
            new Select(driver.findElement(By.id("status"))).selectByVisibleText(status);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("save"))).click();

            wait.until(ExpectedConditions.urlContains("/LoanConfirmation.aspx?id="));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("applicantDetailsForm")));
            assertEquals(driver.findElement(By.id("confirmedCustomerName")).getText(), customerName);
            assertEquals(driver.findElement(By.id("confirmedEmail")).getText(), email);
            assertEquals(driver.findElement(By.id("confirmedStatus")).getText(), status);
            String loanId = driver.findElement(By.id("confirmedLoanId")).getText();
            assertTrue(loanId.matches("[1-9][0-9]*"), "Expected a positive loan ID");
            assertEquals(driver.getCurrentUrl().split("\\?", 2)[1], "id=" + loanId);

            driver.findElement(By.id("applicantSsn")).sendKeys("000-00-1234");
            driver.findElement(By.id("applicantAge")).sendKeys("32");
            new Select(driver.findElement(By.id("employmentStatus"))).selectByVisibleText("Employed");
            driver.findElement(By.id("annualIncome")).sendKeys("45000");
            driver.findElement(By.id("saveApplicantDetails")).click();

            By message = By.id("applicantDetailsMessage");
            wait.until(ExpectedConditions.textToBe(message, "Applicant details saved for this session."));
            assertEquals(driver.findElement(By.id("maskedApplicantSsn")).getText(), "***-**-1234");
            assertEquals(driver.findElement(By.id("applicantAge")).getDomProperty("value"), "32");
            assertEquals(new Select(driver.findElement(By.id("employmentStatus")))
                    .getFirstSelectedOption().getText(), "Employed");
            assertEquals(driver.findElement(By.id("annualIncome")).getDomProperty("value"), "45000");
        } finally {
            driver.quit();
        }
    }
}
