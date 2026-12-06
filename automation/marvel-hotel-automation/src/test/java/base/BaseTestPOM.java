package base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import pages.AuthPage;
import pages.RoomsPage;
import pages.Locators;
import java.time.Duration;

public class BaseTestPOM {

    public WebDriver driver;
    public WebDriverWait wait;
    public AuthPage authPage;
    public RoomsPage roomsPage;
    public final String BASE_URL = Locators.TestData.ROOMS_URL;

    @BeforeMethod
    public void setUp() {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("-private");
        driver = new FirefoxDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        initPageObjects();
        driver.get(BASE_URL);
    }

    protected void initPageObjects() {
        authPage = new AuthPage(driver);
        roomsPage = new RoomsPage(driver);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public void loginAsGuest() throws InterruptedException {
        authPage.loginAsDemoGuest();
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Auth.SIGN_OUT_BTN));
        Thread.sleep(1000);
    }

    public void loginAsGuest2() throws InterruptedException {
        authPage.login(Locators.TestData.GUEST2_EMAIL, Locators.TestData.GUEST2_PASSWORD);
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Auth.SIGN_OUT_BTN));
        Thread.sleep(1000);
    }

    public void loginAsAdmin() throws InterruptedException {
        authPage.loginAsDemoAdmin();
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Auth.SIGN_OUT_BTN));
        Thread.sleep(1000);
    }

    public void signOut() throws InterruptedException {
        authPage.logout();
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Auth.SIGN_IN_BTN));
        Thread.sleep(500);
    }

    public void clickElement(org.openqa.selenium.By locator) {
        org.openqa.selenium.WebElement el = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated(locator));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
        try {
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (Exception e) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    public void typeInto(org.openqa.selenium.By locator, String text) {
        org.openqa.selenium.WebElement el = wait.until(
                org.openqa.selenium.support.ui.ExpectedConditions.presenceOfElementLocated(locator));
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", el);
        if ("date".equalsIgnoreCase(el.getAttribute("type"))) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    el, text);
        } else {
            el = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(locator));
            el.click();
            el.clear();
            el.sendKeys(text);
        }
    }

    public void setBookingForm(String checkIn, String checkOut, String guests) throws InterruptedException {
        typeInto(Locators.Rooms.CHECK_IN_INPUT, checkIn);
        Thread.sleep(500);
        typeInto(Locators.Rooms.CHECK_OUT_INPUT, checkOut);
        Thread.sleep(500);
        org.openqa.selenium.WebElement guestsEl = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Rooms.GUESTS_SELECT));
        new org.openqa.selenium.support.ui.Select(guestsEl).selectByValue(guests);
        Thread.sleep(500);
    }

    public void openMyBookings() throws InterruptedException {
        clickElement(Locators.Auth.MY_BOOKINGS_BTN);
        Thread.sleep(1500);
    }

    public void verifyBookingStatus(String expectedStatus) {
        org.openqa.selenium.WebElement statusElement = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Bookings.LEGACY_STATUS_SPAN));
        org.testng.Assert.assertEquals(statusElement.getText().trim(), expectedStatus, "Booking status is not " + expectedStatus);
    }

    public void cancelBooking() throws InterruptedException {
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Bookings.BOOKING_CARDS));
        Thread.sleep(2000);
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(Locators.Bookings.LEGACY_CANCEL_BTN));
        clickElement(Locators.Bookings.LEGACY_CANCEL_BTN);
        Thread.sleep(2000);
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(Locators.Bookings.CONFIRM_CANCEL_BTN));
        clickElement(Locators.Bookings.CONFIRM_CANCEL_BTN);
        Thread.sleep(4000);
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(Locators.Bookings.LEGACY_STATUS_SPAN));
        Thread.sleep(1000);
    }
}
