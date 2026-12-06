package TESTS;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

public class ApiTest {

    String guestToken;
    String adminToken;
    String bookingId;

    // Booking dates: if you run the tests again, change these to new future dates
    String checkIn = "2027-03-01";
    String checkOut = "2027-03-04";

    @BeforeClass
    public void setUp() {
        RestAssured.baseURI = "https://marvelhotel-production.up.railway.app/api";
    }

    @Test(priority = 1)
    public void TC_Y_01_registerNewUser() {
        String email = "youssef" + System.currentTimeMillis() + "@marvel.test";

        given().contentType("application/json")
                .body("{\"name\":\"Youssef Test\",\"email\":\"" + email + "\",\"password\":\"Secret1!\"}")
                .when().post("/auth/register")
                .then().statusCode(201);
    }

    @Test(priority = 2)
    public void TC_Y_02_loginGuest() {
        Response res = given().contentType("application/json")
                .body("{\"email\":\"guest@marvel.test\",\"password\":\"Hero123!\"}")
                .when().post("/auth/login");

        res.then().statusCode(200);
        guestToken = res.path("token");
        Assert.assertNotNull(guestToken);
    }

    @Test(priority = 3)
    public void TC_Y_03_loginWrongPassword() {
        given().contentType("application/json")
                .body("{\"email\":\"guest@marvel.test\",\"password\":\"nope\"}")
                .when().post("/auth/login")
                .then().statusCode(401)
                .body("error", equalTo("Wrong email or password."));
    }

    @Test(priority = 4)
    public void TC_Y_04_listRooms() {
        given()
                .when().get("/rooms")
                .then().statusCode(200)
                .body("rooms.size()", greaterThanOrEqualTo(7))
                .body("rooms[0].name", equalTo("Stark Tower Suite"));
    }

    @Test(priority = 5)
    public void TC_Y_05_roomNotFound() {
        given()
                .when().get("/rooms/R999")
                .then().statusCode(404)
                .body("error", equalTo("No room with id R999."));
    }

    @Test(priority = 6)
    public void TC_Y_06_bookRoom() {
        Response res = given().contentType("application/json")
                .header("X-Auth-Token", guestToken)
                .body("{\"roomId\":\"R101\",\"checkIn\":\"" + checkIn + "\",\"checkOut\":\"" + checkOut + "\",\"guests\":2}")
                .when().post("/bookings");

        res.then().statusCode(201).body("booking.status", equalTo("CONFIRMED"));
        Assert.assertEquals(res.jsonPath().getDouble("booking.totalPrice"), 9600.0, 0.01);
        bookingId = res.path("booking.id");
    }

    @Test(priority = 7)
    public void TC_Y_07_bookSameDatesAgain() {
        given().contentType("application/json")
                .header("X-Auth-Token", guestToken)
                .body("{\"roomId\":\"R101\",\"checkIn\":\"" + checkIn + "\",\"checkOut\":\"" + checkOut + "\",\"guests\":2}")
                .when().post("/bookings")
                .then().statusCode(409)
                .body("error", containsString("already booked"));
    }

    @Test(priority = 8)
    public void TC_Y_08_backToBackBooking() {
        // starts on the day the first booking ends
        given().contentType("application/json")
                .header("X-Auth-Token", guestToken)
                .body("{\"roomId\":\"R101\",\"checkIn\":\"" + checkOut + "\",\"checkOut\":\"2027-03-06\",\"guests\":2}")
                .when().post("/bookings")
                .then().statusCode(201);
    }

    @Test(priority = 9)
    public void TC_Y_09_cancelBooking() {
        given().header("X-Auth-Token", guestToken)
                .when().delete("/bookings/" + bookingId)
                .then().statusCode(200)
                .body("booking.status", equalTo("CANCELLED"));

        // the same dates can be booked again
        given().contentType("application/json")
                .header("X-Auth-Token", guestToken)
                .body("{\"roomId\":\"R101\",\"checkIn\":\"" + checkIn + "\",\"checkOut\":\"" + checkOut + "\",\"guests\":2}")
                .when().post("/bookings")
                .then().statusCode(201);
    }

    @Test(priority = 10)
    public void TC_Y_10_adminChangesPrice() {
        adminToken = given().contentType("application/json")
                .body("{\"email\":\"admin@marvel.test\",\"password\":\"Assemble123!\"}")
                .when().post("/auth/login")
                .then().statusCode(200)
                .extract().path("token");

        Response res = given().contentType("application/json")
                .header("X-Auth-Token", adminToken)
                .body("{\"price\":1750}")
                .when().patch("/rooms/R104");

        res.then().statusCode(200);
        Assert.assertEquals(res.jsonPath().getDouble("room.pricePerNight"), 1750.0, 0.01);
    }

    @Test(priority = 11)
    public void TC_Y_11_disabledRoomCannotBeBooked() {
        // disable the room
        given().contentType("application/json")
                .header("X-Auth-Token", adminToken)
                .body("{\"available\":false}")
                .when().patch("/rooms/R102")
                .then().statusCode(200);

        // try to book it
        given().contentType("application/json")
                .header("X-Auth-Token", guestToken)
                .body("{\"roomId\":\"R102\",\"checkIn\":\"" + checkIn + "\",\"checkOut\":\"" + checkOut + "\",\"guests\":1}")
                .when().post("/bookings")
                .then().statusCode(409)
                .body("error", containsString("currently unavailable"));

        // enable the room again
        given().contentType("application/json")
                .header("X-Auth-Token", adminToken)
                .body("{\"available\":true}")
                .when().patch("/rooms/R102")
                .then().statusCode(200);
    }

    @Test(priority = 12)
    public void TC_Y_12_bookingsWithoutToken() {
        given()
                .when().get("/bookings")
                .then().statusCode(401)
                .body("error", containsString("sign in"));
    }

    @Test(priority = 13)
    public void TC_Y_13_invalidJson() {
        given().contentType("application/json")
                .header("X-Auth-Token", guestToken)
                .body("{roomId: R101")
                .when().post("/bookings")
                .then().statusCode(400);

        // the server is still running
        given()
                .when().get("/health")
                .then().statusCode(200);
    }
}

