package pages;

import org.openqa.selenium.By;

public class Locators {

    // ==================== AUTH / LOGIN ====================
    public static class Auth {
        public static final By SIGN_IN_BTN = By.id("authButton");
        public static final By SIGN_OUT_BTN = By.id("logoutButton");
        public static final By WELCOME_TEXT = By.id("welcome");
        public static final By ADMIN_NAV_BTN = By.id("adminNav");
        public static final By MY_BOOKINGS_BTN = By.xpath("//button[normalize-space()='My bookings']");

        public static final By AUTH_DIALOG = By.id("authDialog");
        public static final By TOGGLE_AUTH_BTN = By.id("toggleAuth");
        public static final By NAME_INPUT = By.id("userName");
        public static final By EMAIL_INPUT = By.id("userEmail");
        public static final By PASSWORD_INPUT = By.id("userPassword");
        public static final By SUBMIT_BTN = By.id("authSubmit");
        public static final By AUTH_ERROR_MSG = By.id("authError");
        public static final By CLOSE_MODAL_BTN = By.cssSelector("button[data-close='authDialog']");
    }

    // ==================== ROOMS / BOOKING FORM ====================
    public static class Rooms {
        public static final By ROOM_CARDS = By.cssSelector("#roomGrid article");
        public static final By ROOM_NAME = By.cssSelector("h2, h3");
        public static final By ROOM_PRICE = By.cssSelector(".price, [data-price]");
        public static final By ROOM_CAPACITY = By.cssSelector(".capacity, [data-capacity]");
        public static final By ROOM_SELECT_BTN = By.cssSelector("button:contains('Choose room'), button:contains('Book')");

        public static final By BOOKING_FORM = By.id("bookingForm");
        public static final By CHECK_IN_INPUT = By.id("checkIn");
        public static final By CHECK_OUT_INPUT = By.id("checkOut");
        public static final By GUESTS_SELECT = By.id("guests");
        public static final By TOTAL_PRICE_DISPLAY = By.id("totalPrice");
        public static final By CONFIRM_BOOKING_BTN = By.id("confirmBooking");
        public static final By BOOKING_ERROR_MSG = By.id("bookingError");

        public static final By ROOM_1_SELECT_BTN = By.xpath("//body[1]/main[1]/section[1]/section[1]/div[4]/article[1]/div[2]/div[3]/button[1]");
        public static final By ROOM_2_SELECT_BTN = By.xpath("//article[2]//div[2]//div[3]//button[1]");
        public static final By ROOM_3_SELECT_BTN = By.xpath("//article[3]//div[2]//div[3]//button[1]");
        public static final By ROOM_4_SELECT_BTN = By.xpath("//article[4]//div[2]//div[3]//button[1]");

        public static final By TOTAL_PRICE_1750 = By.xpath("//*[contains(text(), 'EGP 1,750') or contains(text(), '1,750')]");
        public static final By TOTAL_PRICE_7200 = By.xpath("//*[contains(text(), 'EGP 7,200') or contains(text(), '7,200')]");
    }

    // ==================== MY BOOKINGS ====================
    public static class Bookings {
        public static final By BOOKINGS_VIEW_SECTION = By.id("bookingsView");
        public static final By NO_BOOKINGS_MESSAGE = By.id("noBookings");
        public static final By BOOKING_CARDS = By.cssSelector(".booking-card, [data-booking-id], .booking-item");
        public static final By BOOKING_ROOM_NAME = By.cssSelector(".booking-room, [data-room-name]");
        public static final By BOOKING_CHECK_IN = By.cssSelector(".booking-checkin, [data-checkin]");
        public static final By BOOKING_CHECK_OUT = By.cssSelector(".booking-checkout, [data-checkout]");
        public static final By BOOKING_GUESTS = By.cssSelector(".booking-guests, [data-guests]");
        public static final By BOOKING_TOTAL_PRICE = By.cssSelector(".booking-total, [data-total], .total-price");
        public static final By BOOKING_STATUS = By.cssSelector(".booking-status, [data-status]");
        public static final By CANCEL_BOOKING_BTN = By.cssSelector("button[data-action='cancel'], .cancel-btn, button:contains('Cancel')");
        public static final By CANCEL_ERROR_MSG = By.id("cancelError");

