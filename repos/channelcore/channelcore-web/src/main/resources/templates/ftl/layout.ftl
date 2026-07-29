<#import "rsrc.ftl" as rsrc />

<#macro title></#macro>

<#macro css></#macro>

<#macro content></#macro>

<#macro js></#macro>

<#macro page>
<html>
<head>
  <title><@title /></title>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1, user-scalable=no">
  <meta http-equiv="x-ua-compatible" content="IE=edge,chrome=1" />
  <meta name="format-detection" content="telephone=no" />
  <meta name="apple-mobile-web-app-capable" content="yes">
  <meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">

  <@css />

</head>
<body>

  <@content />
  <@js />

</body>
</html>
</#macro>
