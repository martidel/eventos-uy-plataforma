package servlets;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTEdicionCompleto;
import servicios.DTPatrocinio;
import servicios.DTRegistro;
import servicios.DTTipoRegistro;
import servicios.EstadoEdicion;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Consulta de Edicion (CU 9): los datos de una edicion, su video si tiene, sus tipos de
 * registro y sus patrocinios; a su organizador le suma los registros, y al asistente
 * registrado el detalle de su registro.
 *
 *   /edicion?nombre=Maratón%202026
 *
 * Quien pregunta cambia lo que se ve, pero lo decide el Central (consultarEdicion recibe al
 * solicitante): una edicion no Aceptada solo la ve su organizador. Este servlet no filtra
 * nada. En el celular (/movil/edicion) muestra lo mismo con el video a todo el ancho.
 */
@WebServlet({"/edicion", "/movil/edicion"})
public class ConsultarEdicion extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (Paginas.celularSinAsistente(request, response)) {
            return;
        }

        Publicador central = ClienteCentral.servicio();

        // 1. El parametro y quien pregunta (null si es un visitante).
        String nombre = request.getParameter("nombre");
        String solicitante = SesionWeb.solicitante(request);

        try {
            // 2 y 3. El Central decide si la puede ver y que le corresponde.
            DTEdicionCompleto edicion = central.consultarEdicion(nombre, solicitante);

            // Orden de presentacion: tipos y patrocinios por nombre, registros por fecha.
            List<DTTipoRegistro> tipos = new ArrayList<>(edicion.getTiposRegistro());
            tipos.sort(Comparator.comparing(DTTipoRegistro::getNombre, String.CASE_INSENSITIVE_ORDER));
            List<DTPatrocinio> patrocinios = new ArrayList<>(edicion.getPatrocinios());
            patrocinios.sort(Comparator.comparing(DTPatrocinio::getInstitucion, String.CASE_INSENSITIVE_ORDER));
            List<DTRegistro> registros = new ArrayList<>(edicion.getRegistros());
            registros.sort(Comparator.comparing(DTRegistro::getFechaRegistro,
                            Comparator.nullsLast(Texto.ORDEN_FECHA))
                    .thenComparing(DTRegistro::getNickname, String.CASE_INSENSITIVE_ORDER));

            // Que botones mostrar. Es solo navegacion: cada pagina de destino
            // vuelve a controlar en el Central si la persona puede hacerlo.
            boolean esSuOrganizador = solicitante != null
                    && solicitante.equals(edicion.getOrganizador().getNickname());
            boolean esAsistente = Roles.deLaSesion(request) == TipoUsuario.ASISTENTE;
            // Letra, CU 9: «Si es un asistente registrado en ella, ve el detalle
            // de su registro». Se busca entre los suyos, que el Central solo le
            // da a el mismo; si ya esta registrado, no se le ofrece registrarse.
            DTRegistro miRegistro = null;
            if (esAsistente) {
                for (DTRegistro r : central.listarRegistrosDeAsistente(solicitante, solicitante)) {
                    if (r.getNombreEdicion().equals(edicion.getNombre())) {
                        miRegistro = r;
                    }
                }
            }
            boolean puedeRegistrarse = esAsistente
                    && edicion.getEstado() == EstadoEdicion.ACEPTADA
                    && miRegistro == null;

            // Si su evento ya finalizo, la pagina no enlaza a el: la consulta
            // del evento diria "no encontrada" (la letra lo saca de los listados).
            boolean eventoActivo = eventoActivo(central, edicion.getNombreEvento());
            // A una edicion archivada (o de un evento finalizado) ya no se le
            // agregan tipos de registro ni patrocinios: no se ofrece.
            boolean puedeAgregar = esSuOrganizador && eventoActivo
                    && edicion.getEstado() != EstadoEdicion.ARCHIVADA;
            // Figura 4 de la letra: el organizador puede archivarla desde aca,
            // con la misma condicion que el Central (Aceptada y ya terminada).
            boolean puedeArchivar = esSuOrganizador
                    && edicion.getEstado() == EstadoEdicion.ACEPTADA
                    && edicion.getFechaFin() != null
                    && LocalDate.of(edicion.getFechaFin().getAnio(), edicion.getFechaFin().getMes(),
                            edicion.getFechaFin().getDia()).isBefore(LocalDate.now());

            // 4. Todo al request.
            request.setAttribute("edicion", edicion);
            request.setAttribute("video", Texto.videoEmbebido(edicion.getUrlVideo()));
            request.setAttribute("tipos", tipos);
            request.setAttribute("patrocinios", patrocinios);
            request.setAttribute("registros", registros);
            request.setAttribute("esSuOrganizador", esSuOrganizador);
            request.setAttribute("puedeRegistrarse", puedeRegistrarse);
            request.setAttribute("miRegistro", miRegistro);
            request.setAttribute("eventoActivo", eventoActivo);
            request.setAttribute("puedeAgregar", puedeAgregar);
            request.setAttribute("puedeArchivar", puedeArchivar);
            if (request.getParameter("archivada") != null) {
                request.setAttribute("aviso", "La edición quedó archivada: ya no aparece en los "
                        + "listados ni en las búsquedas, solo en tu perfil.");
            }
            if (request.getParameter("creada") != null) {
                request.setAttribute("aviso", "La edición se creó. Queda Ingresada hasta que "
                        + "el administrador la acepte; mientras tanto solo la ves vos.");
            }

            // 5 y 6. La vista.
            Paginas.forward(request, response, Paginas.EDICION);

        } catch (ReglaNegocioException_Exception e) {
            // Falta el nombre, no existe o no esta publicada: 404 con el motivo.
            Paginas.noEncontrada(request, response, e.getMessage());
        }
    }

    /** Si el evento se puede consultar: el Central contesta un error si ya finalizo. */
    private static boolean eventoActivo(Publicador central, String nombreEvento) {
        if (nombreEvento == null) {
            return false;
        }
        try {
            central.consultarEvento(nombreEvento);
            return true;
        } catch (ReglaNegocioException_Exception finalizado) {
            return false;
        }
    }
}
