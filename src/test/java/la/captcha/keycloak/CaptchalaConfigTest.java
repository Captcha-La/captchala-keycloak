package la.captcha.keycloak;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CaptchalaConfigTest {

    @Test
    void appliesDefaultsWhenUnset() {
        CaptchalaConfig c = new CaptchalaConfig(new HashMap<>(), "login");
        assertEquals("https://apiv1.captcha.la", c.apiBase());
        assertEquals("https://api.captcha.la/sdk/jslib/captchala.js", c.scriptUrl());
        assertEquals("https://api.captcha.la/sdk/jslib/captchala.css", c.cssUrl());
        assertEquals("float", c.product());
        assertEquals("login", c.action());
        assertTrue(c.failClosed());
        assertTrue(c.useServerToken());
        assertFalse(c.isConfigured());
    }

    @Test
    void readsOverrides() {
        Map<String,String> m = new HashMap<>();
        m.put(CaptchalaConfig.APP_KEY, "app_abc");
        m.put(CaptchalaConfig.APP_SECRET, "secret_xyz");
        m.put(CaptchalaConfig.PRODUCT, "popup");
        m.put(CaptchalaConfig.FAIL_CLOSED, "false");
        m.put(CaptchalaConfig.USE_SERVER_TOKEN, "false");
        CaptchalaConfig c = new CaptchalaConfig(m, "login");
        assertEquals("app_abc", c.appKey());
        assertEquals("secret_xyz", c.appSecret());
        assertEquals("popup", c.product());
        assertFalse(c.failClosed());
        assertFalse(c.useServerToken());
        assertTrue(c.isConfigured());
    }

    @Test
    void infraUrlsAreFixedAndNotConfigurable() {
        // api.base / script.url / css.url are fixed CaptchaLa endpoints, never read from config.
        Map<String,String> m = new HashMap<>();
        m.put("api.base", "https://evil.example.com");
        m.put("script.url", "https://evil.example.com/x.js");
        CaptchalaConfig c = new CaptchalaConfig(m, "login");
        assertEquals("https://apiv1.captcha.la", c.apiBase());
        assertEquals("https://api.captcha.la/sdk/jslib/captchala.js", c.scriptUrl());
        assertEquals("https://api.captcha.la/sdk/jslib/captchala.css", c.cssUrl());
    }

    @Test
    void nullConfigMapIsSafe() {
        CaptchalaConfig c = new CaptchalaConfig(null, "register");
        assertEquals("register", c.action());
        assertFalse(c.isConfigured());
    }
}
