package la.captcha.keycloak.reset;

import org.junit.jupiter.api.Test;
import org.keycloak.authentication.AuthenticatorFactory;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaResetCredentialFormFactoryTest {

    @Test
    void exposesIdAndConfig() {
        AuthenticatorFactory f = new CaptchalaResetCredentialFormFactory();
        assertEquals("captchala-reset-credential", f.getId());
        assertNotNull(f.getDisplayType());
        assertTrue(f.isConfigurable());
        assertEquals(7, f.getConfigProperties().size());
        assertSame(f.create(null), f.create(null));
    }
}
