<%-- 
    Document   : boats
    Created on : Nov 22, 2026, 11:08:17 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>My boats · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 fw-bold mb-0">My boats</h1>
      <a class="rg-link small" href="${pageContext.request.contextPath}/agent/dashboard.jsp">&larr; Dashboard</a>
    </div>

    <div class="bento-card">
      <div class="text-center py-5">
        <i class="bi bi-ship display-4 text-muted"></i>
        <p class="mt-3 mb-1 fw-semibold">No boats registered yet</p>
        <p class="text-muted small mb-0">The boat registration form is added in the next module.</p>
      </div>
    </div>
  </main>
</body>
</html>
