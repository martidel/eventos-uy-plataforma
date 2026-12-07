<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTEvento" %>
<%@ page import="servlets.Texto" %>
<%
    @SuppressWarnings("unchecked")
    List<DTEvento> eventos = (List<DTEvento>) request.getAttribute("eventos");
    String ctx = request.getContextPath();
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
    <title>Finalizar eventos · eventos.uy</title>
</head>
<body>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabezal.jsp" />
    <main class="container">
        <section class="ev-pagehead">
            <a class="ev-back" href="<%= ctx %>/eventos">&larr; Volver a la cartelera</a>
        </section>
        <p class="ev-kicker">Organización</p>
        <h1 class="ev-pagetitle">Finalizar eventos</h1>
        <p class="text-secondary">Solo se muestran los eventos que creaste y que siguen activos.</p>
        <jsp:include page="/WEB-INF/jsp/plantilla/aviso.jsp" />

        <% if (eventos.isEmpty()) { %>
        <p class="text-secondary">No tenés eventos activos para finalizar.</p>
        <% } else { for (DTEvento evento : eventos) { %>
        <div class="ev-row">
            <span>
                <span class="ev-rowname"><%= Texto.escapar(evento.getNombre()) %></span><br>
                <span class="ev-rowmeta"><%= Texto.escapar(evento.getSigla()) %> ·
                    creado <%= Texto.fecha(evento.getFechaAlta()) %></span>
            </span>
            <%-- Finalizar no se puede deshacer: se pide confirmar antes. --%>
            <form action="<%= ctx %>/evento/finalizar" method="post" class="d-inline"
                  onsubmit="return confirm('¿Finalizar el evento <%= Texto.escapar(evento.getNombre()).replace("'", "\\'") %>? Deja de aparecer en el sitio, no admite ediciones nuevas y no se puede deshacer.');">
                <input type="hidden" name="nombre" value="<%= Texto.escapar(evento.getNombre()) %>">
                <button class="btn btn-outline-secondary btn-sm" type="submit">Finalizar</button>
            </form>
        </div>
        <% } } %>
    </main>
    <jsp:include page="/WEB-INF/jsp/plantilla/pie.jsp" />
</body>
</html>
