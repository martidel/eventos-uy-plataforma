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
import servicios.DTCategoria;
import servicios.DTEvento;
import servicios.Publicador;

/**
 * La cartelera de eventos, con el filtro por categoria (CU 7):
 *
 *   /eventos             la cartelera completa
 *   /eventos?cat=Cultura solo los eventos de esa categoria
 *
 * Recibe la peticion, le pide los datos al Servidor Central con ClienteCentral.servicio()
 * (en cada pedido, sin guardarlo en un campo: asi el servlet se crea aunque el Central este
 * apagado), los deja en el request y elige la JSP. Si el Central no responde, web.xml muestra
 * la pagina de "servicio no disponible".
 */
@WebServlet({"/eventos", "/movil/eventos"})
public class ListarEventos extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // En el celular es el primer paso de Consulta de Edicion, solo para asistentes.
        if (Paginas.celularSinAsistente(request, response)) {
            return;
        }

        Publicador central = ClienteCentral.servicio();

        // 1. Los parametros: la categoria elegida en la tira del cabezal, si hay.
        String categoria = request.getParameter("cat");
        if (categoria != null && categoria.isBlank()) {
            categoria = null;
        }

        // 2 y 3. El Central filtra; con null devuelve todos.
        List<DTEvento> eventos = new ArrayList<>(central.listarEventos(categoria));

        // El orden es de presentacion, no una regla de negocio: por eso va aca.
        eventos.sort(Comparator.comparing(DTEvento::getNombre, String.CASE_INSENSITIVE_ORDER));

        // 4. Se deja todo en el request para la JSP.
        request.setAttribute("eventos", eventos);
        request.setAttribute("categoriaActiva", categoria);
        request.setAttribute("categorias", nombresDeCategorias(central));
        request.setAttribute("titulo", categoria == null ? "Cartelera" : categoria);

        // 5 y 6. Se elige la vista y se le pasa el control.
        Paginas.forward(request, response, Paginas.EVENTOS);
    }

    /**
     * Los nombres para la tira de categorias del cabezal. La JSP no puede
     * consultarlos ella misma: en MVC la vista solo muestra lo que le dejan.
     */
    private static List<String> nombresDeCategorias(Publicador central) {
        List<String> nombres = new ArrayList<>();
        for (DTCategoria c : central.listarCategorias()) {
            nombres.add(c.getNombre());
        }
        nombres.sort(String.CASE_INSENSITIVE_ORDER);
        return nombres;
    }
}
