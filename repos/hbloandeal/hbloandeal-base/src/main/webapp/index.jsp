<%@ page import="cn.caijiajia.begonia.swagger.WebAppConfig" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    response.sendRedirect(WebAppConfig.NOT_PROD ? "swagger-ui.html" : "home");
%>