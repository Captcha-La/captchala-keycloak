<#--
  CaptchaLa widget markup, shared by login.ftl, register.ftl and
  login-reset-password.ftl. Rendered inside the protected <form> as its own
  form group, above the submit buttons. Attributes are set by the Captchala
  authenticators; when they are absent (e.g. the execution is not
  configured) nothing is emitted.
  Values rely on the HTML auto-escaping Keycloak enables for templates.
-->
<#-- column=true wraps the widget in kcInputWrapperClass, matching forms whose
     fields sit in grid columns (register, reset); login.ftl passes false. -->
<#macro widget column=true>
<#if captchalaEnabled?? && captchalaEnabled>
  <#-- Blank language follows the page's Keycloak locale (when internationalization is on). -->
  <#local lang = captchalaLang!"">
  <#if !lang?has_content && locale??><#local lang = (locale.currentLanguageTag)!""></#if>
  <div class="${properties.kcFormGroupClass!}">
    <div class="<#if column>${properties.kcInputWrapperClass!}</#if>">
      <div id="captchala-widget" data-captchala
           data-app-key="${captchalaAppKey!}"
           data-server-token="${captchalaServerToken!}"
           data-action="${captchalaAction!}"
           data-product="${captchalaProduct!}"<#if lang?has_content>
           data-lang="${lang}"</#if>></div>
    </div>
  </div>
  <input type="hidden" id="captchala_token" name="captchala_token" value=""/>
  <script src="${captchalaScriptUrl}" defer></script>
  <script src="${url.resourcesPath}/js/captchala-keycloak.js" defer></script>
</#if>
</#macro>
