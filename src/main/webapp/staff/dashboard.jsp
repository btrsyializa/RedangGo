<%-- 
    Document   : dashboard
    Created on : Dec 22, 2026, 12:30:29 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Staff dashboard · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>
  <main class="container-xxl py-4">
    <h1 class="h3 fw-bold mb-3">Staff dashboard</h1>
    <div class="row g-3">
      <div class="col-md-4">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-ship"></i> Boat inventory</h2>
          <p class="text-muted small">Register boats and set the seats for sale.</p>
          <a href="${pageContext.request.contextPath}/staff/boats" class="btn btn-rg btn-sm">Manage boats</a>
        </div>
      </div>
    </div>
  </main>
</body>
</html>
