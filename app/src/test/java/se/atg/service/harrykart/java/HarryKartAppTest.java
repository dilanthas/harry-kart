package se.atg.service.harrykart.java;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.File;
import java.net.URI;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class HarryKartAppTest {

    @LocalServerPort
    private int port;

    private URI harryKartApp;

    @BeforeAll
    void setUp() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        harryKartApp = URI.create("http://localhost:" + port + "/java/api/play");
    }

    @Test
    @DisplayName("Trying to GET instead of POST should return 405 Method not allowed")
    void useGetOnPostEndpointShouldNotBePossible() {
        when()
                .get(harryKartApp)
        .then()
                .assertThat()
                .statusCode(405)
                .and()
                .header("Allow", equalTo("POST"));
    }

    @Test
    @DisplayName("README example 1 - input_0 produces TIMETOBELUCKY, HERCULES BOKO, CARGO DOOR")
    void readmeExample1() {
        given()
                .contentType(ContentType.XML)
                .body(resource("input_0.xml"))
        .when()
                .post(harryKartApp)
        .then()
                .assertThat()
                .statusCode(200)
                .and()
                .header("Content-Type", ContentType.JSON.toString())
                .and()
                .body("ranking[0].position", equalTo(1))
                .body("ranking[0].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[1].position", equalTo(2))
                .body("ranking[1].horse", equalTo("HERCULES BOKO"))
                .body("ranking[2].position", equalTo(3))
                .body("ranking[2].horse", equalTo("CARGO DOOR"));
    }

    @Test
    @DisplayName("README example 2 - input_1 produces WAIKIKI SILVIO, TIMETOBELUCKY, HERCULES BOKO")
    void readmeExample2() {
        given()
                .contentType(ContentType.XML)
                .body(resource("input_1.xml"))
        .when()
                .post(harryKartApp)
        .then()
                .assertThat()
                .statusCode(200)
                .and()
                .body("ranking[0].horse", equalTo("WAIKIKI SILVIO"))
                .body("ranking[1].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[2].horse", equalTo("HERCULES BOKO"));
    }

    @Test
    @DisplayName("README example 3 - input_2 produces HERCULES BOKO, TIMETOBELUCKY, WAIKIKI SILVIO")
    void readmeExample3() {
        given()
                .contentType(ContentType.XML)
                .body(resource("input_2.xml"))
        .when()
                .post(harryKartApp)
        .then()
                .assertThat()
                .statusCode(200)
                .and()
                .body("ranking[0].horse", equalTo("HERCULES BOKO"))
                .body("ranking[1].horse", equalTo("TIMETOBELUCKY"))
                .body("ranking[2].horse", equalTo("WAIKIKI SILVIO"));
    }

    private static File resource(String name) {
        return new File(HarryKartAppTest.class.getClassLoader().getResource(name).getFile());
    }
}
