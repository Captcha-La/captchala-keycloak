package la.captcha.keycloak;

import org.junit.jupiter.api.Test;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaConfigPropertiesTest {

    @Test
    void buildsAllPropertiesWithSecretMaskedAndProductOptions() {
        List<ProviderConfigProperty> props = CaptchalaConfigProperties.build("login");
        Map<String, ProviderConfigProperty> byName = props.stream()
                .collect(Collectors.toMap(ProviderConfigProperty::getName, p -> p));

        assertEquals(7, props.size());
        assertTrue(byName.containsKey(CaptchalaConfig.APP_KEY));
        assertEquals(ProviderConfigProperty.PASSWORD, byName.get(CaptchalaConfig.APP_SECRET).getType());
        assertEquals(ProviderConfigProperty.LIST_TYPE, byName.get(CaptchalaConfig.PRODUCT).getType());
        assertTrue(byName.get(CaptchalaConfig.PRODUCT).getOptions().containsAll(List.of("float", "popup", "embed", "bind")));
        assertEquals("login", (String) byName.get(CaptchalaConfig.ACTION).getDefaultValue());
        assertEquals("true", (String) byName.get(CaptchalaConfig.FAIL_CLOSED).getDefaultValue());
    }

    @Test
    void defaultActionIsParameterized() {
        List<ProviderConfigProperty> props = CaptchalaConfigProperties.build("register");
        String def = (String) props.stream().filter(p -> p.getName().equals(CaptchalaConfig.ACTION))
                .findFirst().orElseThrow().getDefaultValue();
        assertEquals("register", def);
    }
}
