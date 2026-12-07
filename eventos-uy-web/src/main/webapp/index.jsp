<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%-- La entrada del sitio: manda a la cartelera, que es un servlet. --%>
<% response.sendRedirect(request.getContextPath() + "/eventos"); %>
