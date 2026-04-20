package com.lostpet.backend;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.lostpet.backend.request.RequestDTO;
import net.minidev.json.JSONArray;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BackendApplicationTests {
    @Autowired
    TestRestTemplate restTemplate;

    @Test
    void shouldReturnARequestWhenDataIsSaved() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests/99", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        DocumentContext documentContext = JsonPath.parse(response.getBody());
        Number id = documentContext.read("$.id");
        assertThat(id).isEqualTo(99);

        Double lat = documentContext.read("$.lat");
        assertThat(lat).isEqualTo(123.45);

        Double lon = documentContext.read("$.lon");
        assertThat(lon).isEqualTo(34.111);

        String origin = documentContext.read("$.origin");
        assertThat(origin).isEqualTo("+35912345678");

        String status = documentContext.read("$.status");
        assertThat(status).isEqualTo("CLOSED");

        String resolution = documentContext.read("$.resolution");
        assertThat(resolution).isEqualTo("wrong request");

        String data = documentContext.read("$.data");
        assertThat(data).isEqualTo("Sirko, pes, hcihua-hua");
//        System.out.println(documentContext.toString());
//        fail();
    }

    @Test
    void shouldNotReturnARequestWithAnUnknownId() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests/1000", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isBlank();
    }

    @Test
    @DirtiesContext
    void shouldCreateANewRequest() {
        RequestDTO newRequest = new RequestDTO(
                0L,
                123.45,
                34.111,
                "+35912345678",
                null,
                null,
                "Sirko, pes, hcihua-hua",
                null,
                null
        );
        ResponseEntity<Void> createResponse = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .postForEntity("/requests", newRequest, Void.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        URI locationOfNewRequest = createResponse.getHeaders().getLocation();
        ResponseEntity<String> getResponse = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity(locationOfNewRequest, String.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        DocumentContext documentContext = JsonPath.parse(getResponse.getBody());
        Number id = documentContext.read("$.id");
        String data = documentContext.read("$.data");
        String status = documentContext.read("$.status");
        String createdAt = documentContext.read("$.created_at");

        assertThat(id).isNotNull();
        assertThat(data).isEqualTo("Sirko, pes, hcihua-hua");
        assertThat(status).isEqualTo("NEW");
        assertThat(createdAt).isNotNull();

    }

    @Test
    void shouldReturnAllRequestsWhenListIsRequested() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        System.out.println(response.getBody());
        DocumentContext documentContext = JsonPath.parse(response.getBody());
        int cashCardCount = documentContext.read("$.length()");
        assertThat(cashCardCount).isEqualTo(3);

        JSONArray ids = documentContext.read("$..id");
        assertThat(ids).containsExactlyInAnyOrder(99, 100, 101);

        JSONArray data = documentContext.read("$..data");
        assertThat(data).containsExactlyInAnyOrder("Sirko, pes, hcihua-hua", "Murzik, kit, rudij", "unknown type of animal");
    }

    @Test
    void shouldReturnAPageOfRequests() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests?page=0&size=1", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        DocumentContext documentContext = JsonPath.parse(response.getBody());
        JSONArray page = documentContext.read("$[*]");
        assertThat(page.size()).isEqualTo(1);
    }

    @Test
    void shouldReturnASortedPageOfRequests() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests?page=0&size=1&sort=resolution,desc", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        DocumentContext documentContext = JsonPath.parse(response.getBody());
        JSONArray read = documentContext.read("$[*]");
        assertThat(read.size()).isEqualTo(1);

        String resolution = documentContext.read("$[0].resolution");
        assertThat(resolution).isEqualTo("wrong request");
    }

    @Test
    void shouldReturnASortedPageOfRequestsWithNoParametersAndUseDefaultValues() {
        ResponseEntity<String> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        DocumentContext documentContext = JsonPath.parse(response.getBody());
        JSONArray page = documentContext.read("$[*]");
        assertThat(page.size()).isEqualTo(3);

        JSONArray ids = documentContext.read("$..id");
        assertThat(ids).containsExactly(99, 100, 101);
    }

    @Test
    @DirtiesContext
    void shouldUpdateAnExistingRequest() {
        RequestDTO requestUpdate = new RequestDTO(
                0L,
                123.45,
                34.111,
                "+35900000000",
                null,
                null,
                "Sirko, pes, hcihua-hua",
                null,
                null
        );
        HttpEntity<RequestDTO> request = new HttpEntity<>(requestUpdate);
        ResponseEntity<Void> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .exchange("/requests/99", HttpMethod.PUT, request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<String> getResponse = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .getForEntity("/requests/99", String.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        DocumentContext documentContext = JsonPath.parse(getResponse.getBody());
        Number id = documentContext.read("$.id");
        String origin = documentContext.read("$.origin");
        assertThat(id).isEqualTo(99);
        assertThat(origin).isEqualTo("+35900000000");
    }

    @Test
    void shouldNotUpdateARequestThatDoesNotExist() {
        RequestDTO unknownRequest = new RequestDTO(
                0L,
                123.45,
                34.111,
                "+35900000000",
                null,
                null,
                "Sirko, pes, hcihua-hua",
                null,
                null
        );
        HttpEntity<RequestDTO> request = new HttpEntity<>(unknownRequest);
        ResponseEntity<Void> response = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .exchange("/requests/99999", HttpMethod.PUT, request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DirtiesContext
    void alalalal() {
               final String fileName = "test.txt";
        final byte[] content = "Hallo Word".getBytes();
        MockMultipartFile mockMultipartFile =
                new MockMultipartFile("file", fileName, "text/plain", content);
        ResponseEntity<Void> attachImage = restTemplate
                .withBasicAuth("sarah1", "abc123")
                .postForEntity("/requests/99/images", mockMultipartFile, Void.class);
        assertThat(attachImage.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
