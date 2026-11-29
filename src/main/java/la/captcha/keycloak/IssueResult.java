package la.captcha.keycloak;

/** Outcome of minting a one-time server_token. */
public class IssueResult {
    public boolean ok;
    public String serverToken = "";
    public int expiresIn;
    public String error = "";

    public static IssueResult fail(String error) {
        IssueResult r = new IssueResult();
        r.ok = false;
        r.error = error;
        return r;
    }
}
