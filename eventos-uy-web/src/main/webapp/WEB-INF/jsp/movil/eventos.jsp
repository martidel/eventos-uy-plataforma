<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTEvento" %>
<%@ page import="servlets.Texto" %>
<%
    // Consulta de Edicion en el celular, primer paso (letra, 7.3.3): los
    // eventos en tarjetas que se reacomodan segun el ancho. Los deja el mismo
    // servlet de la cartelera (ListarEventos), ya sin los finalizados.
    @SuppressWarnings("unchecked")
    List<DTEvento> eventos = (List<DTEvento>) request.getAttribute("eventos");
    String ctx = request.getContextPath();
    request.setAttribute("seccion", "eventos");
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/cabeza.jsp" />
    <title>Eventos · eventos.uy</title>
</head>
<body class="ev-mbody">
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/barra.jsp" />
    <main class="container ev-mmain">
        <h1 class="ev-section mt-0">Eventos</h1>
        <% if (eventos.isEmpty()) { %>
        <p class="text-secondary">Todavía no hay eventos publicados.</p>
        <% } %>
        <div class="row g-3 ev-mgrid">
            <% for (int i = 0; i < eventos.size(); i++) {
                   DTEvento e = eventos.get(i);
                   String clase = e.isTieneImagen() ? "ev-poster--foto" : (i % 2 == 0 ? "ev-poster--ink" : "ev-poster--paper"); %>
            <div class="col-6 col-md-4">
                <a class="ev-card" href="<%= ctx %>/movil/evento?nombre=<%= Texto.paraUrl(e.getNombre()) %>">
                    <div class="ev-poster <%= clase %>">
                        <% if (e.isTieneImagen()) { %>
                        <img class="ev-poster-img" src="<%= ctx %>/imagen?tipoEntidad=evento&amp;clave=<%= Texto.paraUrl(e.getNombre()) %>" alt="">
                        <% } %>
                        <div class="ev-poster-top"><span><%= Texto.escapar(String.join(" · ", e.getCategorias())) %></span></div>
                    </div>
                    <span class="ev-mcardname"><%= Texto.escapar(e.getNombre()) %></span>
                </a>
            </div>
            <% } %>
        </div>
    </main>
    <script src="<%= ctx %>/assets/vendor/bootstrap/bootstrap.bundle.min.js"></script>
</body>
</html>
