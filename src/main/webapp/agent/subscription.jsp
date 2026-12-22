<%-- 
    Document   : subscription
    Created on : Nov 22, 2026, 11:08:04 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="status" value="${sessionScope.subscriptionStatus}"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Subscription · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4" style="max-width: 760px;">
    <div class="bento-card">
      <div class="rg-kicker mb-2"><i class="bi bi-patch-check"></i> Subscription</div>
      <h1 class="h4 fw-bold mb-3">Your verification status</h1>

      <c:choose>
        <c:when test="${status == 'Active'}">
          <p class="mb-2"><i class="bi bi-check-circle-fill text-success"></i>
            <strong>Active.</strong> Your company is verified. Boats and packages are unlocked.</p>
        </c:when>
        <c:when test="${status == 'Pending Verification'}">
          <p class="mb-2"><i class="bi bi-hourglass-split text-warning"></i>
            <strong>Pending verification.</strong> The RedangGo team is reviewing your application.</p>
          <p class="text-muted small mb-0">You will be able to manage boats once it is approved.</p>
        </c:when>
        <c:when test="${status == 'Expired'}">
          <p class="mb-2"><i class="bi bi-calendar-x text-warning"></i>
            <strong>Expired.</strong> Your subscription has ended.</p>
          <p class="text-muted small mb-0">Renew to restore access to boats and packages.</p>
        </c:when>
        <c:when test="${status == 'Rejected'}">
          <p class="mb-2"><i class="bi bi-x-octagon-fill text-danger"></i>
            <strong>Rejected.</strong> Your application was not approved.</p>
          <p class="text-muted small mb-0">Contact RedangGo support for details.</p>
        </c:when>
        <c:otherwise>
          <p class="mb-0">We could not determine your subscription status. Please sign in again.</p>
        </c:otherwise>
      </c:choose>

      <hr class="my-4">

      <a class="rg-link" href="${pageContext.request.contextPath}/agent/dashboard.jsp">&larr; Back to dashboard</a>
    </div>
  </main>
</body>
</html>