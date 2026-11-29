package la.captcha.keycloak;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/** Guards the login theme against regressions that only show up at render time in Keycloak. */
class ThemeTemplatesTest {

    private static String read(String path) throws IOException {
        try (InputStream in = ThemeTemplatesTest.class.getResourceAsStream("/theme/captchala/login/" + path)) {
            assertNotNull(in, path);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void templatesUseTheSharedWidgetAndNoLegacyEscaping() throws IOException {
        for (String t : new String[]{"login.ftl", "register.ftl", "login-reset-password.ftl", "captchala.ftl"}) {
            String s = read(t);
            // Keycloak renders with HTML auto-escaping; ?html is a parse error there.
            assertFalse(s.contains("?html"), t + " uses ?html");
            if (!t.equals("captchala.ftl")) {
                assertTrue(s.contains("<#import \"captchala.ftl\" as captchala>"), t);
                assertTrue(s.contains("<@captchala.widget"), t);
            }
        }
        String w = read("captchala.ftl");
        assertTrue(w.contains("id=\"captchala-widget\""));
        assertTrue(w.contains("name=\"captchala_token\""));
        assertTrue(w.contains("js/captchala-keycloak.js"));
    }

    @Test
    void bootstrapUsesTheLoaderAndMountsTheWidget() throws IOException {
        String js = read("resources/js/captchala-keycloak.js");
        assertTrue(js.contains("window.loadCaptchala"));
        assertTrue(js.contains(".appendTo("));
        assertTrue(js.contains(".bindTo("));
        assertTrue(js.contains("data-captchala-submitter"));
    }

    @Test
    void englishMessagesDefineTheErrorKeys() throws IOException {
        Properties p = new Properties();
        p.load(new java.io.StringReader(read("messages/messages_en.properties")));
        assertFalse(p.getProperty("captchaFailed", "").isBlank());
        assertFalse(p.getProperty("captchaNotConfigured", "").isBlank());
    }
}
