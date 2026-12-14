package com.employee;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) throws IOException {

        // 1. Read test data from CSV
        List<String[]> employees = CSVReader.readCSV();

        // 2. Declare test counters
        int passed = 0;
        int failed = 0;

        // 3. Launch Chrome
        WebDriver driver = new ChromeDriver();

        try {

            driver.manage().window().maximize();

            // 4. Loop through each employee record
            for (String[] data : employees) {

                String name = data[0];
                String email = data[1];
                String departmentName = data[2];
                String salary = data[3];

                // Generate unique email
                email = System.currentTimeMillis() + "_" + email;

                try {

                    // 5. Open the application
                    driver.get("http://localhost:51684/Default.aspx");

                    // 6. Enter employee name
                    driver.findElement(By.id("NameInput"))
                            .sendKeys(name);

                    // 7. Enter email
                    driver.findElement(By.id("EmailInput"))
                            .sendKeys(email);

                    // 8. Select department
                    Select department = new Select(
                            driver.findElement(By.id("DepartmentInput"))
                    );

                    department.selectByVisibleText(departmentName);

                    // 9. Enter salary
                    driver.findElement(By.id("SalaryInput"))
                            .sendKeys(salary);

                    // 10. Click Add Employee
                    driver.findElement(By.id("SaveButton")).click();

                    // 11. Verify success message
                    String actualResult = driver.findElement(
                            By.id("Message")).getText();

                    String expectedResult = "Employee added.";

                    // 12. Format salary for GridView validation
                    String formattedSalary = String.format(
                            Locale.US, "%,.2f",
                            Double.parseDouble(salary)
                    );

                    // 13. Retrieve GridView rows
                    List<WebElement> rows = driver.findElements(
                            By.cssSelector("#EmployeeGrid tr")
                    );

                    boolean employeeFound = false;

                    // 14. Verify employee details
                    for (WebElement row : rows) {

                        List<WebElement> cells =
                                row.findElements(By.tagName("td"));

                        if (cells.size() >= 5
                                && cells.get(1).getText().equals(name)
                                && cells.get(2).getText().equals(email)
                                && cells.get(3).getText().equals(departmentName)
                                && cells.get(4).getText().equals(formattedSalary)) {

                            employeeFound = true;
                            break;
                        }
                    }

                    // 15. Verify final result
                    if (actualResult.equals(expectedResult)
                            && employeeFound) {

                        System.out.println(name + " - TEST PASSED");
                        passed++;

                    } else {

                        System.out.println(name + " - TEST FAILED");
                        System.out.println("Message: " + actualResult);
                        System.out.println("Employee found: " + employeeFound);
                        failed++;
                    }

                } catch (Exception e) {

                    System.out.println(name + " - TEST FAILED");
                    System.out.println("Error: " + e.getMessage());
                    failed++;
                }
            }

        } finally {

            // 16. Close the browser
            driver.quit();
        }

        // 17. Display test execution summary
        System.out.println("========================");
        System.out.println(" TEST EXECUTION SUMMARY ");
        System.out.println("========================");

        System.out.println("Total Tests : " + employees.size());
        System.out.println("Passed      : " + passed);
        System.out.println("Failed      : " + failed);

        System.out.println("========================");

        if (failed > 0) {
            throw new AssertionError("One or more tests failed");
        }
    }
}