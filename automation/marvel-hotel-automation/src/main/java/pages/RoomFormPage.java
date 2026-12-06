package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RoomFormPage extends RoomBasePage {

    public RoomFormPage(WebDriver driver) {
        super(driver);
    }

    // Locators
    private final By adminNavLocator = By.id("adminNav");
    private final By roomFormLocator = By.id("roomForm");
    private final By roomNameLocator = By.id("roomName");
    private final By roomTypeLocator = By.id("roomType");
    private final By roomPriceLocator = By.id("roomPrice");
    private final By roomCapacityLocator = By.id("roomCapacity");
    private final By addRoomButtonLocator = By.cssSelector("#roomForm button[type='submit']");
    private final By noticeLocator = By.id("notice");
    private final By adminRoomNamesLocator = By.cssSelector("#adminRooms form.admin-room h3");

    // Methods
    public void openRoomControl() {
        myClick(adminNavLocator);
        waitForVisible(roomFormLocator);
    }

    public void addRoom(String name, String type, String price, String capacity) {
        type(roomNameLocator, name);
        selectByText(roomTypeLocator, type);
        type(roomPriceLocator, price);
        type(roomCapacityLocator, capacity);
        myClick(addRoomButtonLocator);
    }

    public String addFormValidationMessage(String fieldId) {
        return browserValidationMessage(By.id(fieldId));
    }

    public boolean isRoomListed(String name) {
        for (WebElement heading : findAll(adminRoomNamesLocator)) {
            if (heading.getText().trim().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public String idByName(String name) {
        return wait.until(d -> {
            try {
                for (WebElement form : d.findElements(By.cssSelector("#adminRooms form.admin-room"))) {
                    if (form.findElement(By.cssSelector("h3")).getText().trim().equals(name)) {
                        return form.getAttribute("data-edit-room");
                    }
                }
                return null;
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                return null;
            }
        });
    }

    public String notice() {
        wait.until(d -> {
            String text = d.findElement(noticeLocator).getText().trim();
            return !text.isEmpty() && !text.startsWith("Welcome");
        });
        return driver.findElement(noticeLocator).getText().trim();
    }

    public String status(String roomId) {
        return driver.findElement(row(roomId)).findElement(By.cssSelector("small")).getText().trim();
    }

    public String rateValue(String roomId) {
        return driver.findElement(row(roomId)).findElement(By.cssSelector("input[name='price']")).getAttribute("value");
    }

    public String capacityValue(String roomId) {
        return driver.findElement(row(roomId)).findElement(By.cssSelector("input[name='capacity']")).getAttribute("value");
    }

    public void setRate(String roomId, String value) {
        type(driver.findElement(row(roomId)).findElement(By.cssSelector("input[name='price']")), value);
    }

    public void setCapacity(String roomId, String value) {
        type(driver.findElement(row(roomId)).findElement(By.cssSelector("input[name='capacity']")), value);
    }

    public String rowValidationMessage(String roomId, String field) {
        return browserValidationMessage(driver.findElement(row(roomId)).findElement(By.cssSelector("input[name='" + field + "']")));
    }

    public void save(String roomId) {
        myClick(driver.findElement(row(roomId)).findElement(By.cssSelector("button[type='submit']")));
    }

    public void setAvailability(String roomId, boolean available) {
        String wanted = available ? "Open for bookings" : "Unavailable";
        if (status(roomId).contains(wanted)) {
            return;
        }
        myClick(By.cssSelector("#adminRooms [data-toggle-room='" + roomId + "']"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("#adminRooms form.admin-room[data-edit-room='" + roomId + "'] small"), wanted));
    }

    // mafeesh delete fel app, fa bansakkar el ghorfa bas
    public void hideRoomNamed(String name) {
        String id = idByName(name);
        if (id != null) {
            setAvailability(id, false);
        }
    }

    private By row(String roomId) {
        return By.cssSelector("#adminRooms form.admin-room[data-edit-room='" + roomId + "']");
    }
}
