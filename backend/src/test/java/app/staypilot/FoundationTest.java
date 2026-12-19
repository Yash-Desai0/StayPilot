package app.staypilot;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FoundationTest {
    @LocalServerPort int port;
    @Autowired JdbcClient db;

    @Test
    void anonymousUsersCannotReadHotelAssignments() {
        int status = RestClient.create().get()
                .uri("http://127.0.0.1:" + port + "/api/v1/me")
                .exchange((request, response) -> response.getStatusCode().value());
        assertThat(status).isEqualTo(401);
    }

    @Test
    void endpointChecksTheMigratedDatabase() {
        var response = RestClient.create().get()
                .uri("http://127.0.0.1:" + port + "/api/v1/ready")
                .retrieve().toEntity(String.class);
        assertThat(response.getHeaders().getCacheControl()).contains("no-store");
        assertThat(response.getBody()).isEqualTo("{\"ready\":true}");
    }

    @Test
    @Transactional
    void hotelHasALocalTimeZoneByDefault() {
        assertThat(db.sql("INSERT INTO hotel(name) VALUES ('Demo') RETURNING time_zone")
                .query(String.class).single()).isEqualTo("Asia/Kolkata");
    }

    @Test
    @Transactional
    void rejectsBlankHotelNames() {
        assertThatThrownBy(() -> db.sql("INSERT INTO hotel(name) VALUES ('  ')").update())
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
