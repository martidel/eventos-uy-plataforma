<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.Set" %>
<%@ page import="servicios.DTEdicionCompleto" %>
<%@ page import="servicios.DTRegistro" %>
<%@ page import="servlets.Texto" %>
<%
    // Consulta de Registro y Registro de Asistencia en el celular (letra, 6.3 y
    // figura 3c). La usan tres rutas:
    //   /movil/registros          todos los registros del asistente
    //   /movil/registro?edicion=  uno solo (el "Mi registro" de la edicion)
    //   /movil/asistencia         todos, con el boton solo donde se puede marcar
    // Si se puede registrar la asistencia lo decide el servlet ("marcables").
    @SuppressWarnings("unchecked")
    List<DTRegistro> registros = (List<DTRegistro>) request.getAttribute("registrosCelular");
    @SuppressWarnings("unchecked")
    Map<String, DTEdicionCompleto> ediciones = (Map<String, DTEdicionCompleto>) request.getAttribute("edicionesDeRegistros");
    @SuppressWarnings("unchecked")
    Set<String> marcables = (Set<String>) request.getAttribute("marcables");
    boolean soloPendientes = request.getAttribute("soloPendientes") != null;
    boolean uno = request.getAttribute("registro") != null;
    String ctx = request.getContextPath();
    request.setAttribute("seccion", soloPendientes ? "asistencia" : "registros");
    String titulo = soloPendientes ? "Registrar asistencia" : uno ? "Mi registro" : "Mis registros";
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/cabeza.jsp" />
    <title><%= titulo %> · eventos.uy</title>
</head>
<body class="ev-mbody">
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/barra.jsp" />
    <main class="container ev-mmain">
        <% if (uno) { %>
        <a class="ev-back" href="<%= ctx %>/movil/registros">&larr; Mis registros</a>
        <% } %>
        <h1 class="ev-section mt-0"><%= titulo %></h1>
        <% if (soloPendientes && !registros.isEmpty()) { %>
        <%-- Letra, 6.3: muestra los registros; si la asistencia ya estaba
             registrada lo indica ("Asistio") y no la ofrece otra vez. --%>
        <p class="text-secondary">Elegí el registro de la edición a la que asististe. Si ya registraste la asistencia, figura como «Asistió».</p>
        <% } %>
        <jsp:include page="/WEB-INF/jsp/plantilla/aviso.jsp" />

        <% if (registros.isEmpty()) { %>
        <p class="text-secondary">Todavía no te registraste a ninguna edición.</p>
        <% } %>

        <% for (int i = 0; i < registros.size(); i++) {
               DTRegistro r = registros.get(i);
               DTEdicionCompleto ed = ediciones.get(r.getNombreEdicion());
               boolean marcable = marcables.contains(r.getNombreEdicion());
               String nombreUrl = Texto.paraUrl(r.getNombreEdicion()); %>
        <article class="ev-mreg">
            <header class="ev-mreg-cab">
                <% if (ed != null && ed.isTieneImagen()) { %>
                <img class="ev-hit-thumb" src="<%= ctx %>/imagen?tipoEntidad=edicion&amp;clave=<%= nombreUrl %>" alt="">
                <% } else { %>
                <span class="ev-hit-thumb" aria-hidden="true"><%= Texto.escapar(r.getNombreEdicion().substring(0, 1).toUpperCase()) %></span>
                <% } %>
                <span class="ev-hit-body">
                    <% if (ed != null) { %>
                    <a class="ev-rowname" href="<%= ctx %>/movil/edicion?nombre=<%= nombreUrl %>"><%= Texto.escapar(r.getNombreEdicion()) %></a>
                    <span class="ev-rowmeta"><%= Texto.escapar(ed.getNombreEvento()) %></span>
                    <% } else { %>
                    <span class="ev-rowname"><%= Texto.escapar(r.getNombreEdicion()) %></span>
                    <% } %>
                </span>
            </header>
            <dl class="ev-mfilas">
                <div><dt>Tipo</dt><dd><%= Texto.escapar(r.getTipoRegistro()) %></dd></div>
                <div><dt>Fecha de registro</dt><dd><%= Texto.fecha(r.getFechaRegistro()) %></dd></div>
                <div><dt>Costo</dt><dd><%= (r.getCosto() == null || r.getCosto() == 0) ? "Sin cargo" : Texto.importe(r.getCosto()) %></dd></div>
                <%-- Letra, 6.3: el detalle dice "si utilizo codigo de patrocinio". --%>
                <div><dt>Código de patrocinio</dt><dd><%= r.isUsoCodigo() ? "Sí" : "No utilizó" %></dd></div>
                <div><dt>Asistencia</dt><dd>
                    <% if (r.isAsistio()) { %><span class="ev-estado ev-estado--aceptada">&#10003; Asistió</span>
                    <% } else { %><span class="ev-estado">Sin registrar</span><% } %></dd></div>
            </dl>

            <% if (marcable) { %>
            <%-- Letra, 6.3: se ofrece indicar que asistio y el asistente lo confirma. --%>
            <button class="btn btn-accent w-100 mt-3" type="button" data-bs-toggle="collapse"
                    data-bs-target="#confirmar-<%= i %>" aria-expanded="false" aria-controls="confirmar-<%= i %>">
                Registrar asistencia
            </button>
            <div class="collapse" id="confirmar-<%= i %>">
                <form class="ev-mconfirmar" method="post" action="<%= ctx %>/movil/asistencia">
                    <input type="hidden" name="edicion" value="<%= Texto.escapar(r.getNombreEdicion()) %>">
                    <p class="mb-2">¿Confirmás que asististe a <b><%= Texto.escapar(r.getNombreEdicion()) %></b>? No se puede deshacer.</p>
                    <div class="d-flex gap-2">
                        <button class="btn btn-accent flex-fill" type="submit">Sí, registrar</button>
                        <button class="btn btn-outline-secondary flex-fill" type="button" data-bs-toggle="collapse"
                                data-bs-target="#confirmar-<%= i %>">Cancelar</button>
                    </div>
                </form>
            </div>
            <% } else if (!r.isAsistio()) { %>
            <%-- Por que no se ofrece: que el asistente no quede sin saber que hacer. --%>
            <p class="ev-mnota text-start mt-2 mb-0"><%= motivo(ed) %></p>
            <% } %>
        </article>
        <% } %>
    </main>
    <script src="<%= ctx %>/assets/vendor/bootstrap/bootstrap.bundle.min.js"></script>
</body>
</html>
<%!
    /**
     * Por que no se puede registrar la asistencia, con las mismas reglas que
     * aplica el Central: edicion Aceptada (no archivada) que ya empezo.
     */
    private static String motivo(DTEdicionCompleto ed) {
        if (ed == null || ed.getEstado() == servicios.EstadoEdicion.ARCHIVADA) {
            return "La edición está archivada: ya no admite registrar la asistencia.";
        }
        if (ed.getEstado() != servicios.EstadoEdicion.ACEPTADA) {
            return "La edición todavía no está aceptada.";
        }
        if (ed.getFechaIni() != null) {
            return "La asistencia se puede registrar desde el " + Texto.fecha(ed.getFechaIni()) + ".";
        }
        return "Todavía no se puede registrar la asistencia.";
    }
%>
