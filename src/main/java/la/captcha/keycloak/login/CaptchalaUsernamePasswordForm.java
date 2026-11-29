package la.captcha.keycloak.login;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import la.captcha.keycloak.CaptchaFormDecorator;
import la.captcha.keycloak.CaptchalaClient;
import la.captcha.keycloak.CaptchalaConfig;
import la.captcha.keycloak.IssueResult;
import la.captcha.keycloak.ValidateResult;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordForm;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.AuthenticatorConfigModel;

/**
 * Username/password login that also requires a solved Captchala challenge.
 * Singleton-safe: per-request render data is carried in a ThreadLocal so the
 * overridden {@link #createLoginForm} can decorate every render path (initial
 * load and wrong-password re-render) without mutable instance state.
 */
public class CaptchalaUsernamePasswordForm extends UsernamePasswordForm {

    static final String TOKEN_FIELD = "captchala_token";
    static final String DEFAULT_ACTION = "login";

    private static final ThreadLocal<RenderData> RENDER = new ThreadLocal<>();

    private static final class RenderData {
        CaptchalaConfig cfg;
        String serverToken = "";
    }

    @Override
    public void authenticate(AuthenticationFlowContext context) {
        prepare(context);
        try {
            super.authenticate(context);
        } finally {
            RENDER.remove();
        }
    }

    @Override
    public void action(AuthenticationFlowContext context) {
        CaptchalaConfig cfg = config(context);
        if (cfg.isConfigured()) {
            MultivaluedMap<String, String> form = context.getHttpRequest().getDecodedFormParameters();
            ValidateResult r = new CaptchalaClient(cfg.apiBase(), cfg.appKey(), cfg.appSecret())
                    .validate(form.getFirst(TOKEN_FIELD), clientIp(context));
            if (!accept(r, cfg)) {
                prepare(context);
                try {
                    Response challenge = context.form()
                            .setError("captchaFailed")
                            .createLoginUsernamePassword();
                    context.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challenge);
                } finally {
                    RENDER.remove();
                }
                return;
            }
        }
        prepare(context);
        try {
            super.action(context);
        } finally {
            RENDER.remove();
        }
    }

    @Override
    protected Response createLoginForm(LoginFormsProvider form) {
        RenderData rd = RENDER.get();
        if (rd != null && rd.cfg.isConfigured()) {
            CaptchaFormDecorator.attributes(rd.cfg, rd.serverToken).forEach(form::setAttribute);
        }
        return super.createLoginForm(form);
    }

    private void prepare(AuthenticationFlowContext context) {
        CaptchalaConfig cfg = config(context);
        RenderData rd = new RenderData();
        rd.cfg = cfg;
        if (cfg.isConfigured() && cfg.useServerToken()) {
            IssueResult ir = new CaptchalaClient(cfg.apiBase(), cfg.appKey(), cfg.appSecret())
                    .issueServerToken(cfg.action(), 300, clientIp(context));
            rd.serverToken = ir.ok ? ir.serverToken : "";
        }
        RENDER.set(rd);
        // UsernamePasswordForm renders the first page via
        // context.form().createLoginUsernamePassword(), which bypasses
        // createLoginForm(). Put the widget attributes on the session's
        // LoginFormsProvider directly so every render path carries them.
        if (cfg.isConfigured()) {
            LoginFormsProvider form = context.form();
            CaptchaFormDecorator.attributes(cfg, rd.serverToken).forEach(form::setAttribute);
        }
    }

    private static boolean accept(ValidateResult r, CaptchalaConfig cfg) {
        return r.wasAbleToVerify ? r.valid : !cfg.failClosed();
    }

    private static CaptchalaConfig config(AuthenticationFlowContext context) {
        AuthenticatorConfigModel m = context.getAuthenticatorConfig();
        return new CaptchalaConfig(m == null ? null : m.getConfig(), DEFAULT_ACTION);
    }

    private static String clientIp(AuthenticationFlowContext context) {
        return context.getConnection() == null ? "" : context.getConnection().getRemoteAddr();
    }
}
