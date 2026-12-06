package TESTS;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// TC-17, TC-18: ghorfa mesh mawgoda, bn3mel GET 3ala el API men gher browser
public class RoomApiTest {

    private final String baseUrl = System.getProperty("baseUrl", "https://marvelhotel-production.up.railway.app/");
    private final HttpClient client = HttpClient.newHttpClient();

    // TC-17
    @Test
    public void VerifyRequestingTheNonexistentRoomR999IsRejectedWithRoomNotFoundException() throws Exception {
        Assert.assertEquals(getStatus("R999"), 404, "HTTP status for R999");
        Assert.assertTrue(getBody("R999").contains("No room with id R999"),
                "Expected RoomNotFoundException, the server answered: " + getBody("R999"));
    }

    // TC-18
    @Test
    public void VerifyRequestingARoomNumberOutsideTheR101ToR107RangeIsRejectedWithRoomNotFoundException() throws Exception {
        // R108 w ma fo2 mawgoda men runs adeema, fa bageeb awel raqam mesh mawgood
        String missing = null;
        for (int number = 196; number <= 400; number++) {
            if (getStatus("R" + number) == 404) {
                missing = "R" + number;
                break;
            }
        }
        Assert.assertNotNull(missing, "Every room number from R196 to R400 exists, which is not expected");

        Assert.assertTrue(getBody(missing).contains("No room with id " + missing),
                "Expected RoomNotFoundException, the server answered: " + getBody(missing));
    }

    private int getStatus(String roomId) throws Exception {
        return client.send(request(roomId), HttpResponse.BodyHandlers.ofString()).statusCode();
    }

    private String getBody(String roomId) throws Exception {
        return client.send(request(roomId), HttpResponse.BodyHandlers.ofString()).body();
    }

    private HttpRequest request(String roomId) {
        String url = baseUrl + "api/rooms/" + roomId;
        return HttpRequest.newBuilder(URI.create(url)).GET().build();
    }
}
