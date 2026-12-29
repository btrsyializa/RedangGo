<%-- 
    Document   : dashboard
    Created on : Nov 22, 2026, 11:07:17 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="status" value="${sessionScope.subscriptionStatus}"/>
<c:set var="isActive" value="${status == 'Active'}"/>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Operator dashboard · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
      <h1 class="h3 fw-bold mb-0">Operator dashboard</h1>
      <a href="${pageContext.request.contextPath}/agent/subscription.jsp"
         class="badge rounded-pill px-3 py-2 text-decoration-none
                ${isActive ? 'text-bg-success' : 'text-bg-warning'}">
        Subscription: ${status}
      </a>
    </div>

    <c:if test="${not isActive}">
      <div class="alert-rg alert-rg-info mb-4">
        <i class="bi bi-info-circle-fill"></i>
        <span>Your account is awaiting approval. Boat and package management stay locked until your subscription is Active.</span>
      </div>
    </c:if>

    <div class="row g-3">
      <%-- Company profile: placeholder for the next module --%>
      <div class="col-md-4">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-building"></i> Company profile</h2>
          <p class="text-muted small">Edit your company details and logo.</p>
          <c:choose>
            <c:when test="${isActive}">
              <button class="btn btn-outline-secondary btn-sm" disabled>Coming soon</button>
            </c:when>
            <c:otherwise>
              <button class="btn btn-secondary btn-sm" disabled><i class="bi bi-lock"></i> Locked</button>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <%-- Boats: the real gated page --%>
      <div class="col-md-4">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-ship"></i> Boats</h2>
          <p class="text-muted small">Register vessels and set capacity.</p>
          <c:choose>
            <c:when test="${isActive}">
              <a href="${pageContext.request.contextPath}/agent/boats" class="btn btn-rg btn-sm">View boats</a>
            </c:when>
            <c:otherwise>
              <button class="btn btn-secondary btn-sm" disabled><i class="bi bi-lock"></i> Locked</button>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <%-- Staff and drivers: UC-002 --%>
      <div class="col-md-4">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-people"></i> Staff and drivers</h2>
          <p class="text-muted small">Add, update and deactivate staff and driver accounts.</p>
          <c:choose>
            <c:when test="${isActive}">
              <a href="${pageContext.request.contextPath}/agent/staff" class="btn btn-rg btn-sm">Manage staff</a>
            </c:when>
            <c:otherwise>
              <button class="btn btn-secondary btn-sm" disabled><i class="bi bi-lock"></i> Locked</button>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <%-- Packages: placeholder for a later module --%>
      <div class="col-md-4">
        <div class="bento-card h-100">
          <h2 class="h6 fw-semibold mb-2"><i class="bi bi-ticket-perforated"></i> Packages</h2>
          <p class="text-muted small">Publish day-trip packages and schedules.</p>
          <c:choose>
            <c:when test="${isActive}">
              <button class="btn btn-outline-secondary btn-sm" disabled>Coming soon</button>
            </c:when>
            <c:otherwise>
              <button class="btn btn-secondary btn-sm" disabled><i class="bi bi-lock"></i> Locked</button>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
  </main>
</body>
</html>
