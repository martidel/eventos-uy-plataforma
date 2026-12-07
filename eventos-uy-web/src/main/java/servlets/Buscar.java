package servlets;

import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTEdicionEvento;
import servicios.DTEvento;
import servicios.OrdenBusqueda;
import servicios.Publicador;

/**
 * Busqueda del cabezal (letra, 7.8): eventos y ediciones cuyo nombre o descripcion contienen
 * el texto, sin distinguir mayusculas; con el cuadro vacio se listan todos.
 *
 *   /buscar?q=montevideo                 por fecha de alta (orden por defecto)
 *   /buscar?q=montevideo&orden=az        alfabetico (o orden=za, al reves)
 *   /buscar?q=montevideo&tipo=eventos    solo eventos (o tipo=ediciones)
 *
 * Que se encuentra lo decide el Central: deja afuera los eventos finalizados y las ediciones
 * no Aceptadas. Devuelve dos listas ya ordenadas, que aca solo se intercalan para mostrarlas juntas.
 */
@WebServlet("/buscar")
public class Buscar extends HttpServlet {

    private static final Locale ESPANOL = Locale.of("es");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Los parametros. Un orden o un tipo que no existe es el de por defecto.
        String texto = request.getParameter("q") == null ? "" : request.getParameter("q").trim();
        String orden = switch (String.valueOf(request.getParameter("orden"))) {
            case "az", "za" -> request.getParameter("orden");
            default -> "fecha";
        };
        String tipo = switch (String.valueOf(request.getParameter("tipo"))) {
            case "eventos", "ediciones" -> request.getParameter("tipo");
            default -> "todos";
        };
        OrdenBusqueda ordenCentral = switch (orden) {
            case "az" -> OrdenBusqueda.ALFABETICO_ASC;
            case "za" -> OrdenBusqueda.ALFABETICO_DESC;
            default -> OrdenBusqueda.FECHA_ALTA;
        };

        // 2 y 3. El Central busca y ordena.
        Publicador central = ClienteCentral.servicio();
        List<ResultadoBusqueda> resultados = new ArrayList<>();
        if (!tipo.equals("ediciones")) {
            for (DTEvento e : central.buscarEventos(texto, ordenCentral)) {
                resultados.add(ResultadoBusqueda.de(e));
            }
        }
        if (!tipo.equals("eventos")) {
            for (DTEdicionEvento ed : central.buscarEdiciones(texto, ordenCentral)) {
                resultados.add(ResultadoBusqueda.de(ed));
            }
        }
        resultados.sort(comparador(orden));

        // 4. Todo al request.
        request.setAttribute("resultados", resultados);
        request.setAttribute("texto", texto);
        request.setAttribute("orden", orden);
        request.setAttribute("tipo", tipo);

        // 5 y 6. La vista.
        Paginas.forward(request, response, Paginas.BUSQUEDA);
    }

    /**
     * El mismo criterio que usa el Central, para intercalar las dos listas:
     * por fecha, los mas nuevos primero y, si empatan, por nombre; los nombres
     * con un Collator en espanol, para que la Ñ y las tildes queden en su lugar.
     */
    private static Comparator<ResultadoBusqueda> comparador(String orden) {
        Comparator<ResultadoBusqueda> porNombre =
                Comparator.comparing(ResultadoBusqueda::getNombre, Collator.getInstance(ESPANOL));
        return switch (orden) {
            case "az" -> porNombre;
            case "za" -> porNombre.reversed();
            default -> Comparator.comparing(ResultadoBusqueda::getAlta,
                            Comparator.nullsLast(Texto.ORDEN_FECHA.reversed()))
                    .thenComparing(porNombre);
        };
    }
}
