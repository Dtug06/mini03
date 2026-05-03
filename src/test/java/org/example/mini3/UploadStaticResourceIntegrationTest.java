package org.example.mini3;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Kiểm thử regression: WebConfig map đúng URL /uploads/** tới thư mục uploads trên máy.
 * Nếu test này fail 404 — ảnh avatar cũng sẽ không hiển thị.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UploadStaticResourceIntegrationTest {

    private static final String PROBE_NAME = "integration-probe-mini3.bin";

    @LocalServerPort
    private int port;

    private Path probePath() {
        return Path.of(System.getProperty("user.dir"), "uploads", PROBE_NAME);
    }

    @AfterEach
    void cleanup() throws Exception {
        Files.deleteIfExists(probePath());
    }

    @Test
    void fileUnderUploadsDir_shouldBeServedAtUploadsUrl() throws Exception {
        Files.createDirectories(probePath().getParent());
        byte[] payload = {0x0a, (byte) 0xfe};
        Files.write(probePath(), payload);

        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        URI uri = URI.create("http://localhost:" + port + "/uploads/" + PROBE_NAME);
        HttpRequest req = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).GET().build();

        HttpResponse<byte[]> res = client.send(req, HttpResponse.BodyHandlers.ofByteArray());

        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.body()).isEqualTo(payload);
    }
}
