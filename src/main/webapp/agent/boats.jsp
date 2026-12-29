<%
    // The agent boat list is served by BoatServlet at /agent/boats.
    response.sendRedirect(request.getContextPath() + "/agent/boats");
%>
