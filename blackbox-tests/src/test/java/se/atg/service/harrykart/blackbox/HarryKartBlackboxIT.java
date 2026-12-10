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
    void shouldAcceptOneLapRaceWithEmptyPowerUps() {
        String xml = """
                <harryKart>
                    <numberOfLoops>1</numberOfLoops>
                    <startList>
                        <participant><lane>1</lane><name>A</name><baseSpeed>40</baseSpeed></participant>
                        <participant><lane>2</lane><name>B</name><baseSpeed>30</baseSpeed></participant>
                        <participant><lane>3</lane><name>C</name><baseSpeed>20</baseSpeed></participant>
                        <participant><lane>4</lane><name>D</name><baseSpeed>10</baseSpeed></participant>
                    </startList>
                    <powerUps/>
                </harryKart>
                """;

        given()
                .contentType(ContentType.XML)
                .body(xml)
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking[0].horse", equalTo("A"))
                .body("ranking[1].horse", equalTo("B"))
                .body("ranking[2].horse", equalTo("C"));
    }

    @Test
    void shouldApplyPowerUpsByLaneNotByDeclarationOrder() {
        // Participant declaration order and power-up declaration order are both shuffled
        // relative to lane number, so this fails if either is matched by position instead
        // of by lane. Expected finish order, hand-computed from 1000/speed per loop:
        // A = 1000/10 + 1000/15 = 500/3  (~166.67, fastest - boosted on lane 1)
        // C = 1000/10 + 1000/12 = 550/3  (~183.33, boosted on lane 5)
        // D = 1000/10 + 1000/10 = 200    (unchanged on lane 7)
        // B = 1000/10 + 1000/5  = 300    (slowest - slowed down on lane 3, excluded from top 3)
        String xml = """
                <harryKart>
                    <numberOfLoops>2</numberOfLoops>
                    <startList>
                        <participant><lane>7</lane><name>D</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>3</lane><name>B</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>1</lane><name>A</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>5</lane><name>C</name><baseSpeed>10</baseSpeed></participant>
                    </startList>
                    <powerUps>
                        <loop number="1">
                            <lane number="3">-5</lane>
                            <lane number="7">0</lane>
                            <lane number="1">5</lane>
                            <lane number="5">2</lane>
                        </loop>
                    </powerUps>
                </harryKart>
                """;

        given()
                .contentType(ContentType.XML)
                .body(xml)
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking[0].horse", equalTo("A"))
                .body("ranking[1].horse", equalTo("C"))
                .body("ranking[2].horse", equalTo("D"));
    }

    @Test
    void shouldReturnEmptyRankingWhenEveryHorseStops() {
        String xml = """
                <harryKart>
                    <numberOfLoops>2</numberOfLoops>
                    <startList>
                        <participant><lane>1</lane><name>A</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>2</lane><name>B</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>3</lane><name>C</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>4</lane><name>D</name><baseSpeed>10</baseSpeed></participant>
                    </startList>
                    <powerUps>
                        <loop number="1">
                            <lane number="1">-10</lane>
                            <lane number="2">-10</lane>
                            <lane number="3">-10</lane>
                            <lane number="4">-10</lane>
                        </loop>
                    </powerUps>
                </harryKart>
                """;

        given()
                .contentType(ContentType.XML)
                .body(xml)
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking.size()", equalTo(0));
    }

    @Test
    void shouldAcceptPowerUpLoopsAndLanesSuppliedOutOfOrderWithSameRanking() {
        String reordered = resource("input_0.xml")
                .replace("""
                        <loop number="1">
                            <lane number="1">1</lane>
                            <lane number="2">1</lane>
                            <lane number="3">0</lane>
                            <lane number="4">-2</lane>
                        </loop>
                        <loop number="2">
                            <lane number="1">1</lane>
                            <lane number="2">-1</lane>
                            <lane number="3">2</lane>
                            <lane number="4">-2</lane>
                        </loop>""", """
                        <loop number="2">
                            <lane number="4">-2</lane>
                            <lane number="2">-1</lane>
                            <lane number="1">1</lane>
                            <lane number="3">2</lane>
                        </loop>
                        <loop number="1">
                            <lane number="3">0</lane>
                            <lane number="4">-2</lane>
                            <lane number="1">1</lane>
                            <lane number="2">1</lane>
                        </loop>""");

        given()
                .contentType(ContentType.XML)
                .body(reordered)
        .when()
                .post(PLAY_URL)
        .then()
                .statusCode(200)
                .body("ranking[0].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[1].horse", equalTo("HERCULES BOKO"))
                .body("ranking[2].horse", equalTo("CARGO DOOR"));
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
