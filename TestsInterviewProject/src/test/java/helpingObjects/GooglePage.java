package helpingObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class GooglePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By SEARCH_INPUT = By.name("q");
    private static final By FIRST_RESULT_HEADER = By.cssSelector("h3");
    private static final By COOKIE_ACCEPT_BUTTON = By.xpath("//button[contains(text(),'I agree')]");
    private static final By BODY_BUTTON = By.cssSelector("body.EM1Mrb");

    public GooglePage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public void open(String url) {
        driver.get(url);
    }

    public void acceptCookiesIfPresent() {
        try {
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(COOKIE_ACCEPT_BUTTON));
            button.click();
        } catch (Exception ignored) {
        }
    }

    public void clickBodyButtonIfPresent() {
        try {
            WebElement button = driver.findElement(BODY_BUTTON);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView(true);", button);
            js.executeScript("arguments[0].click();", button);
        } catch (Exception ignored) {
        }
    }

    public void search(String query) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
        input.clear();
        input.sendKeys(query);
        input.submit();
    }

    public String getFirstResultHeader() {
        WebElement firstHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_RESULT_HEADER));
        return firstHeader.getText();
    }
}
