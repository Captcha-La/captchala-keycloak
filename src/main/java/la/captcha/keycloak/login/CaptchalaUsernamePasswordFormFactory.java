package la.captcha.keycloak.login;

import la.captcha.keycloak.CaptchalaConfigProperties;
import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.List;

public class CaptchalaUsernamePasswordFormFactory implements AuthenticatorFactory {

    public static final String PROVIDER_ID = "captchala-username-password-form";
    private static final CaptchalaUsernamePasswordForm SINGLETON = new CaptchalaUsernamePasswordForm();

    private static final Requirement[] REQUIREMENT_CHOICES = { Requirement.REQUIRED };

    @Override public Authenticator create(KeycloakSession session) { return SINGLETON; }
    @Override public String getId() { return PROVIDER_ID; }
    @Override public String getDisplayType() { return "Captchala Username Password Form"; }
    @Override public String getReferenceCategory() { return "password"; }
    @Override public boolean isConfigurable() { return true; }
    @Override public Requirement[] getRequirementChoices() { return REQUIREMENT_CHOICES; }
    @Override public boolean isUserSetupAllowed() { return false; }
    @Override public String getHelpText() {
        return "Validates username + password and a Captchala challenge on the login form.";
    }
    @Override public List<ProviderConfigProperty> getConfigProperties() {
        return CaptchalaConfigProperties.build("login");
    }
    @Override public void init(Config.Scope config) {}
    @Override public void postInit(KeycloakSessionFactory factory) {}
    @Override public void close() {}
}
