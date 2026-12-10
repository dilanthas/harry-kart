package se.atg.service.harrykart.java.config;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.ValidationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.lang.Nullable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.xml.sax.SAXException;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.validation.HarryKartValidationException;

import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Configuration
public class HarryKartXmlConfig implements WebMvcConfigurer {

    private final HarryKartXmlReader reader;

    public HarryKartXmlConfig() throws IOException, JAXBException, SAXException {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        try (var input = new ClassPathResource("input.xsd").getInputStream()) {
            reader = new HarryKartXmlReader(JAXBContext.newInstance(HarryKartType.class),
                    factory.newSchema(new StreamSource(input)));
        }
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.addFirst(reader);
    }

    private static class HarryKartXmlReader extends AbstractHttpMessageConverter<HarryKartType> {

        private static final Logger log = LoggerFactory.getLogger(HarryKartXmlReader.class);
        private static final int MAX_REQUEST_BYTES = 2 * 1024 * 1024;
        private static final QName ROOT = new QName("harryKart");
        private static final String MALFORMED_XML = "The request body must contain well-formed XML.";

        private final JAXBContext context;
        private final Schema schema;

        HarryKartXmlReader(JAXBContext context, Schema schema) {
            super(MediaType.APPLICATION_XML);
            this.context = context;
            this.schema = schema;
        }

        @Override
        protected boolean supports(Class<?> type) {
            return type == HarryKartType.class;
        }

        @Override
        public boolean canWrite(Class<?> type, @Nullable MediaType mediaType) {
            return false;
        }

        @Override
        protected HarryKartType readInternal(Class<? extends HarryKartType> type, HttpInputMessage input)
                throws IOException {
            AtomicReference<String> validationError = new AtomicReference<>();
            try {
                XMLStreamReader xml = createXmlReader(input);
                try {
                    requireRaceRoot(xml);
                    HarryKartType race = unmarshalRace(xml, validationError);
                    readToEndOfDocument(xml);
                    return race;
                } finally {
                    closeQuietly(xml);
                }
            } catch (JAXBException | XMLStreamException exception) {
                String message = validationError.get();
                throw new HarryKartValidationException(List.of(message == null ? MALFORMED_XML : message), exception);
            }
        }

        private static XMLStreamReader createXmlReader(HttpInputMessage input)
                throws IOException, XMLStreamException {
            byte[] body = input.getBody().readNBytes(MAX_REQUEST_BYTES + 1);
            if (body.length > MAX_REQUEST_BYTES) {
                throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                        "The XML request body must be at most 2 MiB.");
            }

            var bodyStream = new ByteArrayInputStream(body);
            XMLInputFactory factory = XMLInputFactory.newFactory();
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

            MediaType contentType = input.getHeaders().getContentType();
            var charset = contentType == null ? null : contentType.getCharset();
            return charset == null
                    ? factory.createXMLStreamReader(bodyStream)
                    : factory.createXMLStreamReader(bodyStream, charset.name());
        }

        private static void requireRaceRoot(XMLStreamReader xml) throws XMLStreamException {
            xml.nextTag();
            if (!ROOT.equals(xml.getName())) {
                throw new HarryKartValidationException(List.of("The root element must be <harryKart>."));
            }
        }

        private HarryKartType unmarshalRace(XMLStreamReader xml, AtomicReference<String> validationError)
                throws JAXBException {
            var unmarshaller = context.createUnmarshaller();
            unmarshaller.setSchema(schema);
            unmarshaller.setEventHandler(event -> {
                if (event.getSeverity() == ValidationEvent.WARNING) {
                    return true;
                }
                validationError.set(schemaErrorMessage(event));
                return false;
            });
            return unmarshaller.unmarshal(xml, HarryKartType.class).getValue();
        }

        private static void readToEndOfDocument(XMLStreamReader xml) throws XMLStreamException {
            while (xml.hasNext()) {
                xml.next();
            }
        }

        private static void closeQuietly(XMLStreamReader xml) {
            try {
                xml.close();
            } catch (XMLStreamException exception) {
                log.warn("Failed to close XML stream reader", exception);
            }
        }

        private static String schemaErrorMessage(ValidationEvent event) {
            String message = "The XML does not match the Harry Kart request format.";
            var location = event.getLocator();
            if (location == null || location.getLineNumber() <= 0) {
                return message;
            }
            String position = "line " + location.getLineNumber();
            if (location.getColumnNumber() > 0) {
                position += ", column " + location.getColumnNumber();
            }
            return message + " Check " + position + ".";
        }

        @Override
        protected void writeInternal(HarryKartType race, HttpOutputMessage output) {
            throw new UnsupportedOperationException();
        }
    }
}
