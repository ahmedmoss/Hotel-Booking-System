package TESTS;

import base.RoomBaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RoomFormPage;
import pages.RoomsPage;
import pages.SignInPage;

// TC-01, 06 le 10, 13, 14: validation lel sa3a w el se3r
public class RoomFormTest extends RoomBaseTest{

    private RoomFormPage form;

    @BeforeMethod(alwaysRun = true)
    public void signInAndOpenRoomControl() {
        new SignInPage(driver).signIn(adminEmail(), adminPassword());
        form = new RoomFormPage(driver);
        form.openRoomControl();
    }

    // TC-01
    @Test
    public void VerifyAddingARoomWithCapacity0IsRejectedWithACapacityError() {
        checkThatTheAddFormRefuses("roomCapacity", "0");
    }

    // TC-06
    @Test
    public void VerifyAddingARoomWithCapacity5IsRejectedWithACapacityError() {
        checkThatTheAddFormRefuses("roomCapacity", "5");
    }

    // TC-09
    @Test
    public void VerifyAddingARoomWithPrice1IsRejectedWithAPriceError() {
        checkThatTheAddFormRefuses("roomPrice", "-1");
    }

    // TC-10
    @Test
    public void VerifyAddingARoomWithPrice0IsRejectedWithAPriceError() {
        checkThatTheAddFormRefuses("roomPrice", "0");
    }

    // TC-07
    @Test
    public void VerifyChangingR102CapacityTo5IsRejectedAndTheOldValueStays() {
        String oldValue = form.capacityValue("R102");

        form.setCapacity("R102", "5");
        form.save("R102");

        String message = form.rowValidationMessage("R102", "capacity");
        Assert.assertFalse(message.isEmpty(), "The browser accepted capacity 5");

        reloadRoomControl();
        Assert.assertEquals(form.capacityValue("R102"), oldValue, "R102 capacity must keep its old value");
    }

    // TC-08
    @Test
    public void VerifyChangingR102CapacityTo1IsAccepted() {
        try {
            form.setCapacity("R102", "1");
            form.save("R102");
            Assert.assertTrue(form.notice().contains("Room updated"), "Expected 'Room updated', got: " + form.notice());

            reloadRoomControl();
            Assert.assertEquals(form.capacityValue("R102"), "1", "R102 capacity should be saved as 1");
        } finally {

            if (!form.capacityValue("R102").equals("2")) {
                form.setCapacity("R102", "2");
                form.save("R102");
            }
        }
    }

    // TC-13
    @Test
    public void VerifyChangingR104PriceTo0IsRejectedAndTheOldPriceStays() {
        String oldValue = form.rateValue("R104");

        form.setRate("R104", "0");
        form.save("R104");

        String message = form.rowValidationMessage("R104", "price");
        Assert.assertFalse(message.isEmpty(), "The browser accepted the price 0");

        reloadRoomControl();
        Assert.assertEquals(form.rateValue("R104"), oldValue, "R104 price must keep its old value");
    }

    // TC-14
    @Test
    public void VerifyChangingR104PriceTo1EGPIsAccepted() {
        try {
            form.setRate("R104", "1");
            form.save("R104");
            Assert.assertTrue(form.notice().contains("Room updated"), "Expected 'Room updated', got: " + form.notice());

            reloadRoomControl();
            Assert.assertEquals(form.rateValue("R104"), "1", "R104 price should be saved as 1 EGP");
        } finally {

            if (!form.rateValue("R104").equals("1600")) {
                form.setRate("R104", "1600");
                form.save("R104");
            }
        }
    }

    private void checkThatTheAddFormRefuses(String badFieldId, String badValue) {
        String name = "QA add " + System.currentTimeMillis();
        String price = badFieldId.equals("roomPrice") ? badValue : "1500";
        String capacity = badFieldId.equals("roomCapacity") ? badValue : "2";

        form.addRoom(name, "Standard", price, capacity);

        String message = form.addFormValidationMessage(badFieldId);
        Assert.assertFalse(message.isEmpty(), "The browser accepted " + badValue + " in " + badFieldId);
        Assert.assertFalse(form.isRoomListed(name), "The room was added even though the value was " + badValue);
    }

    private void reloadRoomControl() {
        driver.navigate().refresh();
        new RoomsPage(driver).waitForRooms();
        form.openRoomControl();
    }
}
