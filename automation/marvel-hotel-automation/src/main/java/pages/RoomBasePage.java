package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

// el BasePage bta3 el team ma lamastoosh, el helpers bta3et el Rooms hena
public class RoomBasePage extends BasePage {

    public RoomBasePage(WebDriver driver) {
        super(driver);
    }

    public void myClick(By locator) {
        myClick(wait.until(ExpectedConditions.elementToBeClickable(locator)));
    }

    public void myClick(WebElement element) {
        // el safha tawila, bascroll lel element el awel 3shan el click yenga7
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center', behavior: 'instant'});", element);
        element.click();
    }

    public void selectByText(By locator, String text) {
        new Select(waitForVisible(locator)).selectByVisibleText(text);
    }

    public void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    public List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    public int countOf(By locator) {
        return driver.findElements(locator).size();
    }

    public boolean exists(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    public int numberIn(String text) {
        // bakhod el arqam bas, zay 3,200 EGP tob2a 3200
        String digits = text.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? -1 : Integer.parseInt(digits);
    }

    public String browserValidationMessage(WebElement field) {
        return String.valueOf(((JavascriptExecutor) driver).executeScript("return arguments[0].validationMessage;", field));
    }

    public String browserValidationMessage(By locator) {
        return browserValidationMessage(driver.findElement(locator));
    }
}
