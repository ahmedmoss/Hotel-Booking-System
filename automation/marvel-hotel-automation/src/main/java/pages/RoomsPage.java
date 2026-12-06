package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RoomsPage extends RoomBasePage {

    public RoomsPage(WebDriver driver) {
        super(driver);
    }

    // Locators
    private final By roomCardsLocator = By.cssSelector("#roomGrid article.room-card");
    private final By resultSummaryLocator = By.id("resultSummary");
    private final By checkAvailabilityButtonLocator = By.cssSelector("#searchForm button[type='submit']");
    private final By checkInLocator = By.id("checkIn");
    private final By checkOutLocator = By.id("checkOut");
    private final By guestsLocator = By.id("guests");

    // Methods
    public void waitForRooms() {
        wait.until(ExpectedConditions.presenceOfElementLocated(roomCardsLocator));
    }

    public int roomCount() {
        return countOf(roomCardsLocator);
    }

    public List<String> roomIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement card : findAll(roomCardsLocator)) {
            ids.add(card.getAttribute("data-room"));
        }
        return ids;
    }

    public boolean isRoomShown(String roomId) {
        return exists(card(roomId));
    }

    public boolean hasChooseButton(String roomId) {
        return exists(By.cssSelector("#roomGrid [data-book='" + roomId + "']"));
    }

    public String roomName(String roomId) {
        return driver.findElement(card(roomId)).findElement(By.cssSelector("h3")).getText().trim();
    }

    public String roomType(String roomId) {
        return driver.findElement(card(roomId)).findElement(By.cssSelector(".card-body p.eyebrow")).getText().trim();
    }

    public int roomPrice(String roomId) {
        return numberIn(driver.findElement(card(roomId)).findElement(By.cssSelector(".price")).getText());
    }

    public int roomCapacity(String roomId) {
        return numberIn(driver.findElement(card(roomId)).findElement(By.cssSelector(".amenities span")).getText());
    }

    public boolean cardShowsRoomNumber(String roomId) {
        return driver.findElement(card(roomId)).getText().contains(roomId);
    }

    public List<String> shownTypes() {
        List<String> types = new ArrayList<>();
        for (WebElement card : findAll(roomCardsLocator)) {
            types.add(card.findElement(By.cssSelector(".card-body p.eyebrow")).getText().trim());
        }
        return types;
    }

    public void chooseType(String type) {
        myClick(By.cssSelector(".chip[data-filter='" + type + "']"));
        wait.until(ExpectedConditions.attributeContains(By.cssSelector(".chip.selected"), "data-filter", type));
    }

    public void checkAvailability(LocalDate from, int guestCount) {
        setDate(checkInLocator, from);
        setDate(checkOutLocator, from.plusDays(2));
        new Select(waitForVisible(guestsLocator)).selectByValue(String.valueOf(guestCount));
        myClick(checkAvailabilityButtonLocator);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(resultSummaryLocator, "available"));
    }

    public String resultSummary() {
        return driver.findElement(resultSummaryLocator).getText().trim();
    }

    // el controls di (price, availability, search) lessa mesh fel page (BUG-01/02/03), el test by-check 3alehom el awel
    public boolean hasPriceFields() {
        return exists(By.id("minPrice")) && exists(By.id("maxPrice"));
    }

    public void setPriceRange(String min, String max) {
        type(By.id("minPrice"), min);
        type(By.id("maxPrice"), max);
    }

    public boolean hasAvailabilityFilter() {
        return exists(By.cssSelector("[data-availability]"));
    }

    public void chooseAvailability(String value) {
        myClick(By.cssSelector("[data-availability='" + value + "']"));
    }

    public boolean hasSearchBox() {
        return exists(By.id("roomSearch")) || exists(By.cssSelector("#searchForm input[type='search']"));
    }

    public void search(String keyword) {
        type(By.cssSelector("#searchForm input[type='search'], #roomSearch"), keyword);
        myClick(checkAvailabilityButtonLocator);
    }

    // el date bangeeb-ha bel script, el typing by-ekhtelef 7asab el browser
    private void setDate(By field, LocalDate date) {
        WebElement input = waitForVisible(field);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                input, date.toString());
    }

    private By card(String roomId) {
        return By.cssSelector("#roomGrid article.room-card[data-room='" + roomId + "']");
    }
}
