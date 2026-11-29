package la.captcha.keycloak;

import java.util.Map;

/** Reads per-execution Captchala configuration from a Keycloak config map. */
public final class CaptchalaConfig {

    public static final String APP_KEY = "app.key";
    public static final String APP_SECRET = "app.secret";
    public static final String PRODUCT = "product";
    public static final String ACTION = "action";
    public static final String LANGUAGE = "language";
    public static final String FAIL_CLOSED = "fail.closed";
    public static final String USE_SERVER_TOKEN = "use.server.token";

    // Fixed CaptchaLa infrastructure — not admin-configurable.
    public static final String API_BASE = "https://apiv1.captcha.la";
    public static final String SCRIPT_URL = "https://api.captcha.la/sdk/jslib/captchala.js";
    public static final String CSS_URL = "https://api.captcha.la/sdk/jslib/captchala.css";
    public static final String DEFAULT_PRODUCT = "float";

    private final Map<String, String> cfg;
    private final String defaultAction;

    public CaptchalaConfig(Map<String, String> cfg, String defaultAction) {
        this.cfg = cfg == null ? Map.of() : cfg;
        this.defaultAction = defaultAction;
    }

    private String get(String key, String def) {
        String v = cfg.get(key);
        return (v == null || v.isBlank()) ? def : v;
    }

    public String appKey() { return get(APP_KEY, ""); }
    public String appSecret() { return get(APP_SECRET, ""); }
    // Fixed infrastructure — always the CaptchaLa endpoints, never read from config.
    public String apiBase() { return API_BASE; }
    public String scriptUrl() { return SCRIPT_URL; }
    public String cssUrl() { return CSS_URL; }
    public String product() { return get(PRODUCT, DEFAULT_PRODUCT); }
    public String action() { return get(ACTION, defaultAction); }
    public String language() { return get(LANGUAGE, ""); }
    public boolean failClosed() { return Boolean.parseBoolean(get(FAIL_CLOSED, "true")); }
    public boolean useServerToken() { return Boolean.parseBoolean(get(USE_SERVER_TOKEN, "true")); }
    public boolean isConfigured() { return !appKey().isBlank() && !appSecret().isBlank(); }
}
