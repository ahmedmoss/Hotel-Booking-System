package TESTS;

import base.RoomBaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RoomsPage;

import java.util.List;

// TC-15, TC-16, TC-24: tafaseel el ghoraf w 3added-ha
public class RoomsCatalogueTest extends RoomBaseTest{

    private RoomsPage rooms;

    @BeforeMethod(alwaysRun = true)
    public void openRoomsPage() {
        rooms = new RoomsPage(driver);
        rooms.waitForRooms();
    }

    // TC-15
    @Test
    public void VerifyTheDetailsOfTheExistingRoomR101AreShownCorrectly() {
        Assert.assertEquals(rooms.roomName("R101"), "Stark Tower Suite", "R101 name");
        Assert.assertEquals(rooms.roomType("R101").toUpperCase(), "SUITE", "R101 type");
        Assert.assertEquals(rooms.roomPrice("R101"), 3200, "R101 nightly price in EGP");
        Assert.assertEquals(rooms.roomCapacity("R101"), 2, "R101 capacity");
    }

    // TC-16
    @Test
    public void VerifyTheDetailsOfTheExistingRoomR107AreShownCorrectly() {
        Assert.assertEquals(rooms.roomName("R107"), "Friendly Neighborhood Suite", "R107 name");
        Assert.assertEquals(rooms.roomType("R107").toUpperCase(), "SUITE", "R107 type");
        Assert.assertEquals(rooms.roomPrice("R107"), 2900, "R107 nightly price in EGP");
        Assert.assertEquals(rooms.roomCapacity("R107"), 2, "R107 capacity");
    }

    // TC-24
    @Test
    public void VerifyLeavingTheTypeFilterEmptyShowsAll7Rooms() {
        Assert.assertTrue(rooms.roomCount() >= 7, "Expected at least 7 room cards, got: " + rooms.roomCount());

        List<String> shown = rooms.roomIds();
        for (String roomId : List.of("R101", "R102", "R103", "R104", "R105", "R106", "R107")) {
            Assert.assertTrue(shown.contains(roomId), roomId + " is not shown, the page shows " + shown);
        }
    }
}
