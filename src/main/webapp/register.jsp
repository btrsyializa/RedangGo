<%-- 
    Document   : register
    Created on : Dec 21, 2026, 3:58:32 PM
    Author     : batrisyia aliza
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Create account · RedangGo</title>

  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>

<body class="bento-body">
<main class="container-xxl py-4 py-lg-5">

  <header class="text-center mb-4 bento-brand">
    <h1 class="fw-bold mb-1"><i class="bi bi-water me-2"></i>RedangGo</h1>
    <p class="mb-0 text-muted">Pulau Redang day-trip bookings, all in one place</p>
  </header>

  <c:if test="${not empty fieldErrors.form}">
    <div class="alert-rg alert-rg-danger mx-auto mb-3" style="max-width: 720px;" role="alert">
      <i class="bi bi-exclamation-octagon-fill"></i>
      <span>${fieldErrors.form}</span>
    </div>
  </c:if>

  <section class="bento-card mx-auto" style="max-width: 720px;" aria-labelledby="registerTitle">
    <div class="rg-kicker mb-2"><i class="bi bi-person-plus"></i> New customer</div>
    <h2 id="registerTitle" class="h3 fw-bold mb-1">Create your account</h2>
    <p class="text-muted mb-4">Fields marked with * are required.</p>

    <form method="post" action="${pageContext.request.contextPath}/register" novalidate>

      <div class="mb-3">
        <label class="form-label fw-semibold" for="fullName">Full name *</label>
        <input type="text" class="form-control rg-input" id="fullName" name="fullName"
               maxlength="100" required value="${fn:escapeXml(param.fullName)}"
               aria-describedby="fullNameErr">
        <c:if test="${not empty fieldErrors.fullName}">
          <div id="fullNameErr" class="text-danger small mt-1">${fieldErrors.fullName}</div>
        </c:if>
      </div>

      <div class="mb-3">
        <label class="form-label fw-semibold" for="email">Email address *</label>
        <input type="email" class="form-control rg-input" id="email" name="email"
               maxlength="100" required autocomplete="email" value="${fn:escapeXml(param.email)}"
               aria-describedby="emailErr">
        <c:if test="${not empty fieldErrors.email}">
          <div id="emailErr" class="text-danger small mt-1">${fieldErrors.email}</div>
        </c:if>
      </div>

      <div class="mb-3">
        <label class="form-label fw-semibold" for="username">Username *</label>
        <input type="text" class="form-control rg-input" id="username" name="username"
               maxlength="50" required autocomplete="username" value="${fn:escapeXml(param.username)}"
               aria-describedby="usernameHelp usernameErr">
        <div id="usernameHelp" class="form-text">3 to 50 letters, numbers, dots or underscores.</div>
        <c:if test="${not empty fieldErrors.username}">
          <div id="usernameErr" class="text-danger small mt-1">${fieldErrors.username}</div>
        </c:if>
      </div>

      <div class="mb-3">
        <label class="form-label fw-semibold" for="phone">Phone number *</label>
        <input type="tel" class="form-control rg-input" id="phone" name="phone"
               maxlength="20" required autocomplete="tel" value="${fn:escapeXml(param.phone)}"
               aria-describedby="phoneErr">
        <c:if test="${not empty fieldErrors.phone}">
          <div id="phoneErr" class="text-danger small mt-1">${fieldErrors.phone}</div>
        </c:if>
      </div>

      <div class="mb-3">
        <label class="form-label fw-semibold" for="password">Password *</label>
        <input type="password" class="form-control rg-input" id="password" name="password"
               required autocomplete="new-password" aria-describedby="passwordHelp passwordErr">
        <div id="passwordHelp" class="form-text">At least 8 characters, with one letter and one number.</div>
        <c:if test="${not empty fieldErrors.password}">
          <div id="passwordErr" class="text-danger small mt-1">${fieldErrors.password}</div>
        </c:if>
      </div>

      <div class="mb-3">
        <label class="form-label fw-semibold" for="icPassportNo">IC or passport number *</label>
        <input type="text" class="form-control rg-input" id="icPassportNo" name="icPassportNo"
               maxlength="20" required value="${fn:escapeXml(param.icPassportNo)}"
               aria-describedby="icErr">
        <c:if test="${not empty fieldErrors.icPassportNo}">
          <div id="icErr" class="text-danger small mt-1">${fieldErrors.icPassportNo}</div>
        </c:if>
      </div>

      <fieldset class="mb-4">
        <legend class="h6 fw-bold">Emergency contact</legend>

        <div class="mb-3">
          <label class="form-label fw-semibold" for="emergencyName">Contact name *</label>
          <input type="text" class="form-control rg-input" id="emergencyName" name="emergencyName"
                 maxlength="100" required value="${fn:escapeXml(param.emergencyName)}"
                 aria-describedby="emergencyNameErr">
          <c:if test="${not empty fieldErrors.emergencyName}">
            <div id="emergencyNameErr" class="text-danger small mt-1">${fieldErrors.emergencyName}</div>
          </c:if>
        </div>

        <div class="mb-3">
          <label class="form-label fw-semibold" for="emergencyPhone">Contact phone number *</label>
          <input type="tel" class="form-control rg-input" id="emergencyPhone" name="emergencyPhone"
                 maxlength="20" required value="${fn:escapeXml(param.emergencyPhone)}"
                 aria-describedby="emergencyPhoneErr">
          <c:if test="${not empty fieldErrors.emergencyPhone}">
            <div id="emergencyPhoneErr" class="text-danger small mt-1">${fieldErrors.emergencyPhone}</div>
          </c:if>
        </div>
      </fieldset>

      <button type="submit" class="btn btn-rg w-100">Create account</button>
    </form>

    <p class="text-center small text-muted mt-4 mb-0">
      Already have an account?
      <a href="${pageContext.request.contextPath}/login" class="rg-link">Sign in</a>
    </p>
  </section>

</main>
</body>
</html>