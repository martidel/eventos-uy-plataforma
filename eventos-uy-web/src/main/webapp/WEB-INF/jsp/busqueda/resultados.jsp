<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servlets.ResultadoBusqueda" %>
<%@ page import="servlets.Texto" %>
<%
    // Resultados de la busqueda del cabezal (letra, 7.8). Llegan filtrados y
    // ordenados: la JSP solo los muestra y arma los enlaces de orden y de tipo.
    @SuppressWarnings("unchecked")
    List<ResultadoBusqueda> resultados = (List<ResultadoBusqueda>) request.getAttribute("resultados");
    String texto = (String) request.getAttribute("texto");
    String orden = (String) request.getAttribute("orden");
    String tipo = (String) request.getAttribute("tipo");
    String ctx = request.getContextPath();

    String q = Texto.paraUrl(texto);
    String queSeBusca = tipo.equals("eventos") ? "eventos"
            : tipo.equals("ediciones") ? "ediciones" : "eventos y ediciones";
    String[][] tipos = {{"todos", "Todos"}, {"eventos", "Eventos"}, {"ediciones", "Ediciones"}};
    String[][] ordenes = {{"fecha", "Por fecha de alta (predeterminado)"},
            {"az", "Alfabético, de la A a la Z"}, {"za", "Alfabético, de la Z a la A"}};
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
    <title><%= texto.isEmpty() ? "Búsqueda" : "Resultados para «" + Texto.escapar(texto) + "»" %> · eventos.uy</title>
</head>
<body>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabezal.jsp" />
    <main class="container">
        <section class="ev-pagehead">
            <p class="ev-kicker">Búsqueda</p>
            <h1 class="ev-pagetitle"><%= texto.isEmpty() ? "Todos los eventos y ediciones"
                    : "Resultados para «" + Texto.escapar(texto) + "»" %></h1>
            <p class="ev-rowmeta mt-2 mb-0"><%= resultados.size() %> <%= resultados.size() == 1 ? "resultado" : "resultados" %> · <%= queSeBusca %></p>
        </section>

        <%-- Que se muestra: todo, solo eventos o solo ediciones. Conserva el texto y el orden. --%>
        <nav class="nav ev-tabs mb-3" aria-label="Qué mostrar">
            <% for (String[] t : tipos) { %>
            <a class="nav-link<%= t[0].equals(tipo) ? " active" : "" %>"
               <%= t[0].equals(tipo) ? "aria-current=\"page\"" : "" %>
               href="<%= ctx %>/buscar?q=<%= q %>&amp;orden=<%= orden %>&amp;tipo=<%= t[0] %>"><%= t[1] %></a>
            <% } %>
        </nav>

        <div class="row g-4">
            <div class="col-12 col-lg-4 order-lg-2">
                <%-- El orden se cambia con los botones; sin JavaScript, con el boton "Ordenar". --%>
                <form class="ev-orden" method="get" action="<%= ctx %>/buscar" id="form-orden">
                    <input type="hidden" name="q" value="<%= Texto.escapar(texto) %>">
                    <input type="hidden" name="tipo" value="<%= tipo %>">
                    <p class="ev-section mt-0">Orden</p>
                    <% for (String[] o : ordenes) { %>
                    <div class="form-check mb-2">
                        <input class="form-check-input" type="radio" name="orden" id="orden-<%= o[0] %>"
                               value="<%= o[0] %>"<%= o[0].equals(orden) ? " checked" : "" %>>
                        <label class="form-check-label" for="orden-<%= o[0] %>"><%= o[1] %></label>
                    </div>
                    <% } %>
                    <noscript><button class="btn btn-outline-secondary btn-sm mt-2" type="submit">Ordenar</button></noscript>
                    <p class="form-text mt-3 mb-0">La búsqueda considera el nombre y la descripción de los
                        eventos, y el nombre de las ediciones. Con el cuadro vacío se listan todos.</p>
                </form>
            </div>

            <div class="col-12 col-lg-8 order-lg-1">
                <% if (resultados.isEmpty()) { %>
                <p class="text-secondary">No hay <%= queSeBusca %> que contengan «<%= Texto.escapar(texto) %>».</p>
                <% } %>
                <% for (ResultadoBusqueda r : resultados) { %>
                <a class="ev-hit" href="<%= ctx %><%= Texto.escapar(r.getDireccion()) %>">
                    <% if (r.getImagen() != null) { %>
                    <img class="ev-hit-thumb" src="<%= ctx %><%= Texto.escapar(r.getImagen()) %>" alt="">
                    <% } else { %>
                    <span class="ev-hit-thumb" aria-hidden="true"><%= Texto.escapar(r.getNombre().substring(0, 1).toUpperCase()) %></span>
                    <% } %>
                    <span class="ev-hit-body">
                        <span class="ev-rowname"><%= Texto.resaltar(r.getNombre(), texto) %></span>
                        <span class="ev-rowmeta"><%= Texto.resaltar(r.getDetalle(), texto) %></span>
                    </span>
                    <span class="ev-hit-side">
                        <span class="ev-estado<%= r.esEdicion() ? " ev-estado--edicion" : "" %>"><%= r.esEdicion() ? "Edición" : "Evento" %></span>
                        <span class="ev-rowmeta">Alta <%= Texto.fecha(r.getAlta()) %></span>
                    </span>
                </a>
                <% } %>
            </div>
        </div>
    </main>
    <jsp:include page="/WEB-INF/jsp/plantilla/pie.jsp" />
    <script>
        // Al elegir otro orden se recarga la pagina con ese orden.
        document.querySelectorAll("#form-orden input[name=orden]").forEach(function (opcion) {
            opcion.addEventListener("change", function () { opcion.form.submit(); });
        });
    </script>
</body>
</html>
