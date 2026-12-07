<%@ page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true" %>
<%
    // 503: el servicio no esta disponible. No se muestra la excepcion: la letra
    // pide una pagina propia, sin trazas.
    response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
    <title>Servicio no disponible · eventos.uy</title>
</head>
<body>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabezal.jsp" />
    <main class="container-fluid py-5 px-3 px-lg-4">
        <h1 class="ev-pagetitle">El servicio no está disponible</h1>
        <p>En este momento no podemos comunicarnos con el servidor de eventos.uy.</p>
        <p>Probá de nuevo en unos minutos.</p>
        <a href="<%= request.getContextPath() %>/eventos">Volver a intentar</a>
    </main>
    <jsp:include page="/WEB-INF/jsp/plantilla/pie.jsp" />
</body>
</html>
