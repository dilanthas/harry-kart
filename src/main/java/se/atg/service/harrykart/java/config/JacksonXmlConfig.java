package se.atg.service.harrykart.java.config;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlText;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.atg.service.harrykart.java.generated.LaneType;

import java.math.BigInteger;

@Configuration
public class JacksonXmlConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer xmlUnwrappedListsCustomizer() {
        return builder -> builder
                .postConfigurer(objectMapper -> {
                    if (objectMapper instanceof XmlMapper xmlMapper) {
                        xmlMapper.setDefaultUseWrapper(false);
                    }
                })
                .mixIn(LaneType.class, LaneTypeMixin.class);
    }

    public abstract static class LaneTypeMixin {
        @JacksonXmlText
        abstract BigInteger getValue();
    }
}
