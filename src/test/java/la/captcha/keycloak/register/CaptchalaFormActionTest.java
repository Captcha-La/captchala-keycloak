package la.captcha.keycloak.register;

import org.junit.jupiter.api.Test;
import org.keycloak.authentication.FormActionFactory;

import static org.junit.jupiter.api.Assertions.*;

class CaptchalaFormActionTest {

    @Test
    void exposesIdAndConfig() {
        FormActionFactory f = new CaptchalaFormAction();
        assertEquals("captchala-registration", f.getId());
        assertNotNull(f.getDisplayType());
        assertTrue(f.isConfigurable());
        assertEquals(7, f.getConfigProperties().size());
        assertNotNull(f.create(null));
    }
}
