package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTEdicionEvento;
import servicios.DTRegistro;
import servicios.DTUsuario;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;

/**
 * Consulta de Usuario (CU 4):
 *
 *   /perfil?nickname=vale23   el perfil de esa persona
 *   /perfil                   el propio, si hay sesion iniciada
 *
 * Opcional, solo para el enlace de vuelta: &desdeEdicion=JIAP+2026 o &desdeRegistro=JIAP+2026.
 *
 * El servlet no decide que se puede ver: le pasa a la logica quien pregunta y ella devuelve lo
 * que corresponde, para que no haya reglas de negocio metidas en el controlador.
 */
@WebServlet("/perfil")
public class Perfil extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String solicitante = SesionWeb.solicitante(request);

        // Sin nickname en la direccion se muestra el propio, que es lo que
        // hace falta para el boton "Mi perfil" del cabezal.
        String nickname = request.getParameter("nickname");
        if (nickname == null || nickname.isBlank()) {
            nickname = solicitante;
        }
        if (nickname == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        try {
            Publicador central = ClienteCentral.servicio();
            DTUsuario perfil = central.consultarUsuario(nickname, solicitante);

            request.setAttribute("perfil", perfil);
            request.setAttribute("esPropio", perfil.getNickname().equals(solicitante));

            List<DTUsuario> seguidores = new ArrayList<>(central.listarSeguidores(nickname));
            seguidores.sort(Comparator.comparing(DTUsuario::getNickname,
                    String.CASE_INSENSITIVE_ORDER));
            request.setAttribute("seguidores", seguidores);

            List<DTUsuario> seguidos = new ArrayList<>(central.listarSeguidos(nickname));
            seguidos.sort(Comparator.comparing(DTUsuario::getNickname,
                    String.CASE_INSENSITIVE_ORDER));
            request.setAttribute("seguidos", seguidos);

            // El boton se decide con los datos que devolvio el Central: la
            // JSP solo dibuja el estado y el POST vuelve a validar la regla.
            if (solicitante != null && !perfil.getNickname().equals(solicitante)) {
                boolean loSigue = central.listarSeguidos(solicitante).stream()
                        .anyMatch(usuario -> perfil.getNickname().equals(usuario.getNickname()));
                request.setAttribute("loSigue", loSigue);
            }

            if (perfil instanceof servicios.DTOrganizador) {
                List<DTEdicionEvento> ediciones =
                        new ArrayList<>(central.listarEdicionesDeOrganizador(nickname, solicitante));
                ediciones.sort(Comparator.comparing(DTEdicionEvento::getNombre,
                        String.CASE_INSENSITIVE_ORDER));
                request.setAttribute("ediciones", ediciones);
            } else {
                List<DTRegistro> registros =
                        new ArrayList<>(central.listarRegistrosDeAsistente(nickname, solicitante));
                registros.sort(Comparator.comparing(DTRegistro::getNombreEdicion,
                        String.CASE_INSENSITIVE_ORDER));
                request.setAttribute("registros", registros);
            }

            // Vuelve de haber guardado los cambios: el aviso no puede viajar
            // en el request porque hubo un redirect en el medio, asi que
            // viaja como marca en la direccion.
            if (request.getParameter("guardado") != null) {
                request.setAttribute("aviso", "Tus datos quedaron guardados.");
            }
            if (request.getParameter("seguimiento") != null) {
                request.setAttribute("aviso", "El seguimiento se actualizó.");
            }
            if (request.getParameter("error") != null) {
                request.setAttribute("error", request.getParameter("error"));
            }

            // De donde se llego, para que el enlace de arriba vuelva ahi.
            // El mismo organizador aparece en varias ediciones, asi que la
            // pagina sola no puede saberlo: se lo dice quien la enlaza. Los
            // dos traen el nombre de una edicion y se excluyen entre si.
            // Si no viene ninguno, se vuelve a la cartelera.
            request.setAttribute("desdeEdicion", request.getParameter("desdeEdicion"));
            request.setAttribute("desdeRegistro", request.getParameter("desdeRegistro"));

            request.setAttribute("titulo", perfil.getNombre());
            Paginas.forward(request, response, Paginas.PERFIL);

        } catch (ReglaNegocioException_Exception noExiste) {
            Paginas.noEncontrada(request, response, noExiste.getMessage());
        }
    }
}
