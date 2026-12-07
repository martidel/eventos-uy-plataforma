/*
  eventos.uy - verificacion de disponibilidad mientras se escribe (letra, 7.6).

  En el Alta de Usuario, el sitio le avisa a la persona si el nickname o el
  correo ya estan en uso ANTES de enviar el formulario, y lo muestra junto a
  cada campo. Se hace con una peticion asincronica (fetch con async/await), sin
  recargar la pagina: es lo que se conoce como AJAX, con la API actual del
  navegador en lugar de XMLHttpRequest.

  Esto NO reemplaza la validacion de la logica: el Servidor Central sigue
  rechazando un nickname o un correo repetido aunque este archivo no corra
  (JavaScript apagado, un pedido hecho con curl, o dos personas que eligen el
  mismo nickname a la vez). Aca solo se adelanta el aviso.

  Que campos se verifican
    Cualquier <input data-disponibilidad="nickname"> o
    <input data-disponibilidad="correo">. El texto de los avisos NO esta aca: lo
    trae la pagina en los dos <div> que siguen al campo, uno con la clase
    "valid-feedback" (esta disponible) y otro con "invalid-feedback" (ya esta
    en uso). Bootstrap muestra el que corresponde segun la clase del campo
    ("is-valid" o "is-invalid").

  El servicio que se consulta (lo atiende un servlet del sitio)
    GET <url>?campo=nickname|correo&valor=<lo que se escribio>
    200  {"disponible": true}    -> el valor esta libre
    200  {"disponible": false}   -> ya existe un usuario con ese valor
    otro estado, o una respuesta que no es JSON -> no se pudo verificar
    La <url> sale del atributo data-url de la etiqueta <script> que carga este
    archivo, asi no se escribe aca la ruta del sitio.

  Cuando no se pudo verificar (el Servidor Central no responde, se cayo la red)
  no se muestra ningun aviso ni se frena el envio: la persona sigue y la
  logica decide al enviar. Solo queda una nota en la consola.
*/
(function () {
    "use strict";

    /* Cuanto se espera despues de la ultima tecla antes de preguntar. Sin esto
       se haria una peticion por cada letra. */
    const ESPERA_MS = 400;

    const url = document.currentScript ? document.currentScript.dataset.url : "";
    if (!url) {
        return;
    }

    /* El estado de cada campo que se verifica. */
    class Campo {
        constructor(input) {
            this.input = input;
            this.tipo = input.dataset.disponibilidad;
            this.ocupado = input.parentNode.querySelector(".invalid-feedback");
            this.temporizador = null;
            this.controlador = null;   // para cancelar la peticion que quedo vieja
            this.numero = 0;           // cuenta las peticiones: solo vale la ultima
            this.consultado = null;    // el ultimo valor que se pregunto
        }

        /** Lo escrito, sin espacios a los costados: la logica compara asi. */
        valor() {
            return this.input.value.trim();
        }

        /** Vacio, o con un formato que ya esta mal (ej. un correo sin @): no se pregunta. */
        sePuedePreguntar() {
            return this.valor() !== "" && !this.input.validity.typeMismatch;
        }

        /** Saca el aviso y vuelve a dejar enviar el formulario. */
        limpiar() {
            this.input.classList.remove("is-valid", "is-invalid");
            this.input.setCustomValidity("");
        }

        mostrar(disponible) {
            this.limpiar();
            if (disponible) {
                this.input.classList.add("is-valid");
            } else {
                this.input.classList.add("is-invalid");
                /* Con un mensaje propio el navegador no deja enviar el formulario
                   y se lo muestra a la persona (igual que las contrasenas, en
                   validacion.js). Se cambia el valor y se vuelve a verificar. */
                this.input.setCustomValidity(
                    this.ocupado ? this.ocupado.textContent.trim() : "Ya está en uso.");
            }
        }

        /** Cancela lo que quedo pendiente: la espera y la peticion en vuelo. */
        cancelar() {
            clearTimeout(this.temporizador);
            this.temporizador = null;
            if (this.controlador) {
                this.controlador.abort();
                this.controlador = null;
            }
            this.numero++;
        }
    }

    /* Pregunta si el valor esta disponible. Es una funcion async: el "await"
       frena SOLO esta funcion hasta que llega la respuesta, la pagina sigue
       respondiendo mientras tanto. */
    async function verificar(campo) {
        const valor = campo.valor();
        if (!campo.sePuedePreguntar() || valor === campo.consultado) {
            return;
        }
        campo.cancelar();
        campo.consultado = valor;
        const numero = campo.numero;
        campo.controlador = new AbortController();

        try {
            const parametros = new URLSearchParams({campo: campo.tipo, valor: valor});
            const respuesta = await fetch(url + "?" + parametros, {
                headers: {"Accept": "application/json"},
                cache: "no-store",
                signal: campo.controlador.signal
            });
            if (!respuesta.ok) {
                throw new Error("el servidor contesto " + respuesta.status);
            }
            const datos = await respuesta.json();
            if (typeof datos.disponible !== "boolean") {
                throw new Error("la respuesta no dice si esta disponible");
            }
            /* Si mientras tanto la persona siguio escribiendo, esta respuesta es
               de un valor viejo y no se muestra. */
            if (numero === campo.numero) {
                campo.mostrar(datos.disponible);
            }
        } catch (error) {
            if (error.name === "AbortError") {
                return;   // la cancelamos nosotros porque llego otra consulta
            }
            if (numero === campo.numero) {
                campo.consultado = null;   // que se pueda volver a intentar
                campo.limpiar();
                console.warn("No se pudo verificar el " + campo.tipo + ":", error);
            }
        }
    }

    function iniciar(input) {
        const campo = new Campo(input);

        /* Cada tecla: se saca el aviso (ya no corresponde al valor nuevo) y se
           pregunta cuando la persona hace una pausa. */
        input.addEventListener("input", () => {
            campo.cancelar();
            campo.consultado = null;
            campo.limpiar();
            if (campo.sePuedePreguntar()) {
                campo.temporizador = setTimeout(() => verificar(campo), ESPERA_MS);
            }
        });

        /* Al salir del campo no hace falta esperar la pausa. Si ya se pregunto
           ese mismo valor, verificar() no repite la peticion. */
        input.addEventListener("blur", () => {
            clearTimeout(campo.temporizador);
            verificar(campo);
        });

        /* Si la pagina vuelve con algo escrito (el servidor rechazo el alta y
           devuelve lo que la persona habia puesto), se verifica de entrada. */
        verificar(campo);
    }

    document.querySelectorAll("input[data-disponibilidad]").forEach(iniciar);
})();
