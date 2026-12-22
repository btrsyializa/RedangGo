<%-- 
    Document   : dashboard
    Created on : Nov 22, 2026, 11:02:37 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Web Master · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4">
    <h1 class="h3 fw-bold mb-4">Web Master dashboard</h1>

    <div class="row g-3">
      <div class="col-md-4">
        <div class="bento-card h-100">
          <div class="rg-kicker mb-2"><i class="bi bi-hourglass-split"></i> Pending</div>
          <p class="display-6 fw-bold mb-0">—</p>
          <p class="text-muted mb-0">Agents awaiting verification</p>
        </div>
      </div>
      <div class="col-md-4">
        <div class="bento-card h-100">
          <div class="rg-kicker mb-2"><i class="bi bi-buildings"></i> Operators</div>
          <p class="display-6 fw-bold mb-0">—</p>
          <p class="text-muted mb-0">Active tour agents</p>
        </div>
      </div>
      <div class="col-md-4">
        <div class="bento-card h-100">
          <div class="rg-kicker mb-2"><i class="bi bi-people"></i> Customers</div>
          <p class="display-6 fw-bold mb-0">—</p>
          <p class="text-muted mb-0">Registered tourists</p>
        </div>
      </div>
    </div>

    <p class="small text-muted mt-4">Live counts are added in the approvals module.</p>
  </main>
</body>
</html>