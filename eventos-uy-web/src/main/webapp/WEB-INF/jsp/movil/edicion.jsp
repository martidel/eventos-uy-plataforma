<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTEdicionCompleto" %>
<%@ page import="servicios.DTPatrocinio" %>
<%@ page import="servicios.DTRegistro" %>
<%@ page import="servicios.DTTipoRegistro" %>
<%@ page import="servlets.Texto" %>
<%
    // Consulta de Edicion en el celular (letra, 6.3 y figura 3b): todos los
    // datos de la edicion, la imagen y el video si los tiene, y el registro del
    // asistente si esta registrado. Los datos los deja el mismo servlet que el
    // de escritorio (ConsultarEdicion).
    DTEdicionCompleto ed = (DTEdicionCompleto) request.getAttribute("edicion");
    String video = (String) request.getAttribute("video");
    @SuppressWarnings("unchecked")
    List<DTTipoRegistro> tipos = (List<DTTipoRegistro>) request.getAttribute("tipos");
    @SuppressWarnings("unchecked")
    List<DTPatrocinio> patrocinios = (List<DTPatrocinio>) request.getAttribute("patrocinios");
    DTRegistro miRegistro = (DTRegistro) request.getAttribute("miRegistro");
    String ctx = request.getContextPath();
    String nombreUrl = Texto.paraUrl(ed.getNombre());
    request.setAttribute("seccion", "eventos");
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/cabeza.jsp" />
    <title><%= Texto.escapar(ed.getNombre()) %> · eventos.uy</title>
</head>
<body class="ev-mbody">
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/barra.jsp" />
    <main class="container ev-mmain">
        <% if (ed.getNombreEvento() != null && Boolean.TRUE.equals(request.getAttribute("eventoActivo"))) { %>
        <a class="ev-back" href="<%= ctx %>/movil/evento?nombre=<%= Texto.paraUrl(ed.getNombreEvento()) %>">&larr; <%= Texto.escapar(ed.getNombreEvento()) %></a>
        <% } else { %>
        <%-- Su evento ya finalizo (se llega desde "Mis registros"): no se enlaza
             a una consulta de evento que ya no existe. --%>
        <a class="ev-back" href="<%= ctx %>/movil/registros">&larr; Mis registros</a>
        <% } %>
        <h1 class="ev-mtitle"><%= Texto.escapar(ed.getNombre()) %></h1>

        <%-- El video ocupa el ancho de la pantalla y conserva el 16:9 (letra, 7.4). --%>
        <% if (video != null) { %>
        <div class="ratio ratio-16x9 ev-video mb-3">
            <iframe src="<%= Texto.escapar(video) %>"
                    title="Video de <%= Texto.escapar(ed.getNombre()) %>"
                    loading="lazy" referrerpolicy="strict-origin-when-cross-origin"
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                    allowfullscreen></iframe>
        </div>
        <% } %>
        <% if (ed.isTieneImagen()) { %>
        <img class="ev-mimg mb-3" src="<%= ctx %>/imagen?tipoEntidad=edicion&amp;clave=<%= nombreUrl %>"
             alt="Imagen de la edición <%= Texto.escapar(ed.getNombre()) %>">
        <% } %>

        <dl class="ev-mdatos">
            <div><dt>Ciudad</dt><dd><%= Texto.escapar(ed.getCiudad()) %>, <%= Texto.escapar(ed.getPais()) %></dd></div>
            <div><dt>Fechas</dt><dd><%= Texto.fecha(ed.getFechaIni()) %> – <%= Texto.fecha(ed.getFechaFin()) %></dd></div>
            <div><dt>Sigla</dt><dd><%= Texto.escapar(ed.getSigla()) %></dd></div>
            <div><dt>Organizador</dt><dd><%= Texto.escapar(ed.getOrganizador().getNombre()) %></dd></div>
        </dl>

        <h2 class="ev-section">Tipos de registro</h2>
        <% if (tipos.isEmpty()) { %>
        <p class="text-secondary">Esta edición todavía no tiene tipos de registro.</p>
        <% } %>
        <% for (DTTipoRegistro t : tipos) { %>
        <div class="ev-row">
            <span class="ev-rowname"><%= Texto.escapar(t.getNombre()) %></span>
            <span class="ev-rowname"><%= Texto.importe(t.getCosto()) %></span>
        </div>
        <% } %>

        <h2 class="ev-section">Patrocinios</h2>
        <% if (patrocinios.isEmpty()) { %>
        <p class="text-secondary">Esta edición todavía no tiene patrocinios.</p>
        <% } %>
        <div class="d-flex flex-wrap gap-2">
            <% for (DTPatrocinio p : patrocinios) { %>
            <span class="ev-chip"><%= Texto.escapar(p.getInstitucion()) %> · <%= Texto.escapar(p.getNivel()) %></span>
            <% } %>
        </div>

        <%-- Letra, 6.3: "Si esta registrado en esa edicion, ve tambien el detalle de su
             registro". Son los mismos datos que muestra Consulta de Registro. --%>
        <% if (miRegistro != null) { %>
        <h2 class="ev-section">Mi registro</h2>
        <div class="ev-mreg">
            <dl class="ev-mfilas">
                <div><dt>Tipo</dt><dd><%= Texto.escapar(miRegistro.getTipoRegistro()) %></dd></div>
                <div><dt>Fecha de registro</dt><dd><%= Texto.fecha(miRegistro.getFechaRegistro()) %></dd></div>
                <div><dt>Costo</dt><dd><%= (miRegistro.getCosto() == null || miRegistro.getCosto() == 0) ? "Sin cargo" : Texto.importe(miRegistro.getCosto()) %></dd></div>
                <div><dt>Código de patrocinio</dt><dd><%= miRegistro.isUsoCodigo() ? "Sí" : "No utilizó" %></dd></div>
                <div><dt>Asistencia</dt><dd>
                    <% if (miRegistro.isAsistio()) { %><span class="ev-estado ev-estado--aceptada">&#10003; Asistió</span>
                    <% } else { %><span class="ev-estado">Sin registrar</span><% } %></dd></div>
            </dl>
            <%-- Desde el detalle del registro se registra la asistencia, si corresponde (7.3.3). --%>
            <a class="btn btn-outline-secondary w-100 mt-3" href="<%= ctx %>/movil/registro?edicion=<%= nombreUrl %>">Ver mi registro</a>
        </div>
        <% } %>
    </main>
    <script src="<%= ctx %>/assets/vendor/bootstrap/bootstrap.bundle.min.js"></script>
</body>
</html>
