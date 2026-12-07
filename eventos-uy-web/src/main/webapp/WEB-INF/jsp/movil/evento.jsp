<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<%@ page import="servicios.DTEdicionEvento" %>
<%@ page import="servicios.DTEvento" %>
<%@ page import="servlets.Texto" %>
<%
    // Consulta de Edicion en el celular, segundo paso (letra, 7.3.3): las
    // ediciones Aceptadas del evento elegido. Las deja el mismo servlet que la
    // pagina de evento de escritorio (ConsultarEvento).
    DTEvento evento = (DTEvento) request.getAttribute("evento");
    @SuppressWarnings("unchecked")
    List<DTEdicionEvento> ediciones = (List<DTEdicionEvento>) request.getAttribute("ediciones");
    @SuppressWarnings("unchecked")
    Set<String> misEdiciones = (Set<String>) request.getAttribute("misEdiciones");
    String ctx = request.getContextPath();
    request.setAttribute("seccion", "eventos");
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/cabeza.jsp" />
    <title><%= Texto.escapar(evento.getNombre()) %> · eventos.uy</title>
</head>
<body class="ev-mbody">
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/barra.jsp" />
    <main class="container ev-mmain">
        <a class="ev-back" href="<%= ctx %>/movil/eventos">&larr; Eventos</a>
        <h1 class="ev-mtitle"><%= Texto.escapar(evento.getNombre()) %></h1>
        <p class="ev-rowmeta mb-0"><%= Texto.escapar(String.join(" · ", evento.getCategorias())) %></p>

        <h2 class="ev-section">Ediciones</h2>
        <% if (ediciones.isEmpty()) { %>
        <p class="text-secondary">Este evento todavía no tiene ediciones publicadas.</p>
        <% } %>
        <% for (DTEdicionEvento ed : ediciones) {
               boolean registrada = misEdiciones.contains(ed.getNombre()); %>
        <a class="ev-mitem<%= registrada ? " ev-mitem--mia" : "" %>" href="<%= ctx %>/movil/edicion?nombre=<%= Texto.paraUrl(ed.getNombre()) %>">
            <% if (ed.isTieneImagen()) { %>
            <img class="ev-hit-thumb" src="<%= ctx %>/imagen?tipoEntidad=edicion&amp;clave=<%= Texto.paraUrl(ed.getNombre()) %>" alt="">
            <% } else { %>
            <span class="ev-hit-thumb" aria-hidden="true"><%= Texto.escapar(ed.getNombre().substring(0, 1).toUpperCase()) %></span>
            <% } %>
            <span class="ev-hit-body">
                <span class="ev-rowname"><%= Texto.escapar(ed.getNombre()) %></span>
                <span class="ev-rowmeta"><%= Texto.escapar(ed.getCiudad()) %> · <%= Texto.fecha(ed.getFechaInicio()) %></span>
            </span>
            <% if (registrada) { %>
            <span class="ev-estado ev-estado--aceptada">Registrada</span>
            <% } else { %>
            <span class="ev-mchevron" aria-hidden="true">&rsaquo;</span>
            <% } %>
        </a>
        <% } %>
    </main>
    <script src="<%= ctx %>/assets/vendor/bootstrap/bootstrap.bundle.min.js"></script>
</body>
</html>
