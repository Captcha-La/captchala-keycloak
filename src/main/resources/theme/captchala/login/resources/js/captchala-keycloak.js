(function () {
  "use strict";
  var cfg = window.captchalaKcConfig;
  if (!cfg || !cfg.appKey) return;

  function boot() {
    if (typeof window.Captchala === "undefined") { return setTimeout(boot, 50); }

    var tokenInput = document.getElementById("captchala_token");
    var form = tokenInput ? tokenInput.closest("form") : null;
    if (!form) return;

    var solved = false;
    var widget = window.Captchala.init({
      appKey: cfg.appKey,
      serverToken: cfg.serverToken || undefined,
      product: cfg.product || "float",
      action: cfg.action || "login",
      apiServer: cfg.apiServer || undefined,
      lang: cfg.lang || undefined
    });

    widget.onSuccess(function (r) {
      tokenInput.value = (r && r.token) ? r.token : "";
      solved = true;
      form.querySelectorAll('button[type="submit"], input[type="submit"]').forEach(function (b) { b.disabled = true; });
      form.submit();
    });
    widget.onError(function () { solved = false; });

    form.addEventListener("submit", function (e) {
      if (solved && tokenInput.value) return; // already solved -> allow submit
      e.preventDefault();
      if (typeof widget.showCaptcha === "function") { widget.showCaptcha(); }
    });
  }

  if (document.readyState !== "loading") { boot(); }
  else { document.addEventListener("DOMContentLoaded", boot); }
})();
