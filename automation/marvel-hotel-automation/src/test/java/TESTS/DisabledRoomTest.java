package TESTS;

import base.RoomBaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RoomFormPage;
import pages.RoomsPage;
import pages.SignInPage;

import java.time.LocalDate;

// TC-19, TC-20: ghorfa unavailable
public class DisabledRoomTest extends RoomBaseTest {

    private RoomsPage rooms;
    private RoomFormPage form;
    private SignInPage signIn;

    @BeforeMethod(alwaysRun = true)
    public void signInAsAdmin() {
        signIn = new SignInPage(driver);
        signIn.signIn(adminEmail(), adminPassword());
        form = new RoomFormPage(driver);
        form.openRoomControl();
        // Ensure R105 starts open before measuring baseline count
        form.setAvailability("R105", true);
    }

    // TC-19
    @Test
    public void VerifyBookingADisabledRoomIsRejected() {
        LocalDate checkIn = LocalDate.now().plusDays(5);

        // 1. Measure available count while R105 is open
        signIn.signOut();
        rooms = new RoomsPage(driver);
        rooms.waitForRooms();
        rooms.checkAvailability(checkIn, 2);
        int expectedAfterDisable = rooms.roomCount() - 1;

        // 2. Disable R105 as admin and verify count decreased by 1
        openRoomControlAgain();
        form.setAvailability("R105", false);
        try {
            signIn.signOut();
            rooms = new RoomsPage(driver);
            rooms.waitForRooms();
            rooms.checkAvailability(checkIn, 2);

            Assert.assertFalse(rooms.isRoomShown("R105"), "A closed room must not be offered");
            Assert.assertFalse(rooms.hasChooseButton("R105"), "A closed room must not have a Choose room button");
            Assert.assertTrue(rooms.resultSummary().contains(expectedAfterDisable + " rooms"),
                    "Expected " + expectedAfterDisable + " rooms available, got: " + rooms.resultSummary());
        } finally {
            openRoomControlAgain();
            form.setAvailability("R105", true);
        }
    }

    // TC-20
    @Test
    public void VerifyADisabledRoomIsExcludedFromTheAvailableRooms() {
        // 1. Measure total open rooms while R105 is open
        signIn.signOut();
        rooms = new RoomsPage(driver);
        rooms.waitForRooms();
        int expectedAfterDisable = rooms.roomCount() - 1;

        // 2. Disable R105 as admin and verify total count decreased by 1
        openRoomControlAgain();
        form.setAvailability("R105", false);
        try {
            signIn.signOut();
            rooms = new RoomsPage(driver);
            rooms.waitForRooms();

            Assert.assertFalse(rooms.isRoomShown("R105"), "A closed room must not be in the list");
            Assert.assertEquals(rooms.roomCount(), expectedAfterDisable,
                    "Expected open rooms count to decrease by 1");
        } finally {
            openRoomControlAgain();
            form.setAvailability("R105", true);
        }
    }

    private void openRoomControlAgain() {
        if (!signIn.isSignedIn()) {
            signIn.signIn(adminEmail(), adminPassword());
        }
        form.openRoomControl();
    }
}