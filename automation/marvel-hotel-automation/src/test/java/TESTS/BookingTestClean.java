package TESTS;

import base.BaseTestPOM;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.Locators;

public class BookingTestClean extends BaseTestPOM {

    @Test(description = "TC01 - Verify Booking with Valid Data")
    public void tc01_verifyBookingWithValidData() throws InterruptedException {
        loginAsGuest();
        setBookingForm("2026-12-10", "2026-12-11", "2");
        clickElement(Locators.Rooms.ROOM_1_SELECT_BTN);
        Thread.sleep(1000);
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(3000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
    }

    @Test(description = "TC02 - Verify Total Price Calculation for One Night")
    public void tc02_verifyTotalPriceCalculation() throws InterruptedException {
        loginAsGuest();
        setBookingForm("2027-01-10", "2027-01-11", "1");
        clickElement(Locators.Rooms.ROOM_4_SELECT_BTN);
        Thread.sleep(1000);
        WebElement totalPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Rooms.TOTAL_PRICE_1750));
        Assert.assertTrue(totalPrice.getText().contains("1,750"), "Total price should contain 1,750");
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(3000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
    }

    @Test(description = "TC03 - Verify Total Price Calculation for Three Nights")
    public void tc03_verifyTotalPriceForThreeNights() throws InterruptedException {
        loginAsGuest();
        setBookingForm("2027-01-10", "2027-01-13", "1");
        clickElement(Locators.Rooms.ROOM_2_SELECT_BTN);
        Thread.sleep(1000);
        WebElement totalPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Rooms.TOTAL_PRICE_7200));
        Assert.assertTrue(totalPrice.getText().contains("7,200"), "Total price should contain 7,200 for 3 nights");
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(3000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
    }

    @Test(description = "TC04 - Verify Booking Price Remains Unchanged After Admin Updates Room Price")
    public void tc04_verifyBookingPriceImmutabilityAfterAdminUpdate() throws InterruptedException {
        loginAsGuest();
        setBookingForm("2027-01-14", "2027-01-17", "1");
        clickElement(Locators.Rooms.ROOM_2_SELECT_BTN);
        Thread.sleep(1500);
        WebElement totalPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Rooms.TOTAL_PRICE_7200));
        Assert.assertTrue(totalPrice.getText().contains("7,200"), "Total price should contain 7,200 for 3 nights at 2,400/night");
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(4000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
        signOut();

        loginAsAdmin();
        clickElement(Locators.Admin.ADMIN_NAV_BTN);
        Thread.sleep(2500);
        WebElement priceInput = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Admin.LEGACY_PRICE_INPUT_2400));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", priceInput);
        priceInput.clear();
        priceInput.sendKeys("3800");
        Thread.sleep(500);
        clickElement(Locators.Admin.LEGACY_SAVE_PRICE_BTN);
        Thread.sleep(2500);
        signOut();

        loginAsGuest();
        openMyBookings();
        WebElement bookingTotalPrice = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Bookings.LEGACY_TOTAL_PRICE));
        String actualPrice = bookingTotalPrice.getText().trim().replaceAll("[^\\d,]", "");
        Assert.assertTrue(actualPrice.contains("7,200") || actualPrice.contains("7200"),
                "Booking price should remain 7,200 EGP (was booked at 2,400/night), but found: " + actualPrice);
    }

    @Test(description = "TC05 - Verify Two Guests Can Book Same Room on Different Dates")
    public void tc05_verifyTwoGuestsBookSameRoomDifferentDates() throws InterruptedException {
        loginAsGuest();
        setBookingForm("2027-01-10", "2027-01-15", "1");
        clickElement(Locators.Rooms.ROOM_3_SELECT_BTN);
        Thread.sleep(2000);
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(5000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
        signOut();

        loginAsGuest2();
        setBookingForm("2027-01-15", "2027-01-18", "1");
        clickElement(Locators.Rooms.ROOM_3_SELECT_BTN);
        Thread.sleep(2000);
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(5000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
    }

    @Test(description = "TC06 - Verify Booking Cancellation")
    public void tc06_verifyBookingCancellation() throws InterruptedException {
        loginAsGuest2();
        setBookingForm("2027-01-01", "2027-01-03", "1");
        clickElement(Locators.Rooms.ROOM_2_SELECT_BTN);
        Thread.sleep(1500);
        clickElement(Locators.Rooms.CONFIRM_BOOKING_BTN);
        Thread.sleep(5000);
        openMyBookings();
        verifyBookingStatus("CONFIRMED");
        cancelBooking();
        verifyBookingStatus("CANCELLED");

        WebElement statusElement = wait.until(ExpectedConditions.visibilityOfElementLocated(Locators.Bookings.LEGACY_STATUS_SPAN));
        String statusText = statusElement.getText().trim();
        Assert.assertEquals(statusText, "CANCELLED", "Booking status should be exactly 'CANCELLED', but was: " + statusText);
        Assert.assertTrue(statusText.equals("CANCELLED"), "Booking should remain in list with CANCELLED status");
    }
}
