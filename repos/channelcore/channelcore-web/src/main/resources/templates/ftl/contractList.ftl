<#--<#include "./layout.ftl">-->
<#include "layout.ftl">
<#import "rsrc.ftl" as rsrc />

<#macro title>${pageTitle}</#macro>

<#macro css>
  <@rsrc.css "/vendor/contract-31c7e7456b.css" />
  <@rsrc.css "/list-4c53f.css" />
</#macro>

<#macro content>
<div class="container">
  <#list contractList as contract>
      <div data-href="${contract.contractUrl}" class="link<#if contract?is_last> last</#if>">${contract.contractName}</div>
  </#list>
</div>
</#macro>
<#macro js>
    <@rsrc.js "list-d8c1f.js" />
</#macro>

<@page />
