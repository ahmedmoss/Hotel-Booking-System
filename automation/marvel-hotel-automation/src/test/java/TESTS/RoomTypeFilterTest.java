package TESTS;

import base.RoomBaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RoomsPage;

import java.util.List;

// TC-21 le TC-23: filter el noo3 (Suite, Deluxe, Standard)
public class RoomTypeFilterTest extends RoomBaseTest {

    private RoomsPage rooms;

    @BeforeMethod(alwaysRun = true)
    public void openRoomsPage() {
        rooms = new RoomsPage(driver);
        rooms.waitForRooms();
    }

    // TC-21
    @Test
    public void VerifyTheSuiteFilterShowsOnlyThe4SuiteRooms() {
        rooms.chooseType("Suite");

        Assert.assertTrue(rooms.roomCount() >= 4, "Expected at least 4 Suite cards, got: " + rooms.roomCount());
        List<String> shown = rooms.roomIds();
        for (String roomId : List.of("R101", "R103", "R106", "R107")) {
            Assert.assertTrue(shown.contains(roomId), roomId + " is a Suite and must be shown, the page shows " + shown);
        }
        for (String type : rooms.shownTypes()) {
            Assert.assertEquals(type.toUpperCase(), "SUITE", "A room of another type is showing");
        }
    }

    // TC-22
    @Test
    public void VerifyTheDeluxeFilterShowsOnlyThe2DeluxeRooms() {
        rooms.chooseType("Deluxe");

        Assert.assertTrue(rooms.roomCount() >= 2, "Expected at least 2 Deluxe cards, got: " + rooms.roomCount());
        Assert.assertTrue(rooms.isRoomShown("R102"), "R102 is Deluxe and must be shown");
        Assert.assertTrue(rooms.isRoomShown("R105"), "R105 is Deluxe and must be shown");
        for (String type : rooms.shownTypes()) {
            Assert.assertEquals(type.toUpperCase(), "DELUXE", "A room of another type is showing");
        }
    }

    // TC-23
    @Test
    public void VerifyTheStandardFilterShowsOnlyTheStandardRoom() {
        rooms.chooseType("Standard");

        Assert.assertTrue(rooms.roomCount() >= 1, "Expected at least 1 Standard card, got: " + rooms.roomCount());
        Assert.assertTrue(rooms.isRoomShown("R104"), "R104 is the Standard room and must be shown");
        for (String type : rooms.shownTypes()) {
            Assert.assertEquals(type.toUpperCase(), "STANDARD", "A room of another type is showing");
        }
    }
}