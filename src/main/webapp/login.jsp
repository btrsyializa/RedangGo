<%-- 
    Document   : login
    Created on : Nov 22, 2026, 10:55:03 PM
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
  <title>Sign in · RedangGo</title>

  <!-- Bootstrap 5 and Bootstrap Icons -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">

  <!-- Custom Bento styles -->
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>

<body class="bento-body">
<main class="container-xxl py-4 py-lg-5">

  <!-- Brand header -->
  <header class="text-center mb-4 bento-brand">
    <h1 class="fw-bold mb-1"><i class="bi bi-water me-2"></i>RedangGo</h1>
    <p class="mb-0 text-muted">Pulau Redang day-trip bookings, all in one place</p>
  </header>

  <!-- Server-driven feedback -->
  <div class="mx-auto mb-3" style="max-width: 1100px;" aria-live="polite">
    <c:choose>
        <c:when test="${param.registered == 'success'}">
            <div class="alert-rg alert-rg-info">
                <i class="bi bi-check-circle-fill"></i>
                <span>Your account has been created. Please sign in.</span>
            </div>
        </c:when>
      <c:when test="${param.error == 'invalid'}">
        <div class="alert-rg alert-rg-danger">
          <i class="bi bi-exclamation-octagon-fill"></i>
          <span>Invalid username or password. Please try again.</span>
        </div>
      </c:when>
      <c:when test="${param.error == 'session'}">
        <div class="alert-rg alert-rg-info">
          <i class="bi bi-lock-fill"></i>
          <span>Please sign in to continue.</span>
        </div>
      </c:when>
      <c:when test="${param.error == 'empty'}">
        <div class="alert-rg alert-rg-danger">
          <i class="bi bi-exclamation-circle-fill"></i>
          <span>Please enter both your username and password.</span>
        </div>
      </c:when>
      <c:when test="${param.error == 'server'}">
        <div class="alert-rg alert-rg-danger">
          <i class="bi bi-cloud-slash-fill"></i>
          <span>We could not reach the booking database. Please try again shortly.</span>
        </div>
      </c:when>
    </c:choose>
  </div>

  <!-- ========== BENTO GRID ========== -->
  <div class="bento-grid">

    <!-- Card 1: login form -->
    <section class="bento-card card-login" aria-labelledby="loginTitle">
      <div class="rg-kicker mb-2"><i class="bi bi-shield-check"></i> Secure sign in</div>
      <h2 id="loginTitle" class="h3 fw-bold mb-1">Welcome back</h2>
      <p class="text-muted mb-4">Sign in to manage bookings, boats, or your trips.</p>

      <form id="loginForm" method="post" action="${pageContext.request.contextPath}/login" novalidate>
        <!-- Informational only. The server decides the real role from the database. -->
        <input type="hidden" name="roleHint" id="roleHint" value="customer">

        <div class="floating-field mb-3">
          <input type="text" class="form-control rg-input" id="username" name="username"
                 placeholder=" " required maxlength="50" autocomplete="username"
                 value="${fn:escapeXml(cookie.rg_remember_username.value)}">
          <label for="username">Username</label>
        </div>

        <div class="floating-field mb-2">
          <input type="password" class="form-control rg-input pe-5" id="password" name="password"
                 placeholder=" " required autocomplete="current-password">
          <label for="password">Password</label>
          <button type="button" class="pw-toggle" id="pwToggle" aria-label="Show password">
            <i class="bi bi-eye"></i>
          </button>
        </div>

        <div class="d-flex justify-content-between align-items-center mb-4">
          <div class="form-check m-0">
            <input class="form-check-input" type="checkbox" name="rememberMe" id="rememberMe"
                   <c:if test="${not empty cookie.rg_remember_username.value}">checked</c:if>>
            <label class="form-check-label small" for="rememberMe">Remember me</label>
          </div>
        </div>

        <button type="submit" class="btn btn-rg w-100" id="submitBtn">
          <span class="btn-label">Sign in</span>
          <span class="spinner-border spinner-border-sm d-none ms-2" role="status" aria-hidden="true"></span>
        </button>
      </form>
    </section>

    <!-- Card 2: role selector (visual context only) -->
    <section class="bento-card card-roles" aria-labelledby="rolesTitle">
      <h2 id="rolesTitle" class="h6 text-uppercase text-muted fw-semibold mb-3">Who are you signing in as?</h2>

      <div class="role-tabs" id="roleTabs" role="tablist">
        <span class="role-indicator" id="roleIndicator" aria-hidden="true"></span>
        <button type="button" class="role-tab active" role="tab" aria-selected="true"
                data-role="customer"
                data-hint="Plan day trips, track bookings, and pay securely.">
          <i class="bi bi-person-heart"></i> Customer
        </button>
        <button type="button" class="role-tab" role="tab" aria-selected="false"
                data-role="agent"
                data-hint="Manage your company profile, boats, and packages once verified.">
          <i class="bi bi-compass"></i> Agent
        </button>
        <button type="button" class="role-tab" role="tab" aria-selected="false"
                data-role="admin"
                data-hint="Approve operators, oversee subscriptions, and monitor the platform.">
          <i class="bi bi-shield-lock"></i> Web Master
        </button>
      </div>

      <p class="role-hint mt-3 mb-0" id="roleHintText"></p>
    </section>

    <!-- Card 3: platform highlight -->
    <section class="bento-card card-highlight" aria-label="Platform highlights">
      <span class="eyebrow">Pulau Redang · Day trips</span>
      <h3 class="h4 fw-bold mt-2 mb-3">Board from the mainland in minutes</h3>
      <div class="d-flex flex-wrap gap-2 mb-3">
        <span class="pill"><i class="bi bi-geo-alt-fill"></i> Merang Jetty</span>
        <span class="pill"><i class="bi bi-geo-alt-fill"></i> Shahbandar Jetty</span>
      </div>
      <div class="availability">
        <span class="live-dot"></span>
        <span>Live boat availability across all verified operators</span>
      </div>
    </section>

    <!-- Card 4: registration prompt -->
    <section class="bento-card card-register" aria-label="Registration">
      <p class="fw-semibold mb-2">New to RedangGo?</p>
      <a class="register-link d-block mb-2" href="${pageContext.request.contextPath}/register">
        <i class="bi bi-person-plus"></i> Create a customer account
      </a>
        
      <span class="register-link d-block" aria-disabled="true"
        style="opacity: 0.6; cursor: not-allowed;">
        <i class="bi bi-building-add"></i> Register as a tour agent <small>(coming soon)</small>
      </span>
    </section>
  </div>
