package uk.gov.hmcts.reform.judicialbooking.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.judicialbooking.controller.advice.ErrorResponse;
import uk.gov.hmcts.reform.judicialbooking.data.BookingEntity;
import uk.gov.hmcts.reform.judicialbooking.domain.model.BookingQueryRequest;
import uk.gov.hmcts.reform.judicialbooking.domain.model.BookingQueryResponse;
import uk.gov.hmcts.reform.judicialbooking.domain.model.BookingRequest;
import uk.gov.hmcts.reform.judicialbooking.domain.model.BookingRequestWrapper;
import uk.gov.hmcts.reform.judicialbooking.domain.model.BookingResponse;
import uk.gov.hmcts.reform.judicialbooking.domain.model.JudicialRefreshRequest;
import uk.gov.hmcts.reform.judicialbooking.domain.model.UserRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JacksonContractGoldenTest {

    private static final UUID BOOKING_ID = UUID.fromString("efae8b33-97eb-4469-8715-516114517193");
    private static final String USER_ID = "631d322c-eea7-4d53-bd92-e6ec51bcb390";

    private JsonMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = ProductionJsonMapper.create();
    }

    @Test
    void deserializeMandatoryCreateRequestFromGoldenJson() throws Exception {
        BookingRequestWrapper wrapper = mapper.readValue(
            readGolden("create-booking-request-mandatory.json"),
            BookingRequestWrapper.class
        );

        assertNotNull(wrapper.getBookingRequest());
        assertEquals(LocalDate.of(2026, 12, 23), wrapper.getBookingRequest().getBeginDate());
        assertEquals(LocalDate.of(2026, 12, 23), wrapper.getBookingRequest().getEndDate());
        assertNull(wrapper.getBookingRequest().getUserId());
        assertNull(wrapper.getBookingRequest().getRegionId());
        assertNull(wrapper.getBookingRequest().getLocationId());
    }

    @Test
    void deserializeFullCreateRequestFromGoldenJson() throws Exception {
        BookingRequestWrapper wrapper = mapper.readValue(
            readGolden("create-booking-request-full.json"),
            BookingRequestWrapper.class
        );

        BookingRequest request = wrapper.getBookingRequest();
        assertEquals(USER_ID, request.getUserId());
        assertEquals("region1", request.getRegionId());
        assertEquals("location1", request.getLocationId());
        assertEquals(LocalDate.of(2026, 12, 23), request.getBeginDate());
        assertEquals(LocalDate.of(2026, 12, 23), request.getEndDate());
    }

    @Test
    void serializeMandatoryCreateResponseMatchesGoldenJson() throws Exception {
        BookingResponse response = new BookingResponse(mandatoryBooking());
        String json = mapper.writeValueAsString(response);

        assertJsonEquals(readGolden("create-booking-response-mandatory.json"), json);
        assertTrue(json.contains("\"bookingResponse\""));
        assertFalse(json.contains("bookingResponseEntity"));
        assertFalse(json.contains("regionId"));
        assertFalse(json.contains("locationId"));
        assertTrue(json.contains("\"beginTime\":\"2026-12-23T00:00:00Z\"")
            || json.contains("\"beginTime\": \"2026-12-23T00:00:00Z\""));
    }

    @Test
    void serializeFullCreateResponseMatchesGoldenJson() throws Exception {
        BookingEntity booking = mandatoryBooking();
        booking.setRegionId("region1");
        booking.setLocationId("location1");
        String json = mapper.writeValueAsString(new BookingResponse(booking));

        assertJsonEquals(readGolden("create-booking-response-full.json"), json);
        assertTrue(json.contains("\"bookingResponse\""));
        assertFalse(json.contains("bookingResponseEntity"));
    }

    @Test
    void deserializeCreateResponseGoldenJsonPreservesFormattedTimestamps() throws Exception {
        BookingResponse response = mapper.readValue(
            readGolden("create-booking-response-mandatory.json"),
            BookingResponse.class
        );

        BookingEntity booking = response.getBookingResponseEntity();
        assertEquals(BOOKING_ID, booking.getId());
        assertEquals(USER_ID, booking.getUserId());
        assertEquals("2026-12-23T00:00:00Z", booking.getBeginTime().withZoneSameInstant(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern(Constants.DATETIME_PATTERN)));
        assertEquals("Booking record is successfully created", booking.getLog());
        assertNull(booking.getRegionId());
        assertNull(booking.getLocationId());
    }

    @Test
    void deserializeQueryRequestFromGoldenJson() throws Exception {
        BookingQueryRequest request = mapper.readValue(
            readGolden("query-booking-request.json"),
            BookingQueryRequest.class
        );

        assertEquals(List.of(USER_ID), request.getQueryRequest().getUserIds());
    }

    @Test
    void serializeQueryResponseMatchesGoldenJsonAndOmitsTransientLog() throws Exception {
        BookingEntity booking = BookingEntity.builder()
            .id(BOOKING_ID)
            .userId(USER_ID)
            .regionId("south-east")
            .locationId("BA1")
            .beginTime(utc("2026-12-23T00:00:00Z"))
            .endTime(utc("2026-12-24T00:00:00Z"))
            .created(utc("2026-12-23T10:15:30Z"))
            .build();
        String json = mapper.writeValueAsString(new BookingQueryResponse(List.of(booking)));

        assertJsonEquals(readGolden("query-booking-response.json"), json);
        assertTrue(json.contains("\"bookings\""));
        assertFalse(json.contains("bookingEntities"));
        assertFalse(json.contains("\"log\""));
    }

    @Test
    void serializeErrorResponseMatchesGoldenJson() throws Exception {
        ErrorResponse errorResponse = ErrorResponse.builder()
            .errorCode(400)
            .errorMessage("Bad Request")
            .errorDescription("RegionId cannot be Null or Empty, if LocationId is available")
            .timeStamp("23-12-2026 10:15:30.123")
            .build();
        String json = mapper.writeValueAsString(errorResponse);

        assertJsonEquals(readGolden("error-response.json"), json);
        assertTrue(json.contains("\"errorCode\""));
        assertTrue(json.contains("\"errorMessage\""));
        assertTrue(json.contains("\"errorDescription\""));
        assertTrue(json.contains("\"timeStamp\""));
    }

    @Test
    void serializeJudicialRefreshRequestMatchesGoldenJson() throws Exception {
        JudicialRefreshRequest request = JudicialRefreshRequest.builder()
            .refreshRequest(UserRequest.builder()
                .userIds(List.of(
                    "5629957f-4dcd-40b8-a0b2-e64ff5898b28",
                    "5629957f-4dcd-40b8-a0b2-e64ff5898b29"
                ))
                .build())
            .build();
        String json = mapper.writeValueAsString(request);

        assertJsonEquals(readGolden("judicial-refresh-request.json"), json);
        assertTrue(json.contains("\"refreshRequest\""));
        assertFalse(json.contains("user_ids"));
    }

    @Test
    void unknownPropertiesAreIgnoredOnCreateRequest() throws Exception {
        String json = """
            {
              "bookingRequest": {
                "beginDate": "2026-12-23",
                "endDate": "2026-12-23",
                "unexpectedField": "ignored"
              },
              "extraRoot": true
            }
            """;

        BookingRequestWrapper wrapper = mapper.readValue(json, BookingRequestWrapper.class);
        assertEquals(LocalDate.of(2026, 12, 23), wrapper.getBookingRequest().getBeginDate());
    }

    @Test
    void multiConstructorBookingTypesRoundTrip() throws Exception {
        BookingRequest request = new BookingRequest(
            USER_ID,
            "region1",
            "location1",
            LocalDate.of(2026, 12, 23),
            LocalDate.of(2026, 12, 23)
        );
        BookingRequest restored = mapper.readValue(mapper.writeValueAsString(request), BookingRequest.class);
        assertEquals(request.getUserId(), restored.getUserId());
        assertEquals(request.getRegionId(), restored.getRegionId());
        assertEquals(request.getLocationId(), restored.getLocationId());
        assertEquals(request.getBeginDate(), restored.getBeginDate());
        assertEquals(request.getEndDate(), restored.getEndDate());

        BookingEntity booking = mandatoryBooking();
        BookingEntity restoredBooking = mapper.readValue(mapper.writeValueAsString(booking), BookingEntity.class);
        assertEquals(booking.getId(), restoredBooking.getId());
        assertEquals(booking.getBeginTime().toInstant(), restoredBooking.getBeginTime().toInstant());
        assertEquals(booking.getLog(), restoredBooking.getLog());
    }

    @Test
    void snakeCaseNamesDoNotBindCreateRequestFields() throws Exception {
        String json = """
            {
              "booking_request": {
                "begin_date": "2026-12-23",
                "end_date": "2026-12-23"
              }
            }
            """;

        BookingRequestWrapper wrapper = mapper.readValue(json, BookingRequestWrapper.class);
        assertNull(wrapper.getBookingRequest());
    }

    private BookingEntity mandatoryBooking() {
        return BookingEntity.builder()
            .id(BOOKING_ID)
            .userId(USER_ID)
            .beginTime(utc("2026-12-23T00:00:00Z"))
            .endTime(utc("2026-12-24T00:00:00Z"))
            .created(utc("2026-12-23T10:15:30Z"))
            .log("Booking record is successfully created")
            .build();
    }

    private static ZonedDateTime utc(String value) {
        return ZonedDateTime.parse(value);
    }

    private void assertJsonEquals(String expected, String actual) {
        JsonNode expectedNode = mapper.readTree(expected);
        JsonNode actualNode = mapper.readTree(actual);
        assertEquals(expectedNode, actualNode);
    }

    private static String readGolden(String name) throws IOException {
        try (InputStream in = JacksonContractGoldenTest.class.getResourceAsStream("/golden/" + name)) {
            assertNotNull(in, "Missing golden fixture " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
