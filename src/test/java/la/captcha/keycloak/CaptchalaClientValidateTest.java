package la.captcha.keycloak;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaClientValidateTest {

    private HttpServer server;
    private String base;
    private volatile String lastBody;
    private volatile String lastAppKey;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() { server.stop(0); }

    private void respond(String path, int status, String json) {
        server.createContext(path, ex -> {
            lastBody = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            lastAppKey = ex.getRequestHeaders().getFirst("X-App-Key");
            byte[] b = json.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, b.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(b); }
        });
        server.start();
    }

    @Test
    void validReturnsValidAndForwardsHeadersAndToken() {
        respond("/v1/validate", 200, "{\"code\":0,\"msg\":\"ok\",\"data\":{\"valid\":true,\"challenge_id\":\"ch_1\",\"action\":\"login\",\"uid\":\"u9\"}}");
        CaptchalaClient c = new CaptchalaClient(base, "app_k", "sec_s");
        ValidateResult r = c.validate("pt_abc", "1.2.3.4");
        assertTrue(r.wasAbleToVerify);
        assertTrue(r.valid);
        assertEquals("ch_1", r.challengeId);
        assertEquals("u9", r.uid);
        assertEquals("app_k", lastAppKey);
        assertTrue(lastBody.contains("\"pass_token\":\"pt_abc\""));
        assertTrue(lastBody.contains("\"client_ip\":\"1.2.3.4\""));
        assertTrue(lastBody.contains("\"keep_token\":false"));
    }

    @Test
    void invalidTokenIsVerifiableButNotValid() {
        respond("/v1/validate", 200, "{\"code\":0,\"msg\":\"bad\",\"data\":{\"valid\":false}}");
        ValidateResult r = new CaptchalaClient(base, "k", "s").validate("pt_x", "");
        assertTrue(r.wasAbleToVerify);
        assertFalse(r.valid);
    }

    @Test
    void degradedCountsAsValid() {
        respond("/v1/validate", 200, "{\"code\":0,\"data\":{\"valid\":false,\"degraded\":true}}");
        ValidateResult r = new CaptchalaClient(base, "k", "s").validate("pt_x", "");
        assertTrue(r.wasAbleToVerify);
        assertTrue(r.valid);
        assertTrue(r.degraded);
    }

    @Test
    void httpErrorIsUnverifiable() {
        respond("/v1/validate", 500, "boom");
        ValidateResult r = new CaptchalaClient(base, "k", "s").validate("pt_x", "");
        assertFalse(r.wasAbleToVerify);
        assertFalse(r.valid);
    }

    @Test
    void missingTokenIsUnverifiableWithoutNetwork() {
        ValidateResult r = new CaptchalaClient("http://127.0.0.1:1", "k", "s").validate("", "");
        assertFalse(r.wasAbleToVerify);
        assertEquals("missing_token", r.error);
    }
}
