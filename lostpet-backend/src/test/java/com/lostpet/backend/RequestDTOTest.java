package com.lostpet.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lostpet.backend.request.RequestDTO;
import com.lostpet.backend.request.Status;
import org.assertj.core.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class RequestDTOTest {

    private JacksonTester<RequestDTO> json;
    private JacksonTester<RequestDTO[]> jsonList;

    private RequestDTO[] requests;
    String pattern = "yyyy-MM-dd HH:mm:ss";
    DateFormat simpleDateFormat = new SimpleDateFormat(pattern);

    @BeforeEach
    void setUp() throws ParseException {
        ObjectMapper mapper = new JacksonConfiguration().jackson2ObjectMapperBuilder().build();
        JacksonTester.initFields(this, mapper);


        requests = Arrays.array(
                new RequestDTO(99L, 123.45, 34.111, "+35912345678", Status.CLOSED.name(), "wrong request", "Sirko, pes, hcihua-hua", simpleDateFormat.parse("2024-11-27 16:35:10"), simpleDateFormat.parse("2024-11-27 16:45:10")),
                new RequestDTO(100L, 456.78, 56.78, "facebook link", Status.FOUND.name(), "rescued", "Murzik, kit, rudij", simpleDateFormat.parse("2024-11-27 15:35:10"), simpleDateFormat.parse("2024-11-30 16:45:10")),
                new RequestDTO(101L, 11.12, 9.10, "viber group", Status.FOUND.name(), "dead", "unknown type of animal", simpleDateFormat.parse("2021-11-27 16:35:10"), simpleDateFormat.parse("2021-11-27 16:45:10"))
        );
    }

    @Test
    void requestSerializationTest() throws IOException {
        RequestDTO request = requests[0];
//        System.out.println(json.write(request));

        assertThat(json.write(request)).isStrictlyEqualToJson("single.json");

        assertThat(json.write(request)).hasJsonPathNumberValue("@.id");
        assertThat(json.write(request)).extractingJsonPathNumberValue("@.id")
                .isEqualTo(99);

        assertThat(json.write(request)).hasJsonPathNumberValue("@.lat");
        assertThat(json.write(request)).extractingJsonPathNumberValue("@.lat")
                .isEqualTo(123.45);

        assertThat(json.write(request)).hasJsonPathNumberValue("@.lon");
        assertThat(json.write(request)).extractingJsonPathNumberValue("@.lon")
                .isEqualTo(34.111);

        assertThat(json.write(request)).hasJsonPathStringValue("@.origin");
        assertThat(json.write(request)).extractingJsonPathStringValue("@.origin")
                .isEqualTo("+35912345678");

        assertThat(json.write(request)).hasJsonPathStringValue("@.status");
        assertThat(json.write(request)).extractingJsonPathStringValue("@.status")
                .isEqualTo("CLOSED");

        assertThat(json.write(request)).hasJsonPathStringValue("@.resolution");
        assertThat(json.write(request)).extractingJsonPathStringValue("@.resolution")
                .isEqualTo("wrong request");

        assertThat(json.write(request)).hasJsonPathStringValue("@.data");
        assertThat(json.write(request)).extractingJsonPathStringValue("@.data")
                .isEqualTo("Sirko, pes, hcihua-hua");

        assertThat(json.write(request)).hasJsonPathStringValue("@.created_at");
        assertThat(json.write(request)).extractingJsonPathStringValue("@.created_at")
                .isEqualTo("2024-11-27 16:35:10");

        assertThat(json.write(request)).hasJsonPathStringValue("@.closed_at");
        assertThat(json.write(request)).extractingJsonPathStringValue("@.closed_at")
                .isEqualTo("2024-11-27 16:45:10");
    }

    @Test
    void requestDeserializationTest() throws IOException, ParseException {
        String expected = """
                {
                   "id": 99,
                   "lat": 123.45,
                   "lon": 34.111,
                   "origin": "+35912345678",
                   "status": "CLOSED",
                   "resolution": "wrong request",
                   "data": "Sirko, pes, hcihua-hua",
                   "created_at": "2024-11-27 16:35:10",
                   "closed_at": "2024-11-27 16:45:10"
                 }
                """;
        assertThat(json.parse(expected))
                .isEqualTo(new RequestDTO(
                        99L,
                        123.45,
                        34.111,
                        "+35912345678",
                        Status.CLOSED.name(),
                        "wrong request",
                        "Sirko, pes, hcihua-hua",
                        simpleDateFormat.parse("2024-11-27 16:35:10"),
                        simpleDateFormat.parse("2024-11-27 16:45:10")
                ));
        assertThat(json.parseObject(expected).getId()).isEqualTo(99L);
        assertThat(json.parseObject(expected).getLat()).isEqualTo(123.45);
        assertThat(json.parseObject(expected).getLon()).isEqualTo(34.111);
        assertThat(json.parseObject(expected).getOrigin()).isEqualTo("+35912345678");
        assertThat(json.parseObject(expected).getStatus()).isEqualTo("CLOSED");
        assertThat(json.parseObject(expected).getResolution()).isEqualTo("wrong request");
        assertThat(json.parseObject(expected).getData()).isEqualTo("Sirko, pes, hcihua-hua");
        assertThat(json.parseObject(expected).getCreatedAt()).isEqualTo(simpleDateFormat.parse("2024-11-27 16:35:10"));
        assertThat(json.parseObject(expected).getClosedAt()).isEqualTo(simpleDateFormat.parse("2024-11-27 16:45:10"));
    }

    @Test
    void requestListSerializationTest() throws IOException {
        assertThat(jsonList.write(requests)).isStrictlyEqualToJson("list.json");
    }

    @Test
    void cashCardListDeserializationTest() throws IOException {
        String expected = """
                [
                    {
                      "id": 99,
                      "lat": 123.45,
                      "lon": 34.111,
                      "origin": "+35912345678",
                      "status": "CLOSED",
                      "resolution": "wrong request",
                      "data": "Sirko, pes, hcihua-hua",
                      "created_at": "2024-11-27 16:35:10",
                      "closed_at": "2024-11-27 16:45:10"
                    },
                    {
                      "id": 100,
                      "lat": 456.78,
                      "lon": 56.78,
                      "origin": "facebook link",
                      "status": "FOUND",
                      "resolution": "rescued",
                      "data": "Murzik, kit, rudij",
                      "created_at": "2024-11-27 15:35:10",
                      "closed_at": "2024-11-30 16:45:10"
                    },
                    {
                      "id": 101,
                      "lat": 11.12,
                      "lon": 9.10,
                      "origin": "viber group",
                      "status": "FOUND",
                      "resolution": "dead",
                      "data": "unknown type of animal",
                      "created_at": "2021-11-27 16:35:10",
                      "closed_at": "2021-11-27 16:45:10"
                    }
                  ]
                """;
        assertThat(jsonList.parse(expected)).isEqualTo(requests);
    }
}
