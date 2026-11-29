package la.captcha.keycloak;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaClientIssueTest {

    private HttpServer server;
    private String base;
    private volatile String lastBody;
    private volatile String lastContentType;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() { server.stop(0); }

    private void respond(int status, String json) {
        server.createContext("/v1/server/challenge/issue", ex -> {
            lastBody = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            lastContentType = ex.getRequestHeaders().getFirst("Content-Type");
            byte[] b = json.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, b.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(b); }
        });
        server.start();
    }

    @Test
    void issuesTokenWithFormEncodedBody() {
        respond(200, "{\"code\":0,\"data\":{\"server_token\":\"sct_1\",\"expires_in\":300}}");
        IssueResult r = new CaptchalaClient(base, "k", "s").issueServerToken("login", 300, "9.9.9.9");
        assertTrue(r.ok);
        assertEquals("sct_1", r.serverToken);
        assertEquals(300, r.expiresIn);
        assertEquals("application/x-www-form-urlencoded", lastContentType);
        assertTrue(lastBody.contains("action=login"));
        assertTrue(lastBody.contains("ttl=300"));
        assertTrue(lastBody.contains("bind_ip=9.9.9.9"));
    }

    @Test
    void emptyTokenFails() {
        respond(200, "{\"code\":0,\"data\":{}}");
        IssueResult r = new CaptchalaClient(base, "k", "s").issueServerToken("login", 300, null);
        assertFalse(r.ok);
        assertEquals("empty_token", r.error);
    }

    @Test
    void httpErrorFails() {
        respond(403, "nope");
        IssueResult r = new CaptchalaClient(base, "k", "s").issueServerToken("login", 300, null);
        assertFalse(r.ok);
        assertEquals("http_403", r.error);
    }
}