</main>

<!-- Logout confirmation -->
<c:if test="${param.logout == 'success'}">
  <div class="toast-rg" id="logoutToast" role="status">
    <span class="toast-icon"><i class="bi bi-check2"></i></span>
    <div>
      <strong>You have signed out</strong>
      <div class="small text-muted">See you back on the reef soon.</div>
    </div>
  </div>
</c:if>

<script>
(function () {
  'use strict';
  const body = document.body;

  /* ---------- 1. Role tabs with sliding indicator ---------- */
  const tabs = document.querySelectorAll('.role-tab');
  const indicator = document.getElementById('roleIndicator');
  const roleHint = document.getElementById('roleHint');
  const hintText = document.getElementById('roleHintText');

  function moveIndicator(tab) {
    indicator.style.width = tab.offsetWidth + 'px';
    indicator.style.transform = 'translateX(' + tab.offsetLeft + 'px)';
  }

  function selectTab(tab, animate) {
    tabs.forEach(t => {
      const on = t === tab;
      t.classList.toggle('active', on);
      t.setAttribute('aria-selected', String(on));
      t.tabIndex = on ? 0 : -1;
    });
    roleHint.value = tab.dataset.role;
    moveIndicator(tab);
    hintText.textContent = tab.dataset.hint;
    if (animate) {
      hintText.classList.remove('hint-pulse');
      void hintText.offsetWidth;            // restart the CSS animation
      hintText.classList.add('hint-pulse');
    }
  }

  tabs.forEach(tab => {
    tab.addEventListener('click', () => { selectTab(tab, true); tab.focus(); });
    tab.addEventListener('keydown', e => {
      if (e.key !== 'ArrowRight' && e.key !== 'ArrowLeft') return;
      const i = [...tabs].indexOf(tab);
      const next = tabs[(i + (e.key === 'ArrowRight' ? 1 : -1) + tabs.length) % tabs.length];
      selectTab(next, true);
      next.focus();
    });
  });

  selectTab(document.querySelector('.role-tab.active'), false);
  window.addEventListener('resize', () => moveIndicator(document.querySelector('.role-tab.active')));

  /* ---------- 2. Password show / hide ---------- */
  const pw = document.getElementById('password');
  const pwToggle = document.getElementById('pwToggle');
  pwToggle.addEventListener('click', () => {
    const reveal = pw.type === 'password';
    pw.type = reveal ? 'text' : 'password';
    pwToggle.querySelector('i').className = reveal ? 'bi bi-eye-slash' : 'bi bi-eye';
    pwToggle.setAttribute('aria-label', reveal ? 'Hide password' : 'Show password');
    pw.focus();
  });

  /* ---------- 3. Submit: validation shake and loading fade ---------- */
  const form = document.getElementById('loginForm');
  const submitBtn = document.getElementById('submitBtn');

  function resetSubmitState() {
    body.classList.remove('is-leaving');
    submitBtn.disabled = false;
    submitBtn.querySelector('.btn-label').textContent = 'Sign in';
    submitBtn.querySelector('.spinner-border').classList.add('d-none');
  }

  form.addEventListener('submit', e => {
    if (!form.checkValidity()) {
      e.preventDefault();
      form.classList.add('shake');
      form.addEventListener('animationend', () => form.classList.remove('shake'), { once: true });
      form.reportValidity();
      return;
    }
    submitBtn.disabled = true;
    submitBtn.querySelector('.btn-label').textContent = 'Signing in…';
    submitBtn.querySelector('.spinner-border').classList.remove('d-none');
    body.classList.add('is-leaving');
  });

  // Restore the form when returning via the browser back button
  window.addEventListener('pageshow', e => { if (e.persisted) resetSubmitState(); });

  /* ---------- 4. Logout toast: auto-dismiss and clean the URL ---------- */
  const toast = document.getElementById('logoutToast');
  if (toast) {
    const url = new URL(window.location.href);
    url.searchParams.delete('logout');
    history.replaceState(null, '', url.pathname + url.search);
    setTimeout(() => toast.classList.add('hide'), 3600);
    toast.addEventListener('animationend', e => {
      if (e.animationName === 'toastOut') toast.remove();
    });
  }
})();
</script>
</body>
</html>