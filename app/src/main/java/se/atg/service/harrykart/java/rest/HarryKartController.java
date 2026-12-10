package se.atg.service.harrykart.java.rest;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.atg.service.harrykart.java.domain.FinishedParticipant;
import se.atg.service.harrykart.java.domain.HarryKartRequestMapper;
import se.atg.service.harrykart.java.domain.Race;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.service.HarryKartService;
import se.atg.service.harrykart.java.validation.HarryKartRequestValidator;

import java.util.List;

@RestController
@RequestMapping("/java/api")
public class HarryKartController {

    private final HarryKartRequestValidator harryKartRequestValidator;
    private final HarryKartRequestMapper harryKartRequestMapper;
    private final HarryKartService harryKartService;

    public HarryKartController(HarryKartRequestValidator harryKartRequestValidator,
                                HarryKartRequestMapper harryKartRequestMapper,
                                HarryKartService harryKartService) {
        this.harryKartRequestValidator = harryKartRequestValidator;
        this.harryKartRequestMapper = harryKartRequestMapper;
        this.harryKartService = harryKartService;
    }

    @PostMapping(path = "/play", consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public RankingResponse playHarryKart(@RequestBody HarryKartType input) {
        harryKartRequestValidator.validate(input);
        Race race = harryKartRequestMapper.toDomain(input);
        List<FinishedParticipant> topFinishers = harryKartService.play(race);
        return RankingResponse.from(topFinishers);
    }
}
