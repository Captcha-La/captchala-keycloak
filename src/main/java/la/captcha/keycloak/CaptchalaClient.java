package la.captcha.keycloak;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Server-side HTTP client for the Captchala API (issue + validate). */
public class CaptchalaClient {

    private final String apiBase;
    private final String appKey;
    private final String appSecret;
    private final HttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();

    public CaptchalaClient(String apiBase, String appKey, String appSecret) {
        this(apiBase, appKey, appSecret,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
    }

    public CaptchalaClient(String apiBase, String appKey, String appSecret, HttpClient http) {
        this.apiBase = apiBase;
        this.appKey = appKey;
        this.appSecret = appSecret;
        this.http = http;
    }

    public ValidateResult validate(String passToken, String clientIp) {
        if (passToken == null || passToken.isBlank()) {
            return ValidateResult.unverifiable("missing_token");
        }
        try {
            String body = mapper.createObjectNode()
                    .put("pass_token", passToken)
                    .put("client_ip", clientIp == null ? "" : clientIp)
                    .put("keep_token", false)
                    .toString();
            HttpRequest req = HttpRequest.newBuilder(URI.create(apiBase + "/v1/validate"))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .header("X-App-Key", appKey)
                    .header("X-App-Secret", appSecret)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                return ValidateResult.unverifiable("http_" + resp.statusCode());
            }
            JsonNode root = mapper.readTree(resp.body());
            JsonNode data = root.path("data");
            boolean degraded = data.path("degraded").asBoolean(false);
            ValidateResult r = new ValidateResult();
            r.wasAbleToVerify = true;
            r.valid = data.path("valid").asBoolean(false) || degraded;
            r.degraded = degraded;
            r.challengeId = data.path("challenge_id").asText("");
            r.action = data.path("action").asText("");
            r.uid = data.path("uid").asText("");
            if (!r.valid) r.error = root.path("msg").asText("invalid_token");
            return r;
        } catch (Exception e) {
            return ValidateResult.unverifiable(e.getClass().getSimpleName());
        }
    }

    public IssueResult issueServerToken(String action, int ttlSeconds, String bindIp) {
        try {
            StringBuilder form = new StringBuilder();
            form.append("action=").append(enc(action)).append("&ttl=").append(ttlSeconds);
            if (bindIp != null && !bindIp.isBlank()) {
                form.append("&bind_ip=").append(enc(bindIp));
            }
            HttpRequest req = HttpRequest.newBuilder(URI.create(apiBase + "/v1/server/challenge/issue"))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("X-App-Key", appKey)
                    .header("X-App-Secret", appSecret)
                    .POST(HttpRequest.BodyPublishers.ofString(form.toString(), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                return IssueResult.fail("http_" + resp.statusCode());
            }
            JsonNode data = mapper.readTree(resp.body()).path("data");
            String token = data.path("server_token").asText("");
            if (token.isBlank()) return IssueResult.fail("empty_token");
            IssueResult r = new IssueResult();
            r.ok = true;
            r.serverToken = token;
            r.expiresIn = data.path("expires_in").asInt(300);
            return r;
        } catch (Exception e) {
            return IssueResult.fail(e.getClass().getSimpleName());
        }
    }

    private static String enc(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }
}
