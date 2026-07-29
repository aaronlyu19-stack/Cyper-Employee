<#include "./layout.ftl">

<#macro title>${pageTitle}</#macro>

<#macro content>
  <div class="container">
    <div>${contractText}</div>
    <div>您的账号ID：${userId}</div>
    <#if mobile??>
      <div>您的登录手机号：${mobile}</div>
    </#if>
  </div>
</#macro>

<@page />
