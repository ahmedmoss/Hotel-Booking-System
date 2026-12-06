package TESTS;

import base.RoomBaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RoomFormPage;
import pages.SignInPage;

// TC-02 le TC-05, TC-11, TC-12: ezafet ghorfa bel sa3a w se3r sa7
public class AddRoomTest extends RoomBaseTest{

    private RoomFormPage form;

    @BeforeMethod(alwaysRun = true)
    public void signInAndOpenRoomControl() {
        new SignInPage(driver).signIn(adminEmail(), adminPassword());
        form = new RoomFormPage(driver);
        form.openRoomControl();
    }

    // TC-02
    @Test
    public void VerifyAddingARoomWithTheMinimumValidCapacityOf1IsAccepted() {
        addRoomAndCloseIt("1", "1500");
    }

    // TC-03
    @Test
    public void VerifyAddingARoomWithCapacity2IsAccepted() {
        addRoomAndCloseIt("2", "1500");
    }

    // TC-04
    @Test
    public void VerifyAddingARoomWithCapacity3IsAccepted() {
        addRoomAndCloseIt("3", "1500");
    }

    // TC-05
    @Test
    public void VerifyAddingARoomWithTheMaximumValidCapacityOf4IsAccepted() {
        addRoomAndCloseIt("4", "1500");
    }

    // TC-11
    @Test
    public void VerifyAddingARoomAtTheMinimumValidPriceOf1EGPIsAccepted() {
        addRoomAndCloseIt("2", "1");
    }

    // TC-12
    @Test
    public void VerifyAddingARoomWithAPriceOf1500EGPIsAccepted() {
        addRoomAndCloseIt("2", "1500");
    }

    // mafeesh delete, fa ba2fel el ghorfa ba3d el test (Mark unavailable)
    private void addRoomAndCloseIt(String capacity, String price) {
        String name = "QA room " + System.currentTimeMillis();
        try {
            form.addRoom(name, "Standard", price, capacity);

            Assert.assertTrue(form.notice().contains("New room added"), "Expected 'New room added', got: " + form.notice());
            Assert.assertTrue(form.isRoomListed(name), name + " should be in the room list");
        } finally {
            form.hideRoomNamed(name);
        }
    }
}
