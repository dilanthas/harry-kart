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
    void rejectsBodyAboveByteLimitBeforeParsing() throws Exception {
        play(" ".repeat(2 * 1024 * 1024 + 1))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.errors[0]").value("The XML request body must be at most 2 MiB."));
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
