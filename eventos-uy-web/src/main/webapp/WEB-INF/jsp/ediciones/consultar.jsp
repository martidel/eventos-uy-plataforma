<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="servicios.DTEdicionCompleto" %>
<%@ page import="servicios.DTPatrocinio" %>
<%@ page import="servicios.DTRegistro" %>
<%@ page import="servicios.DTTipoRegistro" %>
<%@ page import="servlets.Texto" %>
<%
    // Consulta de Edicion (CU 9): la pagina edicion.html de la Parte 1, ahora
    // con los datos de la base. Lo que llega ya viene recortado por la logica
    // segun quien mira: un visitante no recibe registros ni codigos.
    DTEdicionCompleto ed = (DTEdicionCompleto) request.getAttribute("edicion");
    @SuppressWarnings("unchecked")
    List<DTTipoRegistro> tipos = (List<DTTipoRegistro>) request.getAttribute("tipos");
    @SuppressWarnings("unchecked")
    List<DTPatrocinio> patrocinios = (List<DTPatrocinio>) request.getAttribute("patrocinios");
    @SuppressWarnings("unchecked")
    List<DTRegistro> registros = (List<DTRegistro>) request.getAttribute("registros");
    boolean esSuOrganizador = (Boolean) request.getAttribute("esSuOrganizador");
    boolean puedeRegistrarse = (Boolean) request.getAttribute("puedeRegistrarse");
    boolean eventoActivo = (Boolean) request.getAttribute("eventoActivo");
    boolean puedeAgregar = (Boolean) request.getAttribute("puedeAgregar");
    boolean puedeArchivar = (Boolean) request.getAttribute("puedeArchivar");
    // Solo llega si quien mira es un asistente registrado en esta edicion.
    DTRegistro miRegistro = (DTRegistro) request.getAttribute("miRegistro");
    // La direccion del reproductor (embed/...), o null si la edicion no tiene video.
    String video = (String) request.getAttribute("video");
    String ctx = request.getContextPath();

    String nombreUrl = Texto.paraUrl(ed.getNombre());
    String estado = ed.getEstado().name().toLowerCase();
    String estadoTexto = estado.substring(0, 1).toUpperCase() + estado.substring(1);
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabeza.jsp" />
    <title><%= Texto.escapar(ed.getNombre()) %> · eventos.uy</title>
