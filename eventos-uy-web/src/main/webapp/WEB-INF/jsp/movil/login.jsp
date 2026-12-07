<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="servlets.Texto" %>
<%
    // Inicio de sesion del celular (letra, 6.3 y 7.3.1): la pagina inicial de
    // /movil. La atiende el mismo servlet que el de escritorio (IniciarSesion),
    // que ademas rechaza a los organizadores cuando el pedido viene de aca.
    String identificador = (String) request.getAttribute("identificador");
    String ctx = request.getContextPath();
%>
<!doctype html>
<html lang="es">
<head>
    <jsp:include page="/WEB-INF/jsp/movil/plantilla/cabeza.jsp" />
    <title>Inicio de sesión · eventos.uy</title>
</head>
<body class="ev-mbody">
    <main class="ev-mlogin">
        <div class="ev-mlogo" aria-hidden="true">
            <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3.5" y="5" width="17" height="15" rx="2.5"/><path d="M3.5 10h17M8 3v4M16 3v4"/><circle cx="16" cy="15" r="1.3" fill="currentColor" stroke="none"/></svg>
        </div>
        <h1 class="ev-brand">eventos<span>.uy</span></h1>
        <p class="ev-msub">Acceso para asistentes</p>

        <jsp:include page="/WEB-INF/jsp/plantilla/aviso.jsp" />

        <form class="ev-form" id="form-login" method="post" action="<%= ctx %>/movil/iniciar-sesion">
            <div class="mb-3">
                <label class="form-label" for="identificador">Nickname o correo</label>
                <input class="form-control form-control-lg" id="identificador" name="identificador" type="text"
                       autocomplete="username" autocapitalize="none" required
                       value="<%= identificador == null ? "" : Texto.escapar(identificador) %>">
            </div>
            <div class="mb-4">
                <label class="form-label" for="password">Contraseña</label>
                <input class="form-control form-control-lg" id="password" name="password" type="password"
                       autocomplete="current-password" required>
            </div>
            <button class="btn btn-accent btn-lg" type="submit">Iniciar sesión</button>
            <%-- Letra, 6.3: si los datos no sirven, se pueden reingresar o cancelar. --%>
            <a class="btn btn-link ev-mcancel" href="<%= ctx %>/movil">Cancelar</a>
        </form>

        <p class="ev-mnota">Solo los asistentes pueden iniciar sesión desde el celular.</p>

        <details class="ev-mprueba">
            <summary>Usuarios de prueba</summary>
            <ul>
                <li><code>vale23</code> / <code>Vale2026!</code></li>
                <li><code>jperez</code> / <code>Juan2026!</code></li>
                <li><code>lgomez</code> / <code>Lucia2026!</code></li>
            </ul>
        </details>
    </main>
    <script src="<%= ctx %>/assets/js/validacion.js"></script>
</body>
</html>
