package se.atg.service.harrykart.blackbox;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

class HarryKartBlackboxIT {

    private static final String PLAY_URL =
            "http://localhost:" + System.getProperty("blackbox.port", "8080") + "/java/api/play";

    @BeforeAll
    static void setUp() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    void shouldReturnTopThreeForReadmeExampleOne() {
        given()
                .contentType(ContentType.XML)
                .body(resource("input_0.xml"))
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking[0].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[1].horse", equalTo("HERCULES BOKO"))
                .body("ranking[2].horse", equalTo("CARGO DOOR"));
    }

    @Test
    void shouldReturnTopThreeForReadmeExampleTwo() {
        given()
                .contentType(ContentType.XML)
                .body(resource("input_1.xml"))
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking[0].horse", equalTo("WAIKIKI SILVIO"))
                .body("ranking[1].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[2].horse", equalTo("HERCULES BOKO"));
    }

    @Test
    void shouldReturnTopThreeForReadmeExampleThree() {
        given()
                .contentType(ContentType.XML)
                .body(resource("input_2.xml"))
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking[0].horse", equalTo("HERCULES BOKO"))
                .body("ranking[1].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[2].horse", equalTo("WAIKIKI SILVIO"));
    }

    @Test
    void shouldRejectGetWithMethodNotAllowed() {
        when()
                .get(PLAY_URL)
        .then()
                .statusCode(405)
                .header("Allow", equalTo("POST"));
    }

    @Test
    void shouldRejectRequestMissingRequiredElement() {
        given()
                .contentType(ContentType.XML)
                .body("<harryKart><startList/><powerUps/></harryKart>")
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(400)
                .body("errors.size()", equalTo(1));
    }

    @Test
    void shouldRejectRequestWithLoopNumbersOutsideExpectedRange() {
        String tampered = resource("input_1.xml").replace("loop number=\"1\"", "loop number=\"3\"");

        given()
                .contentType(ContentType.XML)
                .body(tampered)
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(400)
                .body("errors[0]", containsString("powerUps must contain exactly one loop for each of"));
    }

    @Test
    void shouldRejectEmptyBody() {
        given()
                .contentType(ContentType.XML)
                .body("")
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(400)
                .body("errors[0]", equalTo("Provide an XML request body starting with <harryKart>."));
    }

    private static String resource(String name) {
        try (InputStream in = HarryKartBlackboxIT.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("Missing test resource: " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
