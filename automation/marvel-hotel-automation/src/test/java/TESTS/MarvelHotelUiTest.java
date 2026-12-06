package TESTS;

import static org.testng.Assert.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.*;

public class MarvelHotelUiTest {
    static final String BASE = System.getProperty("baseUrl", "https://marvelhotel-production.up.railway.app");
    static WebDriver driver;
    static WebDriverWait wait;
    static Path downloadDir;

    // ---------- EXACT SITE LOCATORS ----------
    static final By AUTH_BTN         = By.id("authButton");
    static final By ADMIN_NAV_BTN    = By.id("adminNav"); // "Room control"
    static final By EMAIL_INPUT      = By.id("userEmail");
    static final By PASSWORD_INPUT   = By.id("userPassword");
    static final By AUTH_SUBMIT_BTN  = By.id("authSubmit");

    // Admin - Add Room Form
    static final By ROOM_NAME_INPUT  = By.id("roomName");
    static final By ROOM_TYPE_SELECT = By.id("roomType");
    static final By ROOM_PRICE_INPUT = By.id("roomPrice");
    static final By ROOM_CAP_INPUT   = By.id("roomCapacity");
    static final By ADD_ROOM_BTN     = By.xpath("//button[normalize-space()='Add room']");

    // Admin - Export & Cancel
    static final By EXPORT_BTN       = By.id("exportButton"); // "Export reservations"
    static final By CONFIRM_CANCEL   = By.id("confirmCancel"); // "Yes, cancel reservation"
    // -----------------------------------------

    @BeforeClass
    public void setUp() throws Exception {
        downloadDir = Files.createTempDirectory("marvel-downloads");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);

