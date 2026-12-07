<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="servlets.Texto" %>
<%
    // La pagina de "no encontrado" (o "no tenes permiso") del celular, con el
    // motivo que dejo el servlet. Es la misma que la de escritorio con la barra
    // del celular.
    String titulo = (String) request.getAttribute("titulo");
    String mensaje = (String) request.getAttribute("mensaje");
    String ctx = request.getContextPath();
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/cabeza.jsp" />
    <title>No encontrado · eventos.uy</title>
</head>
<body class="ev-mbody">
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/barra.jsp" />
    <main class="container ev-mmain">
        <h1 class="ev-mtitle"><%= titulo == null ? "No encontramos lo que buscabas" : Texto.escapar(titulo) %></h1>
        <% if (mensaje != null) { %>
        <p class="text-secondary"><%= Texto.escapar(mensaje) %></p>
        <% } %>
        <a class="btn btn-outline-secondary" href="<%= ctx %>/movil/eventos">Volver a los eventos</a>
    </main>
    <script src="<%= ctx %>/assets/vendor/bootstrap/bootstrap.bundle.min.js"></script>
</body>
</html>
