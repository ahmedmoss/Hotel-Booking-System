package TESTS;

import base.RoomBaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RoomFormPage;
import pages.RoomsPage;
import pages.SignInPage;

// el tests di betfshal 3ala tool 3shan el features lessa mesh mawgoda (BUG-01 le BUG-06)
public class KnownBugsTest extends RoomBaseTest{

    private RoomsPage rooms;

    @BeforeMethod(alwaysRun = true)
    public void openRoomsPage() {
        rooms = new RoomsPage(driver);
        rooms.waitForRooms();
    }

    // TC-25
    @Test
    public void VerifyAPriceRangeWithinTheAvailablePricesShowsOnlyTheRoomsInThatRange() {
        Assert.assertTrue(rooms.hasPriceFields(),
                "BUG-01: the Rooms page has no min and max price fields (#minPrice and #maxPrice)");

        rooms.setPriceRange("2000", "3000");
        rooms.chooseType("All");

        Assert.assertFalse(rooms.roomIds().isEmpty(), "Expected rooms between 2000 and 3000 EGP");
        for (String roomId : rooms.roomIds()) {
            int price = rooms.roomPrice(roomId);
            Assert.assertTrue(price >= 2000 && price <= 3000, roomId + " costs " + price + " EGP, outside the range");
        }
    }

    // TC-26
    @Test
    public void VerifyAPriceRangeBelowTheCheapestRoomReturnsAnEmptyResultWithoutAnError() {
        Assert.assertTrue(rooms.hasPriceFields(),
                "BUG-01: the Rooms page has no min and max price fields (#minPrice and #maxPrice)");

        rooms.setPriceRange("0", "500");
        rooms.chooseType("All");

        Assert.assertTrue(rooms.roomIds().isEmpty(), "Expected an empty result, got: " + rooms.roomIds());
    }

    // TC-27
    @Test
    public void VerifyAPriceRangeAboveTheMostExpensiveRoomReturnsAnEmptyResultWithoutAnError() {
        Assert.assertTrue(rooms.hasPriceFields(),
                "BUG-01: the Rooms page has no min and max price fields (#minPrice and #maxPrice)");

        rooms.setPriceRange("9000", "20000");
        rooms.chooseType("All");

        Assert.assertTrue(rooms.roomIds().isEmpty(), "Expected an empty result, got: " + rooms.roomIds());
    }

    // TC-28
    @Test
    public void VerifyAPriceRangeWithAMinimumGreaterThanItsMaximumIsHandledWithoutACrash() {
        Assert.assertTrue(rooms.hasPriceFields(),
                "BUG-01: the Rooms page has no min and max price fields (#minPrice and #maxPrice)");

        rooms.setPriceRange("5000", "1000");
        rooms.chooseType("All");

        Assert.assertTrue(rooms.roomIds().isEmpty(),
                "Expected a message or an empty result, got: " + rooms.roomIds());
    }

    // TC-29
    @Test
    public void VerifyFilteringForAvailableRoomsShowsOnlyTheOpenRooms() {
        Assert.assertTrue(rooms.hasAvailabilityFilter(),
                "BUG-02: the Rooms page has no available / unavailable filter");

        rooms.chooseAvailability("true");
        Assert.assertEquals(rooms.roomCount(), 7, "The 7 open rooms should be listed");
    }

    // TC-30
    @Test
    public void VerifyFilteringForUnavailableRoomsShowsOnlyTheClosedRooms() {
        Assert.assertTrue(rooms.hasAvailabilityFilter(),
                "BUG-02: the Rooms page has no available / unavailable filter");

        closeRoom105();
        try {
            rooms.chooseAvailability("false");
            Assert.assertTrue(rooms.isRoomShown("R105"), "The closed room R105 should be listed");
        } finally {
            openRoom105();
        }
    }

    // TC-31
    @Test
    public void VerifyLeavingTheAvailabilityFilterEmptyShowsEveryRoomOpenOrClosed() {
        Assert.assertTrue(rooms.hasAvailabilityFilter(),
                "BUG-02: the Rooms page has no available / unavailable filter, and it always hides closed rooms");

        closeRoom105();
        try {
            rooms.chooseType("All");
            Assert.assertEquals(rooms.roomCount(), 7, "All 7 rooms should be listed, R105 included");
            Assert.assertTrue(rooms.isRoomShown("R105"), "The closed room R105 should be listed");
        } finally {
            openRoom105();
        }
    }

    // TC-32
    @Test
    public void VerifyTypePriceAndAvailabilityTogetherShowOnlyTheRoomsThatMatchAllThree() {
        Assert.assertTrue(rooms.hasPriceFields(),
                "BUG-01: the Rooms page has no min and max price fields (#minPrice and #maxPrice)");
        Assert.assertTrue(rooms.hasAvailabilityFilter(),
                "BUG-02: the Rooms page has no available / unavailable filter");

        rooms.chooseAvailability("true");
        rooms.setPriceRange("2000", "3000");
        rooms.chooseType("Deluxe");

        for (String roomId : rooms.roomIds()) {
            Assert.assertEquals(rooms.roomType(roomId).toUpperCase(), "DELUXE", roomId + " is not Deluxe");
            int price = rooms.roomPrice(roomId);
            Assert.assertTrue(price >= 2000 && price <= 3000, roomId + " costs " + price + " EGP, outside the range");
        }
    }

    // TC-33
    @Test
    public void VerifySearchingForAnExistingRoomNameShowsTheMatchingRoom() {
        Assert.assertTrue(rooms.hasSearchBox(), "BUG-03: the Rooms page has no keyword search box");

        rooms.search("Stark");

        Assert.assertEquals(rooms.roomCount(), 1, "Only the matching room should be shown");
        Assert.assertEquals(rooms.roomName(rooms.roomIds().get(0)), "Stark Tower Suite");
    }

    // TC-34
    @Test
    public void VerifySearchingForAKeywordThatMatchesNothingReturnsAnEmptyListWithoutAnError() {
        Assert.assertTrue(rooms.hasSearchBox(), "BUG-03: the Rooms page has no keyword search box");

        rooms.search("xyz123");

        Assert.assertTrue(rooms.roomIds().isEmpty(), "Expected an empty list, got: " + rooms.roomIds());
    }

    // TC-35
    @Test
    public void VerifyTheRoomsPageShowsAll7RoomsWithNumberNameTypeEGPPriceAndCapacity() {
        Assert.assertTrue(rooms.roomCount() >= 7, "Expected at least 7 room cards");

        for (String roomId : rooms.roomIds()) {
            Assert.assertTrue(rooms.cardShowsRoomNumber(roomId),
                    "BUG-06: the card of " + roomId + " does not print the room number");
            Assert.assertFalse(rooms.roomName(roomId).isEmpty(), roomId + ": name is missing");
            Assert.assertFalse(rooms.roomType(roomId).isEmpty(), roomId + ": type is missing");
            Assert.assertTrue(rooms.roomPrice(roomId) > 0, roomId + ": price is missing");
            Assert.assertTrue(rooms.roomCapacity(roomId) > 0, roomId + ": capacity is missing");
        }
    }

    private void closeRoom105() {
        new SignInPage(driver).signIn(adminEmail(), adminPassword());
        RoomFormPage form = new RoomFormPage(driver);
        form.openRoomControl();
        form.setAvailability("R105", false);
        new SignInPage(driver).signOut();
        rooms.waitForRooms();
    }

    private void openRoom105() {
        new SignInPage(driver).signIn(adminEmail(), adminPassword());
        RoomFormPage form = new RoomFormPage(driver);
        form.openRoomControl();
        form.setAvailability("R105", true);
    }
}
