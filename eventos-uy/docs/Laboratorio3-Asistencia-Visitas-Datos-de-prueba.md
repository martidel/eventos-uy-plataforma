# Asistencia, constancia, visitas y validación: datos de prueba y pruebas

## Datos de prueba de asistencia y visitas

`DatosDePrueba` (sección «Asistencia y visitas») carga registros con y sin asistencia, y visitas por evento, para recorrer todo sin armar nada a mano. La letra los pide: «registros con y sin asistencia».

| Edición | Organizador | Asistente | ¿Asistió? | Para qué sirve |
| --- | --- | --- | --- | --- |
| JIAP 2026 | `imm` | `vale23` | sí | descargar la constancia |
| JIAP 2026 | `imm` | `lgomez` | no | el organizador ve quién fue y quién no |
| Comics 2026 | `imm` | `jperez` | sí | |
| Comics 2026 | `imm` | `lgomez` | no | registrar la asistencia desde el celular |
| Maratón 2026 | `imm` | `vale23` | sí | |
| Maratón 2026 | `imm` | `jperez` | no | **registrar la asistencia desde el celular** (la edición ya empezó) |
| Montevideo Rock 2026 | `antel` | `vale23` | no | todavía no empezó: no se puede registrar la asistencia |
| Libro1 | `antel` | nadie | | edición que ya empezó, sin registros |

Visitas iniciales, para que el ranking de «Eventos más visitados» tenga sentido:

| Evento | Visitas |
| --- | --- |
| Montevideo Rock | 24 |
| JIAP | 17 |
| Maratón de Montevideo | 12 |
| Montevideo Comics | 7 |
| Feria del libro | 3 |
| Expo Negocios UY | 0 (no entra al ranking hasta que alguien lo visite) |

Los usuarios y sus contraseñas están en la pantalla de inicio de sesión del sitio.

> La carga solo corre si todavía no existe el usuario `vale23`. Para ver estos datos con una base que ya tenía los anteriores, hay que **recrear la base** y volver a cargar.

## Pruebas de asistencia, constancia, visitas y validación

Las pruebas de integración necesitan PostgreSQL andando y los datos de prueba cargados; si no, se saltean solas.

```powershell
.\mvnw.cmd -pl logica test
```

| Clase de pruebas | Qué cubre |
| --- | --- |
| `RegistroAsistenciaTest` | Las reglas de la asistencia sin base de datos: edición Aceptada y empezada, una sola vez, valores límite de las fechas. |
| `RegistroAsistenciaIntegracionTest` | Lo mismo contra la base, más los casos de edición archivada y la constancia de punta a punta. |
| `ConstanciaAsistenciaTest` | El PDF: que es válido, de una página, con nombre, evento, edición, ciudad, fechas y fecha de emisión. |
| `VisitasIntegracionTest` | El contador atómico (10 hilos × 10 visitas, ninguna se pierde) y el ranking: orden, empates, límite. |
| `ValidacionDisponibilidadIntegracionTest` | `existeNickname` y `existeCorreo`: espacios, mayúsculas, vacío, coherencia con el alta. |

La ventana de la Estación se prueba en `estacion-trabajo` y no necesita base:

```powershell
.\mvnw.cmd -pl estacion-trabajo -am test "-Dtest=VentanaEventosMasVisitadosTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

El informe de cubrimiento queda en `logica/target/site/jacoco/index.html`. Los datos de prueba están excluidos del cálculo: la letra pide el cubrimiento de la capa lógica.

## Dejar la demostración como al principio

Una demostración cambia datos: la asistencia que se registra desde el celular y las visitas que suma el sitio. Este script los devuelve a su valor inicial, sin recrear la base. No borra registros, usuarios ni eventos: solo toca `registro.asistio` y `evento.visitas`. Se puede correr las veces que haga falta.

```powershell
$env:PGPASSWORD = "eventosuy"
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" -U eventosuy -h localhost -d eventosuy -f scripts\restaurar-asistencia-y-visitas.sql
```

Si el grupo cambia esos datos en `DatosDePrueba`, hay que cambiarlos también en el script.
