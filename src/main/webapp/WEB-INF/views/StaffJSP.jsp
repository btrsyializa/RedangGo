<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Staff and drivers · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 fw-bold mb-0">Staff and drivers</h1>
      <a class="rg-link small" href="${pageContext.request.contextPath}/agent/dashboard.jsp">&larr; Dashboard</a>
    </div>

    <c:if test="${param.ok == 'created'}"><div class="alert-rg alert-rg-info mb-3">Account created.</div></c:if>
    <c:if test="${param.ok == 'updated'}"><div class="alert-rg alert-rg-info mb-3">Details saved.</div></c:if>
    <c:if test="${param.ok == 'deactivated'}"><div class="alert-rg alert-rg-info mb-3">Account deactivated. It can no longer sign in.</div></c:if>
    <c:if test="${param.ok == 'reactivated'}"><div class="alert-rg alert-rg-info mb-3">Account reactivated.</div></c:if>
    <c:if test="${not empty errors.form}"><div class="alert-rg alert-rg-danger mb-3">${errors.form}</div></c:if>

    <%-- Existing accounts --%>
    <div class="bento-card mb-4">
      <h2 class="h6 fw-semibold mb-3">Your staff and drivers</h2>
      <c:choose>
        <c:when test="${empty members}">
          <p class="text-muted small mb-0">No staff or drivers yet. Add one below.</p>
        </c:when>
        <c:otherwise>
          <div class="table-responsive">
            <table class="table align-middle">
              <thead><tr><th>Name</th><th>Role</th><th>Username</th><th>Email</th><th>Phone</th><th>Status</th><th>Edit</th><th></th></tr></thead>
              <tbody>
              <c:forEach items="${members}" var="m">
                <tr>
                  <td><c:out value="${m.fullName}"/></td>
                  <td>${m.role}</td>
                  <td><c:out value="${m.username}"/></td>
                  <td><c:out value="${m.email}"/></td>
                  <td><c:out value="${m.phone}"/></td>
                  <td>${m.status}</td>
                  <td>
                    <form method="post" action="${pageContext.request.contextPath}/agent/staff" class="row g-1">
                      <input type="hidden" name="action" value="update">
                      <input type="hidden" name="userId" value="${m.userId}">
                      <div class="col-12"><input class="form-control form-control-sm" name="fullName" value="${m.fullName}" required maxlength="100"></div>
                      <div class="col-12"><input class="form-control form-control-sm" type="email" name="email" value="${m.email}" required maxlength="100"></div>
                      <div class="col-12"><input class="form-control form-control-sm" name="phone" value="${m.phone}" required maxlength="20"></div>
                      <div class="col-12"><button class="btn btn-outline-secondary btn-sm" type="submit">Save</button></div>
                    </form>
                  </td>
                  <td>
                    <form method="post" action="${pageContext.request.contextPath}/agent/staff">
                      <input type="hidden" name="action" value="status">
                      <input type="hidden" name="userId" value="${m.userId}">
                      <c:choose>
                        <c:when test="${m.status == 'Active'}">
                          <input type="hidden" name="status" value="Inactive">
                          <button class="btn btn-sm btn-outline-danger" type="submit">Deactivate</button>
                        </c:when>
                        <c:otherwise>
                          <input type="hidden" name="status" value="Active">
                          <button class="btn btn-sm btn-outline-success" type="submit">Reactivate</button>
                        </c:otherwise>
                      </c:choose>
                    </form>
                  </td>
                </tr>
              </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </div>

    <%-- New account (FR-007) --%>
    <div class="bento-card">
      <h2 class="h6 fw-semibold mb-3">Add a staff or driver account</h2>
      <form method="post" action="${pageContext.request.contextPath}/agent/staff" class="row g-3" novalidate>
        <input type="hidden" name="action" value="create">
        <div class="col-md-4">
          <label class="form-label" for="role">Role</label>
          <select class="form-select" id="role" name="role" required>
            <option value="STAFF">Staff</option>
            <option value="DRIVER">Driver</option>
          </select>
          <div class="text-danger small">${errors.role}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="fullName">Full name</label>
          <input class="form-control" id="fullName" name="fullName" maxlength="100" required>
          <div class="text-danger small">${errors.fullName}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="phone">Phone</label>
          <input class="form-control" id="phone" name="phone" maxlength="20" required>
          <div class="text-danger small">${errors.phone}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="email">Email</label>
          <input class="form-control" type="email" id="email" name="email" maxlength="100" required>
          <div class="text-danger small">${errors.email}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="username">Username</label>
          <input class="form-control" id="username" name="username" maxlength="50" required>
          <div class="text-danger small">${errors.username}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="password">Initial password</label>
          <input class="form-control" type="password" id="password" name="password" minlength="8" required>
          <div class="form-text">At least 8 characters, with a letter and a number.</div>
          <div class="text-danger small">${errors.password}</div>
        </div>
        <div class="col-12">
          <button class="btn btn-rg" type="submit">Create account</button>
        </div>
      </form>
    </div>
  </main>
</body>
</html>
