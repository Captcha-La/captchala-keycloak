package la.captcha.keycloak;

import java.util.HashMap;
import java.util.Map;

/** Builds the FreeMarker attribute map injected into login/register/reset forms. Never includes the secret. */
public final class CaptchaFormDecorator {

    private CaptchaFormDecorator() {}

    public static Map<String, Object> attributes(CaptchalaConfig cfg, String serverToken) {
        Map<String, Object> m = new HashMap<>();
        m.put("captchalaEnabled", cfg.isConfigured());
        m.put("captchalaAppKey", cfg.appKey());
        m.put("captchalaServerToken", serverToken == null ? "" : serverToken);
        m.put("captchalaProduct", cfg.product());
        m.put("captchalaAction", cfg.action());
        m.put("captchalaApiServer", cfg.apiBase());
        m.put("captchalaScriptUrl", cfg.scriptUrl());
        m.put("captchalaCssUrl", cfg.cssUrl());
        m.put("captchalaLang", cfg.language());
        return m;
    }
}
