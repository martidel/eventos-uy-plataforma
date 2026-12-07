/*
  eventos.uy - validaciones del formulario en el navegador (letra, 7.3).

  Esto NO reemplaza los controles de la logica: el navegador se puede
  saltear (desde la consola, con curl, deshabilitando el JavaScript), asi
  que Sistema vuelve a controlar lo mismo del lado del servidor. Lo que
  hace este archivo es avisarle al usuario antes de mandar el pedido, para
  que no pierda lo que ya escribio.

  El resto de las reglas del formulario (campos obligatorios, tipos,
  minimos y maximos) las controla el propio navegador con los atributos
  del HTML: required, type="email", type="date", min, step.
*/
(function () {
    "use strict";

    /* La contrasena y su confirmacion tienen que ser iguales.

       Se usa en dos pantallas:
         - alta de usuario, donde los dos campos son obligatorios;
         - modificar datos, donde los dos vacios significan "dejala como
           esta", y por eso dos vacios es un caso valido.

       setCustomValidity le pone al campo un mensaje de error propio. Con
       un mensaje distinto de vacio el navegador considera al campo
       invalido y no deja enviar el formulario; con el mensaje vacio el
       campo vuelve a ser valido. */
    function compararContrasenas() {
        var password = document.getElementById("pass");
        var confirmacion = document.getElementById("pass2");
        if (!password || !confirmacion) {
            return;
        }

        function revisar() {
            // Mismo texto que usa la logica, para que el usuario lea
            // siempre lo mismo venga el error de donde venga.
            confirmacion.setCustomValidity(
                password.value === confirmacion.value
                    ? ""
                    : "Las dos contraseñas no coinciden.");
        }

        // Se revisa mientras escribe en cualquiera de los dos campos: si
        // corrige el primero, el segundo tiene que dejar de estar en error.
        password.addEventListener("input", revisar);
        confirmacion.addEventListener("input", revisar);
        revisar();
    }

    /* ------------------------------------------------------------------
       Los formularios que no tienen una regla propia.

       La letra, 7.3: "El resto se controla con JavaScript: campos
       obligatorios, tipos, coincidencia entre la contrasena y su
       confirmacion, y las demas reglas de formato del formulario".

       Los campos ya traen required, type y min en el HTML, y el navegador
       los hace cumplir. Esto se suma a eso, no lo reemplaza: revisa lo
       mismo desde JavaScript y muestra el motivo en el mismo cuadro de
       alerta que usa el sitio cuando el error viene del servidor, asi la
       persona ve siempre el mismo tipo de mensaje.

       Y como siempre: nada de esto reemplaza a la logica, que vuelve a
       controlar todo aunque el pedido no pase por el navegador.
       ------------------------------------------------------------------ */

    function valor(form, nombre) {
        var campo = form.elements[nombre];
        return campo ? String(campo.value).trim() : "";
    }

    /** Muestra el motivo arriba del formulario, como lo hace aviso.jsp. */
    function avisar(form, mensaje) {
        var aviso = form.parentNode.querySelector(".ev-aviso-js");
        if (!aviso) {
            aviso = document.createElement("div");
            aviso.className = "alert alert-danger ev-aviso-js";
            aviso.setAttribute("role", "alert");
            form.parentNode.insertBefore(aviso, form);
        }
        aviso.textContent = mensaje;
        aviso.scrollIntoView({block: "nearest"});
    }

    /** Las reglas se prueban en orden y se avisa solo la primera que falla. */
    function alEnviar(id, reglas) {
        var form = document.getElementById(id);
        if (!form) {
            return;
        }
        form.addEventListener("submit", function (evento) {
            for (var i = 0; i < reglas.length; i++) {
                var mensaje = reglas[i](form);
                if (mensaje) {
                    evento.preventDefault();
                    avisar(form, mensaje);
                    return;
                }
            }
        });
    }

    function obligatorio(nombre, queFalta) {
        return function (form) {
            return valor(form, nombre) ? "" : "Falta " + queFalta + ".";
        };
    }

    /** Un numero con decimales, de 'minimo' para arriba. */
    function numeroDesde(nombre, minimo, etiqueta) {
        return function (form) {
            var n = Number(valor(form, nombre));
            return valor(form, nombre) !== "" && !isNaN(n) && n >= minimo
                    ? ""
                    : etiqueta + " tiene que ser un numero de " + minimo + " o mas.";
        };
    }

    /** Un numero entero, de 'minimo' para arriba: cupos y cantidades. */
    function enteroDesde(nombre, minimo, etiqueta) {
        return function (form) {
            var n = Number(valor(form, nombre));
            return valor(form, nombre) !== "" && Number.isInteger(n) && n >= minimo
                    ? ""
                    : etiqueta + " tiene que ser un numero entero de " + minimo + " o mas.";
        };
    }

    /* El video de una edicion, que es opcional (letra, 7.4): si el campo esta
       vacio no se revisa. Acepta las mismas direcciones que la logica
       (VideoYoutube): watch?v=, youtu.be/ y shorts/, con o sin https y www. */
    var FORMAS_YOUTUBE = [
        /^(?:https?:\/\/)?(?:www\.|m\.)?youtube\.com\/watch\?(?:[^#]*&)?v=[A-Za-z0-9_-]{11}(?:[&#].*)?$/i,
        /^(?:https?:\/\/)?youtu\.be\/[A-Za-z0-9_-]{11}(?:[?#].*)?$/i,
        /^(?:https?:\/\/)?(?:www\.|m\.)?youtube\.com\/shorts\/[A-Za-z0-9_-]{11}(?:[\/?#].*)?$/i
    ];

    function videoYoutube(nombre) {
        return function (form) {
            var direccion = valor(form, nombre);
            if (direccion === "") {
                return "";
            }
            for (var i = 0; i < FORMAS_YOUTUBE.length; i++) {
                if (FORMAS_YOUTUBE[i].test(direccion)) {
                    return "";
                }
            }
            // Mismo texto que la logica.
            return "La dirección del video tiene que ser de YouTube, "
                    + "por ejemplo https://www.youtube.com/watch?v=...";
        };
    }

    compararContrasenas();

    // Inicio de Sesion (CU 1)
    alEnviar("form-login", [
        obligatorio("identificador", "el usuario o el correo"),
        obligatorio("password", "la contrasena")
    ]);

    // Alta de Institucion (CU 14). La letra pide nombre, descripcion y sitio
    // web; la imagen es opcional, por eso no esta en la lista.
    alEnviar("form-institucion", [
        obligatorio("nombre", "el nombre de la institucion"),
        obligatorio("descripcion", "la descripcion"),
        obligatorio("sitioWeb", "el sitio web")
    ]);

    // Alta de Tipo de Registro (CU 10). El costo puede ser cero -una entrada
    // gratis es valida-, pero el cupo no: un tipo sin lugares no sirve.
    alEnviar("form-tipo-registro", [
        obligatorio("edicion", "elegir una edicion"),
        obligatorio("nombre", "el nombre del tipo de registro"),
        obligatorio("descripcion", "la descripcion"),
        numeroDesde("costo", 0, "El costo"),
        enteroDesde("cupo", 1, "El cupo")
    ]);

    // Alta de Patrocinio (CU 15). El tope del 20% no se revisa aca: es una
    // regla del negocio y la tiene la logica, que es la que conoce el costo
    // del tipo de registro elegido.
    alEnviar("form-patrocinio", [
        obligatorio("institucion", "elegir una institucion"),
        obligatorio("nivel", "elegir el nivel de patrocinio"),
        obligatorio("tipo", "elegir el tipo de registro"),
        numeroDesde("monto", 1, "El aporte"),
        enteroDesde("gratis", 0, "La cantidad de registros gratuitos"),
        obligatorio("codigo", "el codigo de patrocinio")
    ]);

    // Alta de Evento (CU 6). La categoria se controla en la propia pagina,
    // porque son varias casillas y hay que exigir al menos una.
    alEnviar("form-evento", [
        obligatorio("nombre", "el nombre del evento"),
        obligatorio("descripcion", "la descripcion"),
        obligatorio("sigla", "la sigla")
    ]);

    // Alta de Edicion (CU 8). Los mismos campos que llevan required en la
    // pagina; la imagen es opcional, por eso no esta en la lista. Que el fin
    // no quede antes del inicio ya lo cuida el script de la propia pagina.
    alEnviar("form-edicion", [
        obligatorio("evento", "elegir un evento"),
        obligatorio("nombre", "el nombre de la edicion"),
        obligatorio("sigla", "la sigla"),
        obligatorio("ciudad", "la ciudad"),
        obligatorio("pais", "el pais"),
        obligatorio("ini", "la fecha de inicio"),
        obligatorio("fin", "la fecha de fin"),
        videoYoutube("video")
    ]);
})();
