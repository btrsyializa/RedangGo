<%-- 
    Document   : dashboard
    Created on : Nov 22, 2026, 11:08:48 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>My trips · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4">
    <h1 class="h3 fw-bold mb-1">Hello, ${rgUser.fullName}</h1>
    <p class="text-muted mb-4">Where would you like to go next?</p>

    <div class="row g-3">
      <div class="col-md-6">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-search"></i> Find a day trip</h2>
          <p class="text-muted small">Search Merang and Shahbandar departures.</p>
          <button class="btn btn-outline-secondary btn-sm" disabled>Coming soon</button>
        </div>
      </div>
      <div class="col-md-6">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-bookmark-check"></i> My bookings</h2>
          <p class="text-muted small">View upcoming and past bookings.</p>
          <button class="btn btn-outline-secondary btn-sm" disabled>Coming soon</button>
        </div>
      </div>
    </div>
  </main>
</body>
</html>