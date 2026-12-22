<%-- 
    Document   : index
    Created on : Nov 22, 2026, 10:59:51?PM
    Author     : batrisyia aliza
--%>

<%@ page language="java" %>
<%-- Entry point: send every visitor to the login page. --%>
<% response.sendRedirect(request.getContextPath() + "/login"); %>
