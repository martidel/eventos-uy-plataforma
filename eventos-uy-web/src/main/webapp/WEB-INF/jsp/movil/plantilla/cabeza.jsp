<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%-- Lo mismo que el sitio de escritorio (Bootstrap, fuentes y custom.css, con
     sus colores) mas movil.css, con lo propio del celular. --%>
<jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
<%
    long versionMovil = 0;
    try {
        java.net.URL css = application.getResource("/assets/css/movil.css");
        if (css != null) {
            versionMovil = css.openConnection().getLastModified();
        }
    } catch (java.io.IOException e) {
        // Sin version: el navegador puede usar el guardado, nada mas.
    }
%>
<link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/movil.css?v=<%= versionMovil %>">
