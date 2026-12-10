package se.atg.service.harrykart.java;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HarryKartXmlValidationTest {

    private static final String SCHEMA_ERROR = "The XML does not match the Harry Kart request format.";

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @CsvSource({
            "0, TIMETOBELUCKY, HERCULES BOKO, CARGO DOOR",
            "1, WAIKIKI SILVIO, TIMETOBELUCKY, HERCULES BOKO",
            "2, HERCULES BOKO, TIMETOBELUCKY, WAIKIKI SILVIO"
    })
    void acceptsSchemaValidRace(int example, String first, String second, String third) throws Exception {
        play(readExample(example))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ranking[*].horse").value(contains(first, second, third)));
    }

    @Test
    void rejectsWrongRoot() throws Exception {
        rejects(sample().replace("harryKart", "otherRoot"), "The root element must be <harryKart>.");
    }

    @Test
    void rejectsMissingRequiredElement() throws Exception {
        rejects(sample().replaceFirst("<baseSpeed>10</baseSpeed>", ""), SCHEMA_ERROR + " Check line ");
    }

    @Test
    void rejectsInvalidInteger() throws Exception {
        rejects(sample().replace("<numberOfLoops>3</numberOfLoops>", "<numberOfLoops>three</numberOfLoops>"),
                SCHEMA_ERROR);
    }

    @Test
    void rejectsMissingNumberAttribute() throws Exception {
        rejects(sample().replaceFirst("<loop number=\"1\">", "<loop>"),
                SCHEMA_ERROR);
    }

    @Test
    void rejectsDocumentTypeDeclaration() throws Exception {
        rejects("<!DOCTYPE harryKart>\n" + sample(), "The request body must contain well-formed XML.");
    }

    @Test
    void rejectsMalformedXml() throws Exception {
        rejects("<harryKart><", "The request body must contain well-formed XML.");
    }

    @Test
    void rejectsEmptyBody() throws Exception {
        rejects("", "Provide an XML request body starting with <harryKart>.");
    }

    @Test
    void rejectsTrailingContent() throws Exception {
        rejects(sample() + "<extra/>", "The request body must contain well-formed XML.");
    }

    @Test
    void rejectsLoopNumberOutsideTheRace() throws Exception {
        rejects(sample().replace("<loop number=\"1\">", "<loop number=\"3\">"),
                "powerUps must contain exactly one loop for each of [1, 2]");
    }

    @Test
    void acceptsOneLapRaceWithEmptyPowerUps() throws Exception {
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

        play(xml)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking[*].horse").value(contains("A", "B", "C")));
    }

    @Test
    void returnsEmptyRankingWhenEveryHorseStops() throws Exception {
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

        play(xml)
                .andExpect(status().isOk())
                .andExpect(content().json("{\"ranking\":[]}"));
    }

    @Test
    void acceptsPowerUpLoopsAndLanesSuppliedOutOfOrderWithSameRanking() throws Exception {
        String reordered = """
                <harryKart>
                    <numberOfLoops>3</numberOfLoops>
                    <startList>
                        <participant><lane>1</lane><name>TIMETOBELUCKY</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>2</lane><name>CARGO DOOR</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>3</lane><name>HERCULES BOKO</name><baseSpeed>10</baseSpeed></participant>
                        <participant><lane>4</lane><name>WAIKIKI SILVIO</name><baseSpeed>10</baseSpeed></participant>
                    </startList>
                    <powerUps>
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
                        </loop>
                    </powerUps>
                </harryKart>
                """;

        play(reordered)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranking[*].horse")
                        .value(contains("TIMETOBELUCKY", "HERCULES BOKO", "CARGO DOOR")));
    }

    private void rejects(String xml, String messageStart) throws Exception {
        play(xml)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0]", startsWith(messageStart)));
    }

    private ResultActions play(String xml) throws Exception {
        return mvc.perform(post("/java/api/play").contentType(MediaType.APPLICATION_XML).content(xml));
    }

    private static String sample() throws IOException {
        return readExample(0);
    }

    private static String readExample(int example) throws IOException {
        return new ClassPathResource("input_" + example + ".xml").getContentAsString(StandardCharsets.UTF_8);
    }
}
