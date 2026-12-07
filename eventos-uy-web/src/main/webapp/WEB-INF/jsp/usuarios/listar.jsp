<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTUsuario" %>
<%@ page import="servicios.TipoUsuario" %>
<%@ page import="servlets.Texto" %>
<%
    // El listado de usuarios (CU 4). La letra: «El sistema muestra la lista de
    // usuarios y quien consulta elige uno». Lo ve cualquiera, con sesion o sin
    // ella; lo que cambia segun quien mire es el perfil al que se entra, y eso
    // lo decide el Servidor Central, no esta pagina.
    //
    // La JSP solo dibuja: la lista ya viene ordenada desde el servlet.
    // DTUsuario es el de "servicios" (wsimport): solo trae datos. El booleano
    // se lee con isTieneImagen() y el rol con getTipo().
    @SuppressWarnings("unchecked")
    List<DTUsuario> usuarios = (List<DTUsuario>) request.getAttribute("usuarios");
    String ctx = request.getContextPath();
    // Quien tiene la sesion (null si es un visitante) y a quienes ya sigue.
    String yo = (String) request.getAttribute("yo");
    @SuppressWarnings("unchecked")
    java.util.Set<String> seguidos = (java.util.Set<String>) request.getAttribute("seguidos");
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
    <title>Usuarios · eventos.uy</title>
</head>
<body>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabezal.jsp" />
    <main class="container pt-4">
        <h1 class="visually-hidden">Usuarios de eventos.uy</h1>
        <jsp:include page="/WEB-INF/jsp/plantilla/aviso.jsp" />

        <%-- El mismo par que en la cartelera, al reves: aca el enlace es el
             que lleva de vuelta a los eventos. --%>
        <div class="ev-section d-flex justify-content-between align-items-center">
            <a class="ev-back" href="<%= ctx %>/eventos">&larr; Eventos</a>
            <span>Usuarios</span>
        </div>

        <% if (usuarios == null || usuarios.isEmpty()) { %>
        <p class="text-secondary">Todavía no hay usuarios registrados.</p>
        <% } else { %>
        <p class="ev-fnote"><b><%= usuarios.size() %></b> usuario(s) registrado(s)</p>

        <div class="mb-5">
            <% for (DTUsuario u : usuarios) {
                   String nickUrl = Texto.paraUrl(u.getNickname());
                   boolean loSigo = seguidos != null && seguidos.contains(u.getNickname()); %>
            <%-- Fila: el enlace al perfil y, con sesion, el boton de seguir (letra,
                 6.2: el caso de uso se activa tambien desde los listados). El
                 formulario va al lado del enlace y no adentro: un form no puede
                 estar dentro de un <a>. --%>
            <div class="d-flex align-items-center gap-2">
            <a class="ev-row flex-grow-1" href="<%= ctx %>/perfil?nickname=<%= nickUrl %>">
                <span class="d-flex align-items-center gap-3">
                    <%-- La imagen la sirve el servlet /imagen; si no tiene, va la inicial. --%>
                    <% if (u.isTieneImagen()) { %>
                    <img class="ev-ava" alt=""
                         src="<%= ctx %>/imagen?tipoEntidad=usuario&amp;clave=<%= nickUrl %>">
                    <% } else { %>
                    <span class="ev-ava"><%= Texto.escapar(u.getNombre().substring(0, 1).toUpperCase()) %></span>
                    <% } %>
                    <span>
                        <span class="ev-rowname"><%= Texto.escapar(u.getNombre()) %></span><br>
                        <span class="ev-rowmeta">@<%= Texto.escapar(u.getNickname()) %></span>
                    </span>
                </span>
                <span class="ev-estado"><%= u.getTipo() == TipoUsuario.ORGANIZADOR ? "Organizador" : "Asistente" %></span>
            </a>
            <% if (yo != null && !yo.equals(u.getNickname())) { %>
            <form method="post" action="<%= ctx %>/perfil/seguimiento" class="flex-shrink-0">
                <input type="hidden" name="nickname" value="<%= Texto.escapar(u.getNickname()) %>">
                <input type="hidden" name="accion" value="<%= loSigo ? "dejar" : "seguir" %>">
                <input type="hidden" name="volver" value="usuarios">
                <button class="btn btn-sm <%= loSigo ? "btn-outline-secondary" : "btn-primary" %>" type="submit">
                    <%= loSigo ? "Dejar de seguir" : "Seguir" %>
                </button>
            </form>
            <% } %>
            </div>
            <% } %>
        </div>
        <% } %>
    </main>
    <jsp:include page="/WEB-INF/jsp/plantilla/pie.jsp" />
</body>
</html>
