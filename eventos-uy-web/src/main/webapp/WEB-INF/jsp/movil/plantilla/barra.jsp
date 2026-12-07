<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="servicios.DTAsistente" %>
<%@ page import="servicios.DTUsuario" %>
<%@ page import="servlets.SesionWeb" %>
<%@ page import="servlets.Texto" %>
<%
    // Barra del sitio para celular (letra, 7.3.2): las cuatro opciones de los
    // casos de uso del celular, detras del icono de menu. La pagina que la
    // incluye dice en "seccion" cual marcar (eventos, registros o asistencia).
    DTUsuario yo = SesionWeb.usuario(request);
    String ctx = request.getContextPath();
    String seccion = (String) request.getAttribute("seccion");
    String nombre = yo instanceof DTAsistente a && a.getApellido() != null
            ? yo.getNombre() + " " + a.getApellido() : yo.getNombre();
%>
<header class="ev-mbar">
    <nav class="navbar container">
        <a class="ev-brand" href="<%= ctx %>/movil/eventos">eventos<span>.uy</span></a>
        <button class="ev-mbar-btn" type="button" data-bs-toggle="collapse"
                data-bs-target="#ev-menu-movil" aria-controls="ev-menu-movil"
                aria-expanded="false" aria-label="Abrir el menú">
            <svg width="22" height="22" viewBox="0 0 22 22" aria-hidden="true"><path d="M3 6h16M3 11h16M3 16h16" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>
        </button>
        <div class="collapse navbar-collapse ev-mmenu" id="ev-menu-movil">
            <div class="ev-muser">
                <span class="ev-mava" aria-hidden="true"><%= Texto.escapar(yo.getNombre().substring(0, 1).toUpperCase()) %></span>
                <span>
                    <strong><%= Texto.escapar(nombre) %></strong>
                    <small><%= Texto.escapar(yo.getNickname()) %> · Asistente</small>
                </span>
            </div>
            <ul class="navbar-nav">
                <li><a class="nav-link<%= "eventos".equals(seccion) ? " active" : "" %>" href="<%= ctx %>/movil/eventos">Consulta de edición</a></li>
                <li><a class="nav-link<%= "registros".equals(seccion) ? " active" : "" %>" href="<%= ctx %>/movil/registros">Mis registros</a></li>
                <li><a class="nav-link<%= "asistencia".equals(seccion) ? " active" : "" %>" href="<%= ctx %>/movil/asistencia">Registrar asistencia</a></li>
                <li>
                    <%-- Por POST, como en escritorio: cerrar la sesion cambia algo. --%>
                    <form method="post" action="<%= ctx %>/movil/cerrar-sesion">
                        <button class="nav-link" type="submit">Cerrar sesión</button>
                    </form>
                </li>
            </ul>
        </div>
    </nav>
</header>