</head>
<body>
    <jsp:include page="/WEB-INF/jsp/plantilla/cabezal.jsp" />
    <main class="container">
        <section class="ev-pagehead">
            <% if (ed.getNombreEvento() != null && eventoActivo) { %>
            <a class="ev-back" href="<%= ctx %>/evento?nombre=<%= Texto.paraUrl(ed.getNombreEvento()) %>">&larr; <%= Texto.escapar(ed.getNombreEvento()) %></a>
            <% } else if (ed.getNombreEvento() != null) { %>
            <%-- Su evento ya finalizo: la consulta del evento ya no existe, asi
                 que no se enlaza (seria una pagina "no encontrada"). --%>
            <a class="ev-back" href="<%= ctx %>/eventos">&larr; Volver a la cartelera</a>
            <span class="ev-rowmeta ms-2">El evento <%= Texto.escapar(ed.getNombreEvento()) %> ya finalizó.</span>
            <% } else { %>
            <a class="ev-back" href="<%= ctx %>/eventos">&larr; Volver a la cartelera</a>
            <% } %>
        </section>
        <jsp:include page="/WEB-INF/jsp/plantilla/aviso.jsp" />

        <div class="row g-4">
            <div class="col-12 col-lg-5">
                <%-- La letra pide la imagen "si tiene"; si no, el poster de color. --%>
                <% if (ed.isTieneImagen()) { %>
                <img class="img-fluid rounded"
                     src="<%= ctx %>/imagen?tipoEntidad=edicion&amp;clave=<%= nombreUrl %>"
                     alt="Imagen de la edición <%= Texto.escapar(ed.getNombre()) %>">
                <% } else { %>
                <div class="ev-poster ev-poster--paper" style="aspect-ratio:4/3;border-radius:4px;">
                    <div class="ev-poster-top"><span><%= Texto.escapar(ed.getCiudad()) %> · <%= Texto.fecha(ed.getFechaIni()) %></span></div>
                    <div class="ev-poster-title" style="font-size:2.4rem;"><%= Texto.escapar(ed.getNombre()) %></div>
                </div>
                <% } %>
            </div>

            <div class="col-12 col-lg-7">
                <p class="ev-kicker">Edición</p>
                <h1 class="ev-pagetitle mb-2"><%= Texto.escapar(ed.getNombre()) %></h1>
                <p class="mb-3"><span class="ev-estado ev-estado--<%= estado %>"><%= estadoTexto %></span></p>
                <dl class="ev-detail">
                    <dt>Ciudad</dt><dd><%= Texto.escapar(ed.getCiudad()) %></dd>
                    <dt>País</dt><dd><%= Texto.escapar(ed.getPais()) %></dd>
                    <dt>Sigla</dt><dd><%= Texto.escapar(ed.getSigla()) %></dd>
                    <dt>Inicio</dt><dd><%= Texto.fecha(ed.getFechaIni()) %></dd>
                    <dt>Fin</dt><dd><%= Texto.fecha(ed.getFechaFin()) %></dd>
                    <dt>Alta</dt><dd><%= Texto.fecha(ed.getFechaAlta()) %></dd>
                    <dt>Organizador</dt>
                    <dd><a href="<%= ctx %>/perfil?nickname=<%= Texto.paraUrl(ed.getOrganizador().getNickname()) %>&amp;desdeEdicion=<%= nombreUrl %>"><%= Texto.escapar(ed.getOrganizador().getNombre()) %></a></dd>
                </dl>
                <% if (puedeRegistrarse) { %>
                <div class="d-flex gap-2 mt-3">
                    <a class="btn btn-accent" href="<%= ctx %>/registro/alta?edicion=<%= nombreUrl %>">Registrarme</a>
                </div>
                <% } %>
                <%-- Figura 4 de la letra: el organizador la archiva desde aca cuando ya
                     termino. No se puede deshacer, por eso se pide confirmar. --%>
                <% if (puedeArchivar) { %>
                <form class="mt-3" method="post" action="<%= ctx %>/edicion/archivar"
                      onsubmit="return confirm('¿Archivar la edición <%= Texto.escapar(ed.getNombre()).replace("'", "\\'") %>? Deja de aparecer en los listados y no se puede deshacer.');">
                    <input type="hidden" name="nombre" value="<%= Texto.escapar(ed.getNombre()) %>">
                    <input type="hidden" name="desde" value="edicion">
                    <button class="btn btn-outline-secondary btn-sm" type="submit">Archivar edición</button>
                </form>
                <% } %>
            </div>
        </div>

        <%-- Video de YouTube (letra, 7.4): el organizador cargo la direccion de
             siempre (watch?v=...) y aca se muestra con el reproductor embebido. --%>
        <% if (video != null) { %>
        <div class="ev-section">Video</div>
        <div class="ratio ratio-16x9 ev-video">
            <iframe src="<%= Texto.escapar(video) %>"
                    title="Video de <%= Texto.escapar(ed.getNombre()) %>"
                    loading="lazy" referrerpolicy="strict-origin-when-cross-origin"
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                    allowfullscreen></iframe>
        </div>
        <% } %>

        <% if (miRegistro != null) { %>
        <div class="ev-section">Mi registro</div>
        <dl class="ev-detail mb-3">
            <dt>Tipo de registro</dt>
            <dd><a href="<%= ctx %>/tipo-registro?edicion=<%= nombreUrl %>&amp;nombre=<%= Texto.paraUrl(miRegistro.getTipoRegistro()) %>"><%= Texto.escapar(miRegistro.getTipoRegistro()) %></a></dd>
            <dt>Fecha de registro</dt><dd><%= Texto.fecha(miRegistro.getFechaRegistro()) %></dd>
            <dt>Costo</dt>
            <dd><%= (miRegistro.getCosto() == null || miRegistro.getCosto() == 0) ? "Sin cargo" : Texto.importe(miRegistro.getCosto()) %></dd>
            <dt>Código de patrocinio</dt><dd><%= miRegistro.isUsoCodigo() ? "Sí" : "No utilizó" %></dd>
            <dt>Asistencia</dt><dd><%= miRegistro.isAsistio() ? "Registrada" : "Todavía no registrada" %></dd>
        </dl>
        <div class="d-flex flex-wrap gap-2 mb-4">
            <a class="btn btn-outline-secondary btn-sm" href="<%= ctx %>/registro?edicion=<%= nombreUrl %>&amp;asistente=<%= Texto.paraUrl(miRegistro.getNickname()) %>">Ver mi registro</a>
            <%-- La constancia (letra, 6.2): solo existe una vez registrada la asistencia. --%>
            <% if (miRegistro.isAsistio()) { %>
            <a class="btn btn-accent btn-sm" href="<%= ctx %>/registro/constancia?edicion=<%= nombreUrl %>">Descargar constancia (PDF)</a>
            <% } %>
        </div>
        <% } %>

        <div class="ev-section">Tipos de registro</div>
        <% if (tipos.isEmpty()) { %>
        <p class="text-secondary">Esta edición todavía no tiene tipos de registro.</p>
        <% } %>
        <% for (DTTipoRegistro t : tipos) { %>
        <a class="ev-row" href="<%= ctx %>/tipo-registro?edicion=<%= nombreUrl %>&amp;nombre=<%= Texto.paraUrl(t.getNombre()) %>">
            <span class="ev-rowname"><%= Texto.escapar(t.getNombre()) %></span>
            <span class="ev-rowmeta"><%= Texto.importe(t.getCosto()) %> · cupo <%= t.getCupo() %></span>
        </a>
        <% } %>
        <%-- No a una edicion archivada ni de un evento finalizado (ver ConsultarEdicion). --%>
        <% if (puedeAgregar) { %>
        <a class="ev-back d-inline-block mt-2" href="<%= ctx %>/tipo-registro/alta?edicion=<%= nombreUrl %>">+ Agregar tipo de registro</a>
        <% } %>

        <div class="ev-section">Patrocinios</div>
        <% if (patrocinios.isEmpty()) { %>
        <p class="text-secondary">Esta edición todavía no tiene patrocinios.</p>
        <% } %>
        <% for (DTPatrocinio p : patrocinios) { %>
        <a class="ev-row" href="<%= ctx %>/patrocinio?edicion=<%= nombreUrl %>&amp;institucion=<%= Texto.paraUrl(p.getInstitucion()) %>">
            <span class="ev-rowname"><%= Texto.escapar(p.getInstitucion()) %></span>
            <span class="ev-rowmeta"><%= Texto.escapar(p.getNivel()) %></span>
        </a>
        <% } %>
        <% if (puedeAgregar) { %>
        <a class="ev-back d-inline-block mt-2" href="<%= ctx %>/patrocinio/alta?edicion=<%= nombreUrl %>">+ Agregar patrocinio</a>
        <% } %>

        <%-- Los registros solo le llegan a su organizador. --%>
        <% if (esSuOrganizador) { %>
        <div class="ev-section">Registros</div>
            <% if (registros.isEmpty()) { %>
        <p class="text-secondary">Todavía nadie se registró a esta edición.</p>
            <% } %>
            <% for (DTRegistro r : registros) { %>
        <a class="ev-row" href="<%= ctx %>/registro?edicion=<%= nombreUrl %>&amp;asistente=<%= Texto.paraUrl(r.getNickname()) %>">
            <span>
                <span class="ev-rowname">@<%= Texto.escapar(r.getNickname()) %></span><br>
                <span class="ev-rowmeta"><%= Texto.escapar(r.getTipoRegistro()) %> · <%= Texto.fecha(r.getFechaRegistro()) %><%= r.isUsoCodigo() ? " · con código de patrocinio" : "" %><%-- El organizador necesita saber quien no asistio. --%><%= r.isAsistio() ? " · asistió" : " · sin asistencia" %></span>
            </span>
            <span class="ev-estado"><%= Texto.importe(r.getCosto()) %></span>
        </a>
            <% } %>
        <% } %>
    </main>
    <jsp:include page="/WEB-INF/jsp/plantilla/pie.jsp" />
</body>
</html>
