package la.captcha.keycloak.register;

import jakarta.ws.rs.core.MultivaluedMap;
import la.captcha.keycloak.CaptchaFormDecorator;
import la.captcha.keycloak.CaptchalaClient;
import la.captcha.keycloak.CaptchalaConfig;
import la.captcha.keycloak.CaptchalaConfigProperties;
import la.captcha.keycloak.IssueResult;
import la.captcha.keycloak.ValidateResult;
import org.keycloak.Config;
import org.keycloak.authentication.FormAction;
import org.keycloak.authentication.FormActionFactory;
import org.keycloak.authentication.FormContext;
import org.keycloak.authentication.ValidationContext;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.AuthenticatorConfigModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.utils.FormMessage;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.ArrayList;
import java.util.List;

/** Adds a Captchala challenge to the self-registration form. Mirrors built-in RegistrationRecaptcha. */
public class CaptchalaFormAction implements FormAction, FormActionFactory {

    public static final String PROVIDER_ID = "captchala-registration";
    static final String TOKEN_FIELD = "captchala_token";
    static final String DEFAULT_ACTION = "register";

    private static final Requirement[] REQUIREMENT_CHOICES = { Requirement.REQUIRED, Requirement.DISABLED };

    // ---- FormAction ----
    @Override
    public void buildPage(FormContext context, LoginFormsProvider form) {
        CaptchalaConfig cfg = config(context.getAuthenticatorConfig());
        if (!cfg.isConfigured()) {
            form.addError(new FormMessage(null, "captchaNotConfigured"));
            return;
        }
        String serverToken = "";
        if (cfg.useServerToken()) {
            IssueResult ir = client(cfg).issueServerToken(cfg.action(), 300, clientIp(context));
            serverToken = ir.ok ? ir.serverToken : "";
        }
        CaptchaFormDecorator.attributes(cfg, serverToken).forEach(form::setAttribute);
    }

    @Override
    public void validate(ValidationContext context) {
        CaptchalaConfig cfg = config(context.getAuthenticatorConfig());
        if (!cfg.isConfigured()) {
            context.success();
            return;
        }
        MultivaluedMap<String, String> form = context.getHttpRequest().getDecodedFormParameters();
        ValidateResult r = client(cfg).validate(form.getFirst(TOKEN_FIELD), clientIp(context));
        boolean ok = r.wasAbleToVerify ? r.valid : !cfg.failClosed();
        if (ok) {
            context.success();
        } else {
            List<FormMessage> errors = new ArrayList<>();
            errors.add(new FormMessage(null, "captchaFailed"));
            context.error("captcha_failed");
            context.validationError(form, errors);
            context.excludeOtherErrors();
        }
    }

    @Override public void success(FormContext context) {}
    @Override public boolean requiresUser() { return false; }
    @Override public boolean configuredFor(KeycloakSession s, RealmModel r, UserModel u) { return true; }
    @Override public void setRequiredActions(KeycloakSession s, RealmModel r, UserModel u) {}

    // ---- FormActionFactory ----
    @Override public FormAction create(KeycloakSession session) { return this; }
    @Override public String getId() { return PROVIDER_ID; }
    @Override public String getDisplayType() { return "Captchala Registration"; }
    @Override public String getReferenceCategory() { return "captcha"; }
    @Override public boolean isConfigurable() { return true; }
    @Override public Requirement[] getRequirementChoices() { return REQUIREMENT_CHOICES; }
    @Override public boolean isUserSetupAllowed() { return false; }
    @Override public String getHelpText() { return "Adds a Captchala challenge to the registration form."; }
    @Override public List<ProviderConfigProperty> getConfigProperties() {
        return CaptchalaConfigProperties.build("register");
    }
    @Override public void init(Config.Scope config) {}
    @Override public void postInit(KeycloakSessionFactory factory) {}
    @Override public void close() {}

    // ---- helpers ----
    private static CaptchalaConfig config(AuthenticatorConfigModel m) {
        return new CaptchalaConfig(m == null ? null : m.getConfig(), DEFAULT_ACTION);
    }
    private static CaptchalaClient client(CaptchalaConfig cfg) {
        return new CaptchalaClient(cfg.apiBase(), cfg.appKey(), cfg.appSecret());
    }
    private static String clientIp(FormContext context) {
        return context.getConnection() == null ? "" : context.getConnection().getRemoteAddr();
    }
}
