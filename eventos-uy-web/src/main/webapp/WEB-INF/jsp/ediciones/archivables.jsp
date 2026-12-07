<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTEdicionEvento" %>
<%@ page import="servlets.Texto" %>
<%
    @SuppressWarnings("unchecked")
    List<DTEdicionEvento> ediciones = (List<DTEdicionEvento>) request.getAttribute("ediciones");
    String ctx = request.getContextPath();
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
    <title>Ediciones archivables · eventos.uy</title>
</head>
<body>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabezal.jsp" />
    <main class="container">
        <section class="ev-pagehead">
            <a class="ev-back" href="<%= ctx %>/eventos">&larr; Volver a la cartelera</a>
        </section>
        <p class="ev-kicker">Organización</p>
        <h1 class="ev-pagetitle">Ediciones archivables</h1>
        <p class="text-secondary">Son ediciones aceptadas cuya fecha de fin ya pasó.</p>
        <jsp:include page="/WEB-INF/jsp/plantilla/aviso.jsp" />

        <% if (ediciones.isEmpty()) { %>
        <p class="text-secondary">No tenés ediciones que puedan archivarse en este momento.</p>
        <% } else { for (DTEdicionEvento edicion : ediciones) { %>
        <div class="ev-row">
            <span>
                <span class="ev-rowname"><%= Texto.escapar(edicion.getNombre()) %></span><br>
                <span class="ev-rowmeta"><%= Texto.escapar(edicion.getNombreEvento()) %> ·
                    finalizó <%= Texto.fecha(edicion.getFechaFin()) %></span>
            </span>
            <%-- Archivar no se puede deshacer: se pide confirmar antes. --%>
            <form action="<%= ctx %>/edicion/archivar" method="post" class="d-inline"
                  onsubmit="return confirm('¿Archivar la edición <%= Texto.escapar(edicion.getNombre()).replace("'", "\\'") %>? Deja de aparecer en los listados y no se puede deshacer.');">
                <input type="hidden" name="nombre" value="<%= Texto.escapar(edicion.getNombre()) %>">
                <button class="btn btn-outline-secondary btn-sm" type="submit">Archivar</button>
            </form>
        </div>
        <% } } %>
    </main>
    <jsp:include page="/WEB-INF/jsp/plantilla/pie.jsp" />
</body>
</html>
