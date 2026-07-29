<#include "./layout.ftl">

<#macro title>${pageTitle}</#macro>

<#macro content>
  <div class="container">
    <div>${contractContent}</div>
  </div>
</#macro>

<@page />

