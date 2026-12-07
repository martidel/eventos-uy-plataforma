<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTUsuario" %>
<%@ page import="servlets.SesionWeb" %>
<%@ page import="servlets.Texto" %>
<%
    // Lo que en la Parte 1 armaba cabezal.js con JavaScript, ahora llega armado
    // desde el servidor. El rol sale de la sesion (SesionWeb), no del navegador.
    // DTUsuario es el de "servicios" (wsimport): solo trae datos, por eso el rol
    // se pregunta con SesionWeb.esOrganizador y no con un metodo del DT.
    DTUsuario actual = SesionWeb.usuario(request);
    boolean organizador = SesionWeb.esOrganizador(request);
    String ctx = request.getContextPath();

    // La tira de categorias solo aparece donde sirve para filtrar: la cartelera.
    // Es la unica pagina cuyo servlet deja "categorias" en el request.
    @SuppressWarnings("unchecked")
    List<String> categorias = (List<String>) request.getAttribute("categorias");
    String categoriaActiva = (String) request.getAttribute("categoriaActiva");

    // En la pagina de resultados el cuadro sigue mostrando lo que se busco.
    String textoBuscado = request.getParameter("q");
%>
<header class="ev-header">
    <div class="container">
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-2 py-2">
            <a href="<%= ctx %>/eventos" class="ev-brand">eventos<span>.uy</span></a>
            <%-- Con la sesion iniciada, en pantallas angostas (celular) los enlaces
                 no entran al lado del logo y el cabezal quedaba en tres renglones.
                 Ahi se esconden detras de este boton, que en computadora no se ve
                 (custom.css). Sin sesion no hace falta: "Iniciar sesion" y
                 "Registrarse" entran al lado del logo. --%>
            <% if (actual != null) { %>
            <button class="ev-menu-btn btn btn-outline-secondary btn-sm" id="ev-menu-btn" type="button"
                    aria-expanded="false" aria-controls="ev-nav">
                <span><%= Texto.escapar(actual.getNickname()) %></span>
                <svg width="16" height="16" viewBox="0 0 16 16" aria-hidden="true"><path d="M2 4h12M2 8h12M2 12h12" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>
            </button>
            <% } %>
            <%-- Busqueda (letra, 7.8): va en el cabezal de todas las paginas. Con el
                 cuadro vacio se listan todos los eventos y ediciones. --%>
            <form class="ev-search" role="search" action="<%= ctx %>/buscar" method="get">
                <label class="visually-hidden" for="ev-buscar">Buscar eventos y ediciones</label>
                <input class="form-control form-control-sm" id="ev-buscar" name="q" type="search"
                       placeholder="Buscar eventos y ediciones" maxlength="100"
                       value="<%= Texto.escapar(textoBuscado) %>">
                <button class="btn btn-outline-secondary btn-sm" type="submit">Buscar</button>
            </form>
            <nav class="ev-nav" id="ev-nav" aria-label="Sesión">
            <% if (actual == null) { %>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/iniciar-sesion">Iniciar sesión</a>
                <a class="btn btn-accent btn-sm" href="<%= ctx %>/registrarse">Registrarse</a>
            <% } else { %>
                <% if (organizador) { %>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/evento/alta">Alta de evento</a>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/edicion/alta">Alta de edición</a>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/eventos/finalizables">Finalizar eventos</a>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/ediciones/archivables">Archivar ediciones</a>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/institucion/alta">Alta de institución</a>
                <% } %>
                <a class="btn btn-link btn-sm text-decoration-none text-secondary px-1" href="<%= ctx %>/registro"><%= organizador ? "Registros" : "Mis registros" %></a>
                <span class="ev-who"><%= Texto.escapar(actual.getNickname()) %><small><%= organizador ? "Organizador" : "Asistente" %></small></span>
                <a class="btn btn-outline-secondary btn-sm" href="<%= ctx %>/perfil?nickname=<%= Texto.paraUrl(actual.getNickname()) %>">Mi perfil</a>
                <%-- Salir va por POST y no por un enlace, porque cambia algo: cierra la sesion. --%>
                <form action="<%= ctx %>/cerrar-sesion" method="post" class="d-inline">
                    <button class="btn btn-link btn-sm text-decoration-none text-secondary px-1" type="submit">Salir</button>
                </form>
            <% } %>
            </nav>
        </div>
    </div>
    <% if (actual != null) { %>
    <script>
        // Abre y cierra el menu en el celular. Solo cambia una clase del cabezal:
        // lo que se muestra o no lo decide custom.css.
        document.getElementById("ev-menu-btn").addEventListener("click", function () {
            var abierto = this.closest(".ev-header").classList.toggle("menu-abierto");
            this.setAttribute("aria-expanded", abierto);
        });
    </script>
    <% } %>
</header>
<% if (categorias != null && !categorias.isEmpty()) { %>
<nav class="ev-catbar" aria-label="Categorías">
    <div class="container">
        <a class="ev-chip<%= categoriaActiva == null ? " active" : "" %>" href="<%= ctx %>/eventos">Todos</a>
        <% for (String c : categorias) { %>
        <a class="ev-chip<%= c.equals(categoriaActiva) ? " active" : "" %>" href="<%= ctx %>/eventos?cat=<%= Texto.paraUrl(c) %>"><%= Texto.escapar(c) %></a>
        <% } %>
    </div>
</nav>
<% } %>
