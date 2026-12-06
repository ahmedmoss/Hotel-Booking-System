package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SignInPage extends RoomBasePage {

    public SignInPage(WebDriver driver) {
        super(driver);
    }

    // Locators
    private final By authButtonLocator = By.id("authButton");
    private final By emailLocator = By.id("userEmail");
    private final By passwordLocator = By.id("userPassword");
    private final By submitLocator = By.id("authSubmit");
    private final By errorLocator = By.id("authError");
    private final By logoutButtonLocator = By.id("logoutButton");

    // Methods
    public void signIn(String userEmail, String userPassword) {
        wait.until(d -> {
            if (!d.findElement(emailLocator).isDisplayed()) {
                d.findElement(authButtonLocator).click();
            }
            return d.findElement(emailLocator).isDisplayed();
        });
        type(emailLocator, userEmail);
        type(passwordLocator, userPassword);
        myClick(submitLocator);
        wait.until(ExpectedConditions.visibilityOfElementLocated(logoutButtonLocator));
    }

    public void signOut() {
        myClick(logoutButtonLocator);
        wait.until(ExpectedConditions.visibilityOfElementLocated(authButtonLocator));
    }

    public boolean isSignedIn() {
        return exists(logoutButtonLocator) && driver.findElement(logoutButtonLocator).isDisplayed();
    }

    public String errorMessage() {
        return driver.findElement(errorLocator).getText().trim();
    }
}
