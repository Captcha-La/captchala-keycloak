package la.captcha.keycloak;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CaptchaFormDecoratorTest {

    @Test
    void buildsAttributesAndNeverLeaksSecret() {
        Map<String,String> m = new HashMap<>();
        m.put(CaptchalaConfig.APP_KEY, "app_k");
        m.put(CaptchalaConfig.APP_SECRET, "sec_should_not_leak");
        CaptchalaConfig cfg = new CaptchalaConfig(m, "login");

        Map<String,Object> a = CaptchaFormDecorator.attributes(cfg, "sct_99");

        assertEquals(Boolean.TRUE, a.get("captchalaEnabled"));
        assertEquals("app_k", a.get("captchalaAppKey"));
        assertEquals("sct_99", a.get("captchalaServerToken"));
        assertEquals("float", a.get("captchalaProduct"));
        assertEquals("login", a.get("captchalaAction"));
        assertEquals("https://apiv1.captcha.la", a.get("captchalaApiServer"));
        assertEquals("https://api.captcha.la/sdk/jslib/captchala.js", a.get("captchalaScriptUrl"));
        assertEquals("https://api.captcha.la/sdk/jslib/captchala.css", a.get("captchalaCssUrl"));
        assertEquals("", a.get("captchalaLang"));
        assertFalse(a.values().contains("sec_should_not_leak"));
    }

    @Test
    void nullServerTokenBecomesEmptyString() {
        CaptchalaConfig cfg = new CaptchalaConfig(new HashMap<>(), "login");
        Map<String,Object> a = CaptchaFormDecorator.attributes(cfg, null);
        assertEquals("", a.get("captchalaServerToken"));
    }
}
