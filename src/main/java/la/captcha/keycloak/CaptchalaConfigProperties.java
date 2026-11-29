package la.captcha.keycloak;

import org.keycloak.provider.ProviderConfigProperty;

import java.util.ArrayList;
import java.util.List;

import static org.keycloak.provider.ProviderConfigProperty.BOOLEAN_TYPE;
import static org.keycloak.provider.ProviderConfigProperty.LIST_TYPE;
import static org.keycloak.provider.ProviderConfigProperty.STRING_TYPE;

/** Builds the per-execution configuration schema shown in the Keycloak admin console. */
public final class CaptchalaConfigProperties {

    private CaptchalaConfigProperties() {}

    public static List<ProviderConfigProperty> build(String defaultAction) {
        List<ProviderConfigProperty> list = new ArrayList<>();
        list.add(prop(CaptchalaConfig.APP_KEY, "App Key", "Public Captchala app key.", STRING_TYPE, ""));

        ProviderConfigProperty secret = prop(CaptchalaConfig.APP_SECRET, "App Secret",
                "Private Captchala app secret. Stored masked.", ProviderConfigProperty.PASSWORD, "");
        list.add(secret);

        ProviderConfigProperty product = prop(CaptchalaConfig.PRODUCT, "Render mode",
                "Widget render mode: float (floating panel), popup (modal), embed (inline) or bind (runs on the submit button).", LIST_TYPE, CaptchalaConfig.DEFAULT_PRODUCT);
        product.setOptions(List.of("float", "popup", "embed", "bind"));
        list.add(product);

        list.add(prop(CaptchalaConfig.ACTION, "Action name",
                "Business action label sent to Captchala.", STRING_TYPE, defaultAction));
        list.add(prop(CaptchalaConfig.LANGUAGE, "Language",
                "Widget language code; blank uses the realm locale.", STRING_TYPE, ""));
        list.add(prop(CaptchalaConfig.FAIL_CLOSED, "Fail closed",
                "Deny if the Captchala API is unreachable.", BOOLEAN_TYPE, "true"));
        list.add(prop(CaptchalaConfig.USE_SERVER_TOKEN, "Use server token",
                "Mint a one-time server token at render.", BOOLEAN_TYPE, "true"));
        return list;
    }

    private static ProviderConfigProperty prop(String name, String label, String help, String type, String def) {
        ProviderConfigProperty p = new ProviderConfigProperty();
        p.setName(name);
        p.setLabel(label);
        p.setHelpText(help);
        p.setType(type);
        p.setDefaultValue(def);
        return p;
    }
}
