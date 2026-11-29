package la.captcha.keycloak.reset;

import jakarta.ws.rs.core.MultivaluedMap;
import la.captcha.keycloak.CaptchaFormDecorator;
import la.captcha.keycloak.CaptchalaClient;
import la.captcha.keycloak.CaptchalaConfig;
import la.captcha.keycloak.IssueResult;
import la.captcha.keycloak.ValidateResult;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.authenticators.resetcred.ResetCredentialChooseUser;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.AuthenticatorConfigModel;

/** "Choose user" reset-password step that also requires a solved Captchala challenge. */
public class CaptchalaResetCredentialForm extends ResetCredentialChooseUser {

    static final String TOKEN_FIELD = "captchala_token";
    static final String DEFAULT_ACTION = "reset";

    @Override
    public void authenticate(AuthenticationFlowContext context) {
        CaptchalaConfig cfg = config(context);
        if (!cfg.isConfigured()) {
            super.authenticate(context);
            return;
        }
        LoginFormsProvider form = context.form();
        decorate(form, cfg, mintToken(cfg, context));
        context.challenge(form.createPasswordReset());
    }

    @Override
    public void action(AuthenticationFlowContext context) {
        CaptchalaConfig cfg = config(context);
        if (cfg.isConfigured()) {
            MultivaluedMap<String, String> form = context.getHttpRequest().getDecodedFormParameters();
            ValidateResult r = new CaptchalaClient(cfg.apiBase(), cfg.appKey(), cfg.appSecret())
                    .validate(form.getFirst(TOKEN_FIELD), clientIp(context));
            boolean ok = r.wasAbleToVerify ? r.valid : !cfg.failClosed();
            if (!ok) {
                LoginFormsProvider lf = context.form().setError("captchaFailed");
                decorate(lf, cfg, mintToken(cfg, context));
                context.challenge(lf.createPasswordReset());
                return;
            }
        }
        super.action(context);
    }

    private static void decorate(LoginFormsProvider form, CaptchalaConfig cfg, String serverToken) {
        CaptchaFormDecorator.attributes(cfg, serverToken).forEach(form::setAttribute);
    }

    private static String mintToken(CaptchalaConfig cfg, AuthenticationFlowContext context) {
        if (!cfg.useServerToken()) return "";
        IssueResult ir = new CaptchalaClient(cfg.apiBase(), cfg.appKey(), cfg.appSecret())
                .issueServerToken(cfg.action(), 300, clientIp(context));
        return ir.ok ? ir.serverToken : "";
    }

    private static CaptchalaConfig config(AuthenticationFlowContext context) {
        AuthenticatorConfigModel m = context.getAuthenticatorConfig();
        return new CaptchalaConfig(m == null ? null : m.getConfig(), DEFAULT_ACTION);
    }

    private static String clientIp(AuthenticationFlowContext context) {
        return context.getConnection() == null ? "" : context.getConnection().getRemoteAddr();
    }
}
