package servlets;

import servicios.DTEdicionEvento;
import servicios.DTEvento;
import servicios.DTFecha;

/**
 * Una fila de la pagina de resultados de la busqueda. Los eventos y las
 * ediciones llegan del Central en dos listas con datos distintos; aca se
 * pasan a una misma forma para mostrarlos juntos, como pide la letra (7.8).
 */
public final class ResultadoBusqueda {

    private final boolean edicion;
    private final String nombre;
    private final String detalle;
    private final DTFecha alta;
    private final String direccion;
    private final String imagen;

    private ResultadoBusqueda(boolean edicion, String nombre, String detalle, DTFecha alta,
                              String direccion, String imagen) {
        this.edicion = edicion;
        this.nombre = nombre;
        this.detalle = detalle;
        this.alta = alta;
        this.direccion = direccion;
        this.imagen = imagen;
    }

    static ResultadoBusqueda de(DTEvento e) {
        String clave = Texto.paraUrl(e.getNombre());
        return new ResultadoBusqueda(false, e.getNombre(), e.getDescripcion(), e.getFechaAlta(),
                "/evento?nombre=" + clave,
                e.isTieneImagen() ? "/imagen?tipoEntidad=evento&clave=" + clave : null);
    }

    static ResultadoBusqueda de(DTEdicionEvento ed) {
        String clave = Texto.paraUrl(ed.getNombre());
        String lugar = ed.getCiudad() + ", " + ed.getPais();
        String detalle = ed.getNombreEvento() == null
                ? lugar
                : "Edición de " + ed.getNombreEvento() + " · " + lugar;
        return new ResultadoBusqueda(true, ed.getNombre(), detalle, ed.getFechaAlta(),
                "/edicion?nombre=" + clave,
                ed.isTieneImagen() ? "/imagen?tipoEntidad=edicion&clave=" + clave : null);
    }

    public boolean esEdicion() {return edicion;}
    public String getNombre() {return nombre;}
    public String getDetalle() {return detalle;}
    public DTFecha getAlta() {return alta;}
    /** La consulta del evento o de la edicion, sin el contexto del sitio. */
    public String getDireccion() {return direccion;}
    /** La imagen, sin el contexto del sitio, o null si no tiene. */
    public String getImagen() {return imagen;}
}
