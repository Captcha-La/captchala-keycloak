package la.captcha.keycloak.login;

import jakarta.ws.rs.core.MultivaluedHashMap;
import la.captcha.keycloak.CaptchalaConfig;
import org.junit.jupiter.api.Test;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.http.HttpRequest;
import org.keycloak.models.AuthenticatorConfigModel;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaUsernamePasswordFormTest {

    /** Records what the authenticator does with the session's LoginFormsProvider. */
    static final class Recorder {
        final Map<String, Object> attributes = new HashMap<>();
        final List<String> errors = new ArrayList<>();
        boolean failureChallenge;
    }

    private static AuthenticationFlowContext context(Map<String, String> cfg, Recorder rec) {
        AuthenticatorConfigModel model = new AuthenticatorConfigModel();
        model.setConfig(cfg);
        LoginFormsProvider form = (LoginFormsProvider) Proxy.newProxyInstance(
                LoginFormsProvider.class.getClassLoader(), new Class<?>[]{LoginFormsProvider.class},
                (proxy, m, args) -> {
                    switch (m.getName()) {
                        case "setAttribute": rec.attributes.put((String) args[0], args[1]); return proxy;
                        case "setError": rec.errors.add((String) args[0]); return proxy;
                        default:
                            return m.getReturnType().isInstance(proxy) ? proxy : null;
                    }
                });
        HttpRequest req = (HttpRequest) Proxy.newProxyInstance(
                HttpRequest.class.getClassLoader(), new Class<?>[]{HttpRequest.class},
                (proxy, m, args) -> "getDecodedFormParameters".equals(m.getName()) ? new MultivaluedHashMap<String, String>() : null);
        return (AuthenticationFlowContext) Proxy.newProxyInstance(
                AuthenticationFlowContext.class.getClassLoader(), new Class<?>[]{AuthenticationFlowContext.class},
                (proxy, m, args) -> {
                    switch (m.getName()) {
                        case "getAuthenticatorConfig": return model;
                        case "getHttpRequest": return req;
                        case "form": return form;
                        case "failureChallenge": rec.failureChallenge = true; return null;
                        default: return null;
                    }
                });
    }

    @Test
    void missingTokenIsRefusedAndTheRerenderedFormCarriesTheWidget() {
        Map<String, String> cfg = new HashMap<>();
        cfg.put(CaptchalaConfig.APP_KEY, "app_k");
        cfg.put(CaptchalaConfig.APP_SECRET, "sec");
        cfg.put(CaptchalaConfig.USE_SERVER_TOKEN, "false"); // no network in unit tests
        Recorder rec = new Recorder();

        new CaptchalaUsernamePasswordForm().action(context(cfg, rec));

        assertTrue(rec.failureChallenge);
        assertEquals(List.of("captchaFailed"), rec.errors);
        // Attributes are set on context.form() itself, which is the provider
        // UsernamePasswordForm renders from on the first page as well.
        assertEquals(Boolean.TRUE, rec.attributes.get("captchalaEnabled"));
        assertEquals("app_k", rec.attributes.get("captchalaAppKey"));
        assertEquals("https://cdn.captcha-cdn.net/captchala-loader.js", rec.attributes.get("captchalaScriptUrl"));
        assertFalse(rec.attributes.containsValue("sec"));
    }
}
