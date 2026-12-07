<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%-- Las rutas apuntan a donde quedaron los archivos al mudar web/: Bootstrap esta
     directo en assets/vendor/bootstrap/, sin subcarpetas css/ ni js/. --%>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="<%= request.getContextPath() %>/assets/vendor/bootstrap/bootstrap.min.css">
<link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fuentes.css">
<%-- El "?v=" lleva la fecha del archivo: cuando custom.css cambia, cambia la
     direccion y el navegador (sobre todo Safari en el celular) baja el nuevo en
     vez de usar el que tenia guardado. Si no, se ve la pagina nueva con el
     estilo viejo y queda todo encimado. --%>
<%
    long versionCss = 0;
    try {
        java.net.URL css = application.getResource("/assets/css/custom.css");
        if (css != null) {
            versionCss = css.openConnection().getLastModified();
        }
    } catch (java.io.IOException e) {
        // Sin version: el navegador puede usar el guardado, nada mas.
    }
%>
<link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/custom.css?v=<%= versionCss %>">
