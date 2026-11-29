/*
 * CaptchaLa widget bootstrap for the Keycloak "captchala" login theme.
 *
 * Reads the data-* attributes rendered by captchala.ftl, waits for the
 * CaptchaLa loader, and mounts the widget the same way the other CaptchaLa
 * plugins do:
 *
 *   bind          intercept the form's submit button, run the challenge,
 *                 then submit the form (relaying the button's name/value)
 *   popup / float / embed
 *                 render the visible widget inside the placeholder; the user
 *                 completes it, then clicks the submit button
 *
 * The resolved pass token is written to <input name="captchala_token"> and
 * verified server-side by the authenticator.
 */
(function () {
  "use strict";

  var ID = "captchala-widget";

  function findSubmit(form) {
    if (!form) { return null; }
    var sels = ["#kc-login", "input[type=submit]", "button[type=submit]", "button:not([type])"];
    for (var i = 0; i !== sels.length; i++) {
      var b = form.querySelector(sels[i]);
      if (b) { return b; }
    }
    return null;
  }

  function ready() {
    var el = document.getElementById(ID);
    if (!el) { return; }
    if (!window.loadCaptchala) { return setTimeout(ready, 50); }
    if (el.getAttribute("data-captchala-bound") === "1") { return; }
    el.setAttribute("data-captchala-bound", "1");

    window.loadCaptchala(function () {
      if (!window.Captchala || !window.Captchala.init) {
        console.error("[captchala] window.Captchala.init missing");
        return;
      }
      var product = el.getAttribute("data-product") || "float";
      var cfg = {
        appKey: el.getAttribute("data-app-key"),
        serverToken: el.getAttribute("data-server-token") || undefined,
        action: el.getAttribute("data-action"),
        product: product
      };
      var lang = el.getAttribute("data-lang");
      if (lang) { cfg.lang = lang; }

      var form = el.closest ? el.closest("form") : null;
      var boundBtn = null;
      var hidden = form ? form.querySelector('input[name="captchala_token"]') : null;
      if (!hidden && form) {
        hidden = document.createElement("input");
        hidden.type = "hidden";
        hidden.name = "captchala_token";
        form.appendChild(hidden);
      }

      var inst = window.Captchala.init(cfg).onSuccess(function (res) {
        if (hidden) { hidden.value = res ? (res.token || "") : ""; }
        el.dispatchEvent(new CustomEvent("captchala:success", { bubbles: true, detail: res }));
        if (form && product === "bind") {
          setTimeout(function () {
            if (form.dataset.captchalaSubmitted === "1") { return; }
            form.dataset.captchalaSubmitted = "1";
            // form.submit() does not send the clicked submit button; carry its
            // name/value (e.g. Keycloak's name="login") as a hidden field.
            var sb = boundBtn || findSubmit(form);
            if (sb && sb.name && !form.querySelector("input[data-captchala-submitter]")) {
              var hs = document.createElement("input");
              hs.type = "hidden";
              hs.name = sb.name;
              hs.value = sb.value || "";
              hs.setAttribute("data-captchala-submitter", "1");
              form.appendChild(hs);
            }
            try { HTMLFormElement.prototype.submit.call(form); }
            catch (e) { console.error("[captchala] auto-submit failed", e); }
          }, 120);
        }
      }).onError(function (err) {
        console.error("[captchala] challenge error", err);
        el.dispatchEvent(new CustomEvent("captchala:error", { bubbles: true, detail: err }));
      });

      if (product === "bind") {
        var btn = findSubmit(form);
        if (btn) { boundBtn = btn; inst.bindTo(btn); }
        else { inst.appendTo("#" + ID); }
      } else {
        inst.appendTo("#" + ID);
      }

      // Buttons inside the widget must never submit the Keycloak form.
      function neuter(node) {
        if (!node || !node.querySelectorAll) { return; }
        var bs = node.querySelectorAll("button:not([type])");
        for (var i = 0; i !== bs.length; i++) { bs[i].type = "button"; }
      }
      neuter(el);
      if (typeof MutationObserver !== "undefined") {
        try { new MutationObserver(function () { neuter(el); }).observe(el, { childList: true, subtree: true }); }
        catch (e) { /* ignore */ }
      }
    }, function (loaderErr) {
      console.error("[captchala] loader error", loaderErr);
    });
  }

  if (document.readyState === "loading") { document.addEventListener("DOMContentLoaded", ready); }
  else { ready(); }
})();
