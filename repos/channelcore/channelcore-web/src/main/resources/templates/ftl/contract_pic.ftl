<#include "layout.ftl">

<head>
  <style>
    body {
      font-family: Arial, sans-serif;
    }
    img {
      max-width: 100%;
      height: auto;
      margin-bottom: 20px;
    }
  </style>
</head>

<body>
  <#if base64Images?has_content>
    <#list base64Images as image>
      <img src="data:image/png;base64,${image}" alt="Base64 Image">
    </#list>
  <#else>
    <p>404</p>
  </#if>
</body>

<@page />
