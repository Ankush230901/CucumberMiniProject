package com.pages;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DeleteUserPage {

    WebDriver driver;

    public DeleteUserPage(WebDriver driver) {
        this.driver = driver;
    }

    public void deleteUser(String username) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            // Wait for page to load completely
            wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));

            // Check if element is inside an iframe
            if (driver.findElements(By.tagName("iframe")).size() > 0) {
                driver.switchTo().frame(0); // Adjust index or use name/id if known
            }

            // Locate the username input field
            By usernameInputLocator = By.xpath("//label[contains(text(),'Username')]/following::input[1]");
            WebElement usernameInput = wait.until(ExpectedConditions.presenceOfElementLocated(usernameInputLocator));

            // Clear and enter the username
            usernameInput.clear();
            usernameInput.sendKeys(username);

            // Locate and click the delete button
            By deleteButtonLocator = By.xpath("//button[contains(text(),'Delete')]");
            WebElement deleteButton = wait.until(ExpectedConditions.elementToBeClickable(deleteButtonLocator));
            deleteButton.click();

            // Wait until the user no longer appears in the list
            By userRowLocator = By.xpath("//td[text()='" + username + "']");
            wait.until(ExpectedConditions.invisibilityOfElementLocated(userRowLocator));

            // Switch back to default content if iframe was used
            driver.switchTo().defaultContent();

        } catch (TimeoutException e) {
            System.out.println("Timeout: Element not found within wait time.");
            e.printStackTrace();
        } catch (NoSuchElementException e) {
            System.out.println("NoSuchElement: Element not found in DOM.");
            e.printStackTrace();
        } catch (StaleElementReferenceException e) {
            System.out.println("StaleElement: Retrying...");
            deleteUser(username); // Retry once
        } catch (Exception e) {
            System.out.println("Unexpected error occurred.");
            e.printStackTrace();
        }
    }
}