package servlets;

import jakarta.servlet.http.HttpServletRequest;
import servicios.DTUsuario;
import servicios.TipoUsuario;

/**
 * Que es quien tiene la sesion iniciada: asistente u organizador.
 *
 * El DTUsuario que genera wsimport solo trae datos, no metodos como esAsistente(), pero
 * incluye el dato "tipo". La sesion guarda ese DTUsuario tal como llego del Central al
 * iniciar sesion (SesionWeb), asi que el rol se lee de ahi sin otra llamada al Central: el
 * rol de un usuario no cambia.
 */
final class Roles {

    private Roles() {
    }

    /** El rol de quien tiene la sesion iniciada, o null si es un visitante. */
    static TipoUsuario deLaSesion(HttpServletRequest request) {
        DTUsuario usuario = SesionWeb.usuario(request);
        return usuario == null ? null : usuario.getTipo();
    }
}
