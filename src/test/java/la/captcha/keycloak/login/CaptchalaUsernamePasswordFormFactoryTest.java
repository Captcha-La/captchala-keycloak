package la.captcha.keycloak.login;

import org.junit.jupiter.api.Test;
import org.keycloak.authentication.AuthenticatorFactory;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaUsernamePasswordFormFactoryTest {

    @Test
    void exposesIdConfigAndSingleton() {
        AuthenticatorFactory f = new CaptchalaUsernamePasswordFormFactory();
        assertEquals("captchala-username-password-form", f.getId());
        assertNotNull(f.getDisplayType());
        assertTrue(f.isConfigurable());
        assertEquals(7, f.getConfigProperties().size());
        assertSame(f.create(null), f.create(null)); // singleton, no session needed
    }
}
