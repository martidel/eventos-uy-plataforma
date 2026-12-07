package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTUsuario;
import servicios.ReglaNegocioException_Exception;

/**
 * El listado de usuarios, primera mitad de Consulta de Usuario (CU 4):
 *
 *   /usuarios   la lista completa
 *
 * Lo ven los tres actores, tambien el visitante sin sesion. Elegir uno y ver su perfil lo
 * resuelve {@link Perfil}. Funciona como {@link ListarEventos}: pide los datos al Central,
 * los deja en el request y elige la JSP.
 */
@WebServlet("/usuarios")
public class ListarUsuarios extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<DTUsuario> usuarios = new ArrayList<>(ClienteCentral.servicio().listarUsuarios());

        // El orden es de presentacion, no una regla de negocio: por eso va aca.
        // Primero por nombre, y a igual nombre por nickname, que es unico, para
        // que la lista no cambie de orden entre una visita y la siguiente.
        usuarios.sort(Comparator
                .comparing(DTUsuario::getNombre, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(DTUsuario::getNickname, String.CASE_INSENSITIVE_ORDER));

        request.setAttribute("usuarios", usuarios);
        request.setAttribute("titulo", "Usuarios");

        // Seguir / Dejar de seguir tambien desde aca (letra, 6.2: "se activa
        // desde los listados de usuarios o desde el perfil"). Hace falta saber a
        // quienes sigue ya quien tiene la sesion, para mostrar el boton que va.
        String yo = SesionWeb.solicitante(request);
        Set<String> seguidos = new HashSet<>();
        if (yo != null) {
            try {
                for (DTUsuario u : ClienteCentral.servicio().listarSeguidos(yo)) {
                    seguidos.add(u.getNickname());
                }
            } catch (ReglaNegocioException_Exception sesionVieja) {
                // El usuario de la sesion ya no existe: la lista se ve igual, sin botones.
                yo = null;
            }
        }
        request.setAttribute("yo", yo);
        request.setAttribute("seguidos", seguidos);
        if (request.getParameter("seguimiento") != null) {
            request.setAttribute("aviso", "Listo: se actualizó a quién seguís.");
        }
        if (request.getParameter("error") != null) {
            request.setAttribute("error", request.getParameter("error"));
        }

        Paginas.forward(request, response, Paginas.USUARIOS);
    }
}