        public static final By LEGACY_CANCEL_BTN = By.xpath("//body[1]/main[1]/section[2]/div[1]/article[1]/div[1]/button[1]");
        public static final By CONFIRM_CANCEL_BTN = By.id("confirmCancel");
        public static final By LEGACY_STATUS_SPAN = By.xpath("//body[1]/main[1]/section[2]/div[1]/article[1]/div[1]/div[1]/span[1]");
        public static final By LEGACY_TOTAL_PRICE = By.xpath("//body[1]/main[1]/section[2]/div[1]/article[1]/div[2]/div[4]/strong[1]");
    }

    // ==================== ADMIN ====================
    public static class Admin {
        public static final By ADMIN_NAV_BTN = By.id("adminNav");
        public static final By ADMIN_VIEW_SECTION = By.id("adminView");

        public static final By ROOMS_TABLE = By.id("roomsTable");
        public static final By ROOM_ROWS = By.cssSelector("#roomsTable tbody tr, .admin-room-row");
        public static final By ROOM_ID_CELL = By.cssSelector("td:first-child, [data-room-id]");
        public static final By ROOM_NAME_CELL = By.cssSelector("td:nth-child(2), [data-room-name]");
        public static final By ROOM_PRICE_CELL = By.cssSelector("td:nth-child(3), [data-room-price]");
        public static final By ROOM_CAPACITY_CELL = By.cssSelector("td:nth-child(4), [data-room-capacity]");
        public static final By ROOM_AVAILABLE_CELL = By.cssSelector("td:nth-child(5), [data-room-available]");
        public static final By EDIT_ROOM_BTN = By.cssSelector("button[data-action='edit-room'], .edit-room-btn");
        public static final By SAVE_ROOM_BTN = By.cssSelector("button[data-action='save-room'], .save-room-btn");
        public static final By CANCEL_EDIT_BTN = By.cssSelector("button[data-action='cancel-edit'], .cancel-edit-btn");
        public static final By EDIT_PRICE_INPUT = By.cssSelector("input[data-field='price'], .edit-price-input");
        public static final By EDIT_AVAILABLE_SELECT = By.cssSelector("select[data-field='available'], .edit-available-select");

        public static final By LEGACY_PRICE_INPUT_2400 = By.xpath("//input[@value='2400']");
        public static final By LEGACY_SAVE_PRICE_BTN = By.xpath("//body[1]/main[1]/section[3]/div[1]/form[2]/button[1]");

        public static final By ADMIN_BOOKINGS_TABLE = By.id("adminBookingsTable");
        public static final By ADMIN_BOOKING_ROWS = By.cssSelector("#adminBookingsTable tbody tr, .admin-booking-row");
        public static final By ADMIN_BOOKING_ID = By.cssSelector("td:first-child, [data-booking-id]");
        public static final By ADMIN_BOOKING_GUEST = By.cssSelector("td:nth-child(2), [data-guest-email]");
        public static final By ADMIN_BOOKING_ROOM = By.cssSelector("td:nth-child(3), [data-room-name]");
        public static final By ADMIN_BOOKING_CHECK_IN = By.cssSelector("td:nth-child(4), [data-checkin]");
        public static final By ADMIN_BOOKING_CHECK_OUT = By.cssSelector("td:nth-child(5), [data-checkout]");
        public static final By ADMIN_BOOKING_STATUS = By.cssSelector("td:nth-child(6), [data-status]");
        public static final By ADMIN_CANCEL_BOOKING_BTN = By.cssSelector("button[data-action='admin-cancel'], .admin-cancel-btn");
        public static final By ADMIN_CONFIRM_CANCEL_BTN = By.cssSelector("button[data-confirm='admin-cancel'], .confirm-admin-cancel");
    }

    // ==================== TEST DATA ====================
    public static class TestData {
        public static final String BASE_URL = "https://marvelhotel-production.up.railway.app/";
        public static final String ROOMS_URL = "https://marvelhotel-production.up.railway.app/#rooms";

        public static final String GUEST_EMAIL = "guest@marvel.test";
        public static final String GUEST_PASSWORD = "Hero123!";
        public static final String GUEST2_EMAIL = "mm@marvel.test";
        public static final String GUEST2_PASSWORD = "Hero123!";
        public static final String ADMIN_EMAIL = "admin@marvel.test";
        public static final String ADMIN_PASSWORD = "Assemble123!";

        public static final int ROOM_1_PRICE = 1750;
        public static final int ROOM_2_PRICE = 2400;
        public static final int ROOM_3_PRICE = 3800;
        public static final int ROOM_4_PRICE = 3500;
    }
}