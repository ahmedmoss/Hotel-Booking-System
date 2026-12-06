package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AuthPage extends BasePage {
    public By signInBtn = By.id("authButton");
    public By signOutBtn = By.id("logoutButton");
    public By welcomeText = By.id("welcome");
    public By adminNavTab = By.id("adminNav");
    public By myBookingsTab = By.cssSelector("button[data-view='bookings']");

    public By authDialog = By.id("authDialog");
    public By toggleAuthBtn = By.id("toggleAuth");
    public By nameInput = By.id("userName");
    public By emailInput = By.id("userEmail");
    public By passwordInput = By.id("userPassword");
    public By submitBtn = By.id("authSubmit");
    public By authErrorMsg = By.id("authError");
    public By closeModalBtn = By.cssSelector("button[data-close='authDialog']");

    public By adminViewSection = By.id("adminView");
    public By bookingsViewSection = By.id("bookingsView");

    public AuthPage(WebDriver driver) {
        super(driver);
    }

    public void openAuthModal() {
        wait.until(d -> {
            WebElement dialog = d.findElement(authDialog);
            if (!dialog.isDisplayed()) {
                d.findElement(signInBtn).click();
            }
            return dialog.isDisplayed();
        });
    }
    public void switchToRegisterMode() { openAuthModal(); click(toggleAuthBtn); }

    public void login(String email, String password) {
        openAuthModal();
        type(emailInput, email);
        type(passwordInput, password);
        click(submitBtn);
    }

    public void loginAsDemoGuest() { login("guest@marvel.test", "Hero123!"); }
    public void loginAsDemoAdmin() { login("admin@marvel.test", "Assemble123!"); }

    public void register(String name, String email, String password) {
        switchToRegisterMode();
        type(nameInput, name);
        type(emailInput, email);
        type(passwordInput, password);
        click(submitBtn);
    }

    public void logout() { click(signOutBtn); }
    public boolean isLoggedIn() { return isDisplayed(signOutBtn); }
    public boolean isAdminTabVisible() { return isDisplayed(adminNavTab); }
    public String getWelcomeMessage() { return getText(welcomeText); }
    public String getErrorMessage() { return getText(authErrorMsg); }
}