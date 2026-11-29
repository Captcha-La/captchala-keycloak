package la.captcha.keycloak.reset;

import la.captcha.keycloak.CaptchalaConfigProperties;
import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.List;

public class CaptchalaResetCredentialFormFactory implements AuthenticatorFactory {

    public static final String PROVIDER_ID = "captchala-reset-credential";
    private static final CaptchalaResetCredentialForm SINGLETON = new CaptchalaResetCredentialForm();

    private static final Requirement[] REQUIREMENT_CHOICES = { Requirement.REQUIRED };

    @Override public Authenticator create(KeycloakSession session) { return SINGLETON; }
    @Override public String getId() { return PROVIDER_ID; }
    @Override public String getDisplayType() { return "Captchala Reset Credential (choose user)"; }
    @Override public String getReferenceCategory() { return "captcha"; }
    @Override public boolean isConfigurable() { return true; }
    @Override public Requirement[] getRequirementChoices() { return REQUIREMENT_CHOICES; }
    @Override public boolean isUserSetupAllowed() { return false; }
    @Override public String getHelpText() {
        return "Choose-user reset step that also requires a Captchala challenge.";
    }
    @Override public List<ProviderConfigProperty> getConfigProperties() {
        return CaptchalaConfigProperties.build("reset");
    }
    @Override public void init(Config.Scope config) {}
    @Override public void postInit(KeycloakSessionFactory factory) {}
    @Override public void close() {}
}