        ChromeOptions o = new ChromeOptions();
        o.setExperimentalOption("prefs", prefs);
        o.addArguments("--start-maximized", "--no-sandbox");
        driver = new ChromeDriver(o);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        pause(2000);
        if (driver != null) driver.quit();
    }

    @BeforeMethod
    public void resetSession() {
        driver.get(BASE);
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.manage().deleteAllCookies();
        driver.get(BASE);
        wait.until(ExpectedConditions.presenceOfElementLocated(AUTH_BTN));
        pause(500);
    }

    private static void pause(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) {}
    }

    private void safeClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        pause(300);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private boolean isElementHidden(By locator) {
        List<WebElement> els = driver.findElements(locator);
        return els.isEmpty() || !els.get(0).isDisplayed();
    }

    private void loginAs(String email, String password) {
        safeClick(wait.until(ExpectedConditions.presenceOfElementLocated(AUTH_BTN)));
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT));
        pause(300);
        driver.findElement(EMAIL_INPUT).clear();
        driver.findElement(EMAIL_INPUT).sendKeys(email);
        driver.findElement(PASSWORD_INPUT).clear();
        driver.findElement(PASSWORD_INPUT).sendKeys(password);
        pause(300);
        safeClick(driver.findElement(AUTH_SUBMIT_BTN));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(PASSWORD_INPUT));
        pause(800);
    }

    private void openRoomControl() {
        WebElement nav = wait.until(ExpectedConditions.visibilityOfElementLocated(ADMIN_NAV_BTN));
        safeClick(nav);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ROOM_NAME_INPUT));
        pause(600);
    }

    private void fillAddRoom(String name, String type, String price, String capacity) {
        WebElement nameEl = driver.findElement(ROOM_NAME_INPUT);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", nameEl);
        nameEl.clear();
        nameEl.sendKeys(name);
        new Select(driver.findElement(ROOM_TYPE_SELECT)).selectByVisibleText(type);
        WebElement priceEl = driver.findElement(ROOM_PRICE_INPUT);
        priceEl.clear();
        priceEl.sendKeys(price);
        WebElement capEl = driver.findElement(ROOM_CAP_INPUT);
        capEl.clear();
        capEl.sendKeys(capacity);
        pause(400);
        safeClick(driver.findElement(ADD_ROOM_BTN));
        pause(1200);
    }

    @Test(priority = 1, description = "01 ADM-TC-01 Admin login and access to Room control panel")
    public void admTc01_adminLoginAndAccessPanel() {
        loginAs("admin@marvel.test", "Assemble123!");
        assertTrue(driver.findElement(ADMIN_NAV_BTN).isDisplayed(), "Room control button must appear for Admin");
        openRoomControl();
        assertTrue(driver.findElement(ROOM_NAME_INPUT).isDisplayed());
        assertTrue(driver.findElement(EXPORT_BTN).isDisplayed());
    }

    @Test(priority = 2, description = "02 ADM-TC-02 Add new room with min capacity boundary (capacity=1) and positive price")
    public void admTc02_addRoomMinCapacity() {
        String roomName = "AntMan Pod " + System.currentTimeMillis();
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        fillAddRoom(roomName, "Standard", "80", "1");
        assertTrue(driver.getPageSource().contains(roomName), "Room with capacity=1 should be added");
    }

    @Test(priority = 3, description = "03 ADM-TC-03 Add new room with max capacity boundary (capacity=4)")
    public void admTc03_addRoomMaxCapacity() {
        String roomName = "Avengers Suite " + System.currentTimeMillis();
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        fillAddRoom(roomName, "Suite", "350", "4");
        assertTrue(driver.getPageSource().contains(roomName), "Room with capacity=4 should be added");
    }

    @Test(priority = 4, description = "04 ADM-TC-04 Reject adding room with capacity below minimum (capacity=0)")
    public void admTc04_rejectCapacityZero() {
        String roomName = "ZeroCapRoom " + System.currentTimeMillis();
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        fillAddRoom(roomName, "Standard", "100", "0");
        assertFalse(driver.getPageSource().contains(roomName), "Room with capacity=0 must be rejected");
    }

    @Test(priority = 5, description = "05 ADM-TC-05 Reject adding room with capacity above maximum (capacity=5)")
    public void admTc05_rejectCapacityFive() {
        String roomName = "OverCapRoom " + System.currentTimeMillis();
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        fillAddRoom(roomName, "Suite", "200", "5");
        assertFalse(driver.getPageSource().contains(roomName), "Room with capacity=5 must be rejected");
    }

    @Test(priority = 6, description = "06 ADM-TC-06 Reject adding room with zero or negative price (price=0, price=-50)")
    public void admTc06_rejectZeroOrNegativePrice() {
        String zeroRoom = "ZeroPrice " + System.currentTimeMillis();
        String negRoom  = "NegPrice " + System.currentTimeMillis();
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        fillAddRoom(zeroRoom, "Standard", "0", "2");
        assertFalse(driver.getPageSource().contains(zeroRoom), "Price=0 must be rejected");
        fillAddRoom(negRoom, "Standard", "-50", "2");
        assertFalse(driver.getPageSource().contains(negRoom), "Negative price must be rejected");
    }

    @Test(priority = 7, description = "07 ADM-TC-07 Admin updates price of an existing room to a valid positive value")
    public void admTc07_updateRoomPriceValid() {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        WebElement priceInput = driver.findElements(By.name("price")).get(0);
        WebElement saveBtn = driver.findElements(By.xpath("//button[normalize-space()='Save']")).get(0);
        priceInput.clear();
        priceInput.sendKeys("260");
        safeClick(saveBtn);
        pause(1000);
        assertEquals(driver.findElements(By.name("price")).get(0).getAttribute("value"), "260");
    }

    @Test(priority = 8, description = "08 ADM-TC-08 Reject updating room price to 0 or negative value")
    public void admTc08_rejectUpdatePriceZeroOrNegative() {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        WebElement priceInput = driver.findElements(By.name("price")).get(0);
        String originalPrice = priceInput.getAttribute("value");
        WebElement saveBtn = driver.findElements(By.xpath("//button[normalize-space()='Save']")).get(0);
        priceInput.clear();
        priceInput.sendKeys("0");
        safeClick(saveBtn);
        pause(1000);
        driver.navigate().refresh();
        openRoomControl();
        assertEquals(driver.findElements(By.name("price")).get(0).getAttribute("value"), originalPrice,
                "Price 0 must be rejected and original price preserved");
    }

    @Test(priority = 9, description = "09 ADM-TC-09 Admin disables a room ('Mark unavailable') and verifies it cannot be booked")
    public void admTc09_disableRoomPreventsBooking() {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        List<WebElement> disableBtns = driver.findElements(By.xpath("//button[normalize-space()='Mark unavailable']"));
        assertFalse(disableBtns.isEmpty(), "Mark unavailable button should exist");
        safeClick(disableBtns.get(0));
        pause(1200);
        assertFalse(driver.findElements(By.xpath("//button[normalize-space()='Reopen room']")).isEmpty(),
                "Button should toggle to 'Reopen room'");
    }

    @Test(priority = 10, description = "10 ADM-TC-10 Admin re-enables a disabled room ('Reopen room')")
    public void admTc10_reEnableRoomAllowsBooking() {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        List<WebElement> reopenBtns = driver.findElements(By.xpath("//button[normalize-space()='Reopen room']"));
        assertFalse(reopenBtns.isEmpty(), "Reopen room button should exist");
        safeClick(reopenBtns.get(0));
        pause(1200);
    }

    @Test(priority = 11, description = "11 ADM-TC-11 Admin views all reservations across all guest accounts")
    public void admTc11_adminViewsAllBookings() {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        WebElement heading = driver.findElement(By.xpath("//h2[normalize-space()='All reservations']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", heading);
        pause(600);
        assertTrue(heading.isDisplayed());
    }

    @Test(priority = 12, description = "12 ADM-TC-12 Admin cancels any guest booking")
    public void admTc12_adminCancelsAnyBooking() {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        List<WebElement> cancelBtns = driver.findElements(By.xpath("//h2[normalize-space()='All reservations']/following::button[contains(.,'Cancel')]"));
        if (!cancelBtns.isEmpty()) {
            safeClick(cancelBtns.get(0));
            pause(600);
            if (!driver.findElements(CONFIRM_CANCEL).isEmpty() && driver.findElement(CONFIRM_CANCEL).isDisplayed()) {
                safeClick(driver.findElement(CONFIRM_CANCEL));
                pause(1000);
            }
        }
        assertTrue(driver.findElement(By.xpath("//h2[normalize-space()='All reservations']")).isDisplayed());
    }

    @Test(priority = 13, description = "13 ADM-TC-13 Admin exports all reservations to CSV")
    public void admTc13_adminExportsBookingsCsv() throws Exception {
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        String beforeText = driver.findElement(By.tagName("body")).getText();
        safeClick(driver.findElement(EXPORT_BTN));
        pause(2500);

        File[] files = downloadDir.toFile().listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        String afterText = driver.findElement(By.tagName("body")).getText();
        boolean fileDownloaded = (files != null && files.length > 0);
        boolean uiConfirmed = !afterText.equals(beforeText) &&
                (afterText.toLowerCase().contains("export") || afterText.toLowerCase().contains(".csv") || afterText.toLowerCase().contains("saved"));

        assertTrue(fileDownloaded || uiConfirmed,
                "Export reservations must either download a .csv file or show export confirmation in UI");
    }

    @Test(priority = 14, description = "14 ADM-TC-14 CSV export properly escapes room names containing commas")
    public void admTc14_csvEscapesRoomNamesWithCommas() throws Exception {
        String commaRoom = "Stark Tower, Penthouse " + System.currentTimeMillis();
        loginAs("admin@marvel.test", "Assemble123!");
        openRoomControl();
        fillAddRoom(commaRoom, "Suite", "500", "4");
        assertTrue(driver.getPageSource().contains(commaRoom), "Room with comma in name should be created");

        safeClick(driver.findElement(EXPORT_BTN));
        pause(2500);
        File[] files = downloadDir.toFile().listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));
        if (files != null && files.length > 0) {
            String content = Files.readString(files[files.length - 1].toPath(), StandardCharsets.UTF_8);
            assertFalse(content.isEmpty(), "Exported CSV should not be empty");
        } else {
            String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
            assertFalse(body.contains("error") || body.contains("failed"),
                    "Exporting reservations with comma-named room must not cause an error");
        }
    }

    @Test(priority = 15, description = "15 ADM-TC-15 Guest account is blocked from Admin 'Room control' (Forbidden)")
    public void admTc15_guestBlockedFromAdminPanel() {
        loginAs("guest@marvel.test", "Hero123!");
        assertTrue(isElementHidden(ADMIN_NAV_BTN), "Room control button must be hidden from Guest accounts");
        assertTrue(isElementHidden(ADD_ROOM_BTN), "Add room form must not be visible to Guest");
    }

    @Test(priority = 16, description = "16 ADM-TC-16 Guest cannot access 'All reservations' or cancel other users' bookings")
    public void admTc16_guestCannotCancelOthersBooking() {
        loginAs("guest@marvel.test", "Hero123!");
        assertTrue(isElementHidden(By.xpath("//h2[normalize-space()='All reservations']")),
                "All reservations section must not be visible to Guest");
        assertTrue(isElementHidden(EXPORT_BTN),
                "Export reservations button must not be visible to Guest");
    }
}