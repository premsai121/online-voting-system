<%-- Entry point: LoginServlet sends logged-in users on to their dashboard. --%>
<% response.sendRedirect(request.getContextPath() + "/login"); %>
