package la.captcha.keycloak;

/** Outcome of validating a pass_token. wasAbleToVerify separates API reachability from token validity. */
public class ValidateResult {
    public boolean wasAbleToVerify;
    public boolean valid;
    public boolean degraded;
    public String challengeId = "";
    public String action = "";
    public String uid = "";
    public String error = "";

    public static ValidateResult unverifiable(String error) {
        ValidateResult r = new ValidateResult();
        r.wasAbleToVerify = false;
        r.valid = false;
        r.error = error;
        return r;
    }
}
