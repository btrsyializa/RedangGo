<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Boats · RedangGo</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/bento-auth.css" rel="stylesheet">
</head>
<body class="bento-body">
  <%@ include file="/WEB-INF/jspf/topbar.jspf" %>

  <main class="container-xxl py-4">
    <c:choose>
      <c:when test="${sessionScope.loggedUser.role == 'STAFF'}">

    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 fw-bold mb-0">Boat inventory</h1>
      <a class="rg-link small" href="${pageContext.request.contextPath}/staff/dashboard.jsp">&larr; Dashboard</a>
    </div>

    <c:if test="${param.ok == 'added'}"><div class="alert-rg alert-rg-info mb-3">Boat registered.</div></c:if>
    <c:if test="${param.ok == 'quota'}"><div class="alert-rg alert-rg-info mb-3">Seat quota saved.</div></c:if>
    <c:if test="${not empty errors.form}"><div class="alert-rg alert-rg-danger mb-3">${errors.form}</div></c:if>

    <div class="bento-card mb-4">
      <h2 class="h6 fw-semibold mb-3">Your fleet</h2>
      <c:choose>
        <c:when test="${empty boats}">
          <p class="text-muted small mb-0">No boats registered yet. Add one below.</p>
        </c:when>
        <c:otherwise>
          <div class="table-responsive">
            <table class="table align-middle">
              <thead><tr><th>Name</th><th>Registration</th><th>Type</th><th>Capacity</th><th>Seats for sale</th><th>Flat rate (RM)</th><th>Update quota</th></tr></thead>
              <tbody>
              <c:forEach items="${boats}" var="b">
                <tr>
                  <td><c:out value="${b.boatName}"/></td>
                  <td><c:out value="${b.registrationNo}"/></td>
                  <td>${b.boatType == 'PRIVATE_CHARTER' ? 'Private charter' : 'Standard'}</td>
                  <td>${b.maxCapacity}</td>
                  <td>${b.boatType == 'PRIVATE_CHARTER' ? '-' : b.perSeatQuota}</td>
                  <td>${b.boatType == 'PRIVATE_CHARTER' ? b.flatRate : '-'}</td>
                  <td>
                    <c:if test="${b.boatType != 'PRIVATE_CHARTER'}">
                      <form method="post" action="${pageContext.request.contextPath}/staff/boats" class="d-flex gap-2">
                        <input type="hidden" name="action" value="quota">
                        <input type="hidden" name="boatId" value="${b.boatId}">
                        <input class="form-control form-control-sm" style="max-width: 90px;" type="number" name="quota" min="1" max="${b.maxCapacity}" value="${b.perSeatQuota}" required>
                        <button class="btn btn-outline-secondary btn-sm" type="submit">Save</button>
                      </form>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="bento-card">
      <h2 class="h6 fw-semibold mb-3">Register a boat</h2>
      <form method="post" action="${pageContext.request.contextPath}/staff/boats" class="row g-3" id="boatForm" novalidate>
        <input type="hidden" name="action" value="create">
        <div class="col-md-4">
          <label class="form-label" for="boatType">Boat type</label>
          <select class="form-select" id="boatType" name="boatType" required>
            <option value="STANDARD">Standard (per seat)</option>
            <option value="PRIVATE">Private charter (up to 12 passengers)</option>
          </select>
          <div class="text-danger small">${errors.boatType}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="boatName">Boat name</label>
          <input class="form-control" id="boatName" name="boatName" maxlength="100" required>
          <div class="text-danger small">${errors.boatName}</div>
        </div>
        <div class="col-md-4">
          <label class="form-label" for="registrationNo">Registration number</label>
          <input class="form-control" id="registrationNo" name="registrationNo" maxlength="60" required>
          <div class="text-danger small">${errors.registrationNo}</div>
        </div>
        <div class="col-md-4 standard-only">
          <label class="form-label" for="capacity">Seat capacity</label>
          <input class="form-control" type="number" id="capacity" name="capacity" min="1" max="200">
          <div class="text-danger small">${errors.capacity}</div>
        </div>
        <div class="col-md-4 standard-only">
          <label class="form-label" for="quota">Seats for sale</label>
          <input class="form-control" type="number" id="quota" name="quota" min="1" max="200">
          <div class="form-text">Cannot exceed the seat capacity.</div>
          <div class="text-danger small">${errors.quota}</div>
        </div>
        <div class="col-md-4 charter-only d-none">
          <label class="form-label" for="flatRate">Flat rate (RM)</label>
          <input class="form-control" type="number" step="0.01" id="flatRate" name="flatRate" min="0.01">
          <div class="text-danger small">${errors.flatRate}</div>
        </div>
        <div class="col-12">
          <button class="btn btn-rg" type="submit">Register boat</button>
        </div>
      </form>
    </div>
        </c:when>
      <c:otherwise>

    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 fw-bold mb-0">My boats</h1>
      <a class="rg-link small" href="${pageContext.request.contextPath}/agent/dashboard.jsp">&larr; Dashboard</a>
    </div>

    <div class="alert-rg alert-rg-info mb-3">Your Staff register and maintain boats. This page shows your fleet.</div>

    <div class="bento-card">
      <c:choose>
        <c:when test="${empty boats}">
          <p class="text-muted small mb-0">No boats registered yet.</p>
        </c:when>
        <c:otherwise>
          <div class="table-responsive">
            <table class="table align-middle">
              <thead><tr><th>Name</th><th>Registration</th><th>Type</th><th>Capacity</th><th>Seats for sale</th><th>Flat rate (RM)</th></tr></thead>
              <tbody>
              <c:forEach items="${boats}" var="b">
                <tr>
                  <td><c:out value="${b.boatName}"/></td>
                  <td><c:out value="${b.registrationNo}"/></td>
                  <td>${b.boatType == 'PRIVATE_CHARTER' ? 'Private charter' : 'Standard'}</td>
                  <td>${b.maxCapacity}</td>
                  <td>${b.boatType == 'PRIVATE_CHARTER' ? '-' : b.perSeatQuota}</td>
                  <td>${b.boatType == 'PRIVATE_CHARTER' ? b.flatRate : '-'}</td>
                </tr>
              </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
        </c:otherwise>
    </c:choose>
  </main>


  <script>
    // Show only the fields that apply to the chosen boat type.
    (function () {
      var type = document.getElementById('boatType');
      function sync() {
        var isCharter = type.value === 'PRIVATE';
        document.querySelectorAll('.standard-only').forEach(function (el) { el.classList.toggle('d-none', isCharter); });
        document.querySelectorAll('.charter-only').forEach(function (el) { el.classList.toggle('d-none', !isCharter); });
      }
      type.addEventListener('change', sync);
      sync();
    })();
  </script>
</body>
</html>
