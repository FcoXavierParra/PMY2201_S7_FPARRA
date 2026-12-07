# Veterinaria · Utilizando patrones en Aplicaciones Móviles

**Actividad:** Semana 7 · Actividad formativa individual · Desarrollo App Móviles I (PMY2201)
**Estudiante:** Francisco Parra
**Estado:** reestructuración MVVM implementada. **33 pruebas JVM y 6 pruebas instrumentadas pasan** (AVD Pixel_4). Evidencias E3 a E8 guardadas en `evidencias/`. Todas las evidencias E1 a E8 están en `evidencias/`.

Aplicación Android en Kotlin para la gestión de una veterinaria (dueños, mascotas, consultas, productos y pedidos). En S7 la aplicación de S6 se reestructura con el patrón **MVVM**, aplicando **SOLID** y **KISS**. El comportamiento para el usuario se mantiene igual que en S6.

---

## 1. Mapa MVVM

| Capa | Clase | Responsabilidad | Archivo |
|---|---|---|---|
| **Model** | `Cliente`, `Mascota`, `Consulta`, `Producto`, `Pedido` | Entidades y reglas propias (igualdad, IVA, estado del pedido) | `datos/.../modelo/` |
| **Model** | `Repositorio<T>`, `RepositorioEnMemoria<T>` | Guardar y leer elementos en orden de registro, sin duplicados | `datos/.../repositorio/Repositorio.kt` |
| **Model** | `ProductoRepositorio`, `ProductoRepositorioMemoria` | Catálogo y stock | `datos/.../repositorio/ProductoRepositorio.kt` |
| **Model** | `ServicioClientes` | Reglas de dueños, mascotas y consultas | `datos/.../servicio/ServicioClientes.kt` |
| **Model** | `ServicioPedidos` | Reglas de pedidos: faltantes, descuento todo o nada, pedidos previos | `datos/.../servicio/ServicioPedidos.kt` |
| **Model** | `Contenedor`, `ContenedorCompartido`, `DatosIniciales` | Composición única de repositorios y servicios; datos de la jornada | `datos/.../datos/` |
| **ViewModel** | `MainViewModel` | Inicio y menú: sección activa, resumen, progreso y error de carga | `ui/.../ui/MainViewModel.kt` |
| **ViewModel** | `RegistroViewModel` | Formulario de pedido, dueños, mascotas y consultas | `ui/.../ui/RegistroViewModel.kt` |
| **ViewModel** | `ConsultaViewModel` | Sección Productos: catálogo y stock | `ui/.../ui/ConsultaViewModel.kt` |
| **Presentación** | `FormularioPedido` | Reglas de presentación del formulario (sin Android) | `ui/.../ui/PedidoFormulario.kt` |
| **Presentación** | `ResumenUi`, `EstadoRegistro`, `ProductoUi`, `FilaPedidoUi`, `MascotaUi` | Datos ya preparados que muestran las vistas | `ui/.../ui/ModelosUi.kt` |
| **View** | `PantallaVeterinaria` | Barra superior, menú desplegable, animaciones y progreso | `ui/.../ui/pantallas/PantallaVeterinaria.kt` |
| **View** | `InicioSection`, `ClientesSection`, `ProductosSection`, `PedidosSection` | Una pantalla por archivo | `ui/.../ui/pantallas/` |
| **View** | `Titulo`, `FilaPedido`, `Greeting` | Componentes reutilizables | `ui/.../ui/componentes/` |
| **Entrada** | `MainActivity` | Observa los tres ViewModels y reenvía acciones | `app/.../MainActivity.kt` |

**Dependencias:** `app → ui → datos → utilidades`, y `ui → utilidades`. Sin ciclos.

**Flujo de una acción:** `Composable` → `ViewModel` → `Servicio` → `Repositorio` (interfaz). El resultado vuelve como `LiveData` al `ViewModel`, y de ahí a la vista.

**Organización de `ui`:**
- `ui/` (raíz): ViewModels, modelos de presentación y `PedidoFormulario`.
- `ui/pantallas/`: pantallas (`PantallaVeterinaria` y una clase por sección).
- `ui/componentes/`: piezas gráficas reutilizables.
- `ui/theme/`: colores, tipografía y tema.

## 2. Cómo se cumple cada paso de la pauta

| Criterio | Cómo se cumple |
|---|---|
| 1. Organización MVVM | Paquetes por capa; el mapa de la sección 1 |
| 2. Modelo y repositorios | Interfaces `Repositorio<T>` y `ProductoRepositorio`; cada servicio tiene una sola responsabilidad (clientes o pedidos) |
| 3. ViewModels | Un ViewModel por pantalla principal. Ninguno usa `Context` ni Composables |
| 4. Vistas simples (KISS) | Los Composables reciben `ResumenUi`, `EstadoRegistro` y `ProductoUi`. El formateo, la validación y el tope de unidades están en `ui`, no en la vista |
| 5. SOLID y KISS | SRP (un servicio por tema, una pantalla por archivo), DIP (servicios y ViewModels dependen de interfaces), ISP (interfaces pequeñas), KISS (sin librerías nuevas) |
| 6. Pruebas | Ver secciones 4 y 5 |
| 7. Entrega | Este README, evidencias en `evidencias/` y ZIP (pendiente) |

## 3. Decisiones

1. **Base: S6.** Se conserva el comportamiento de S6: `DropdownMenu`, animaciones Fade In/Out, progreso con `LiveData` y la demora simulada de 1,2 s.
2. **Repositorios en memoria con interfaz.** S7 pide una lista local. No se usan Room, Retrofit ni Hilt.
3. **Inyección manual sin `ViewModelFactory`.** Cada ViewModel recibe sus dependencias por constructor, con valor por defecto tomado de `ContenedorCompartido`. Así Android puede crearlos sin factoría y las dependencias siguen siendo interfaces.
4. **`LiveData`, no `StateFlow`.** Se mantiene lo de S6 por coherencia entre semanas.
5. **El formulario vive en `RegistroViewModel`.** En S6 estaba en la vista y se perdía al girar la pantalla. Ahora se conserva, y la prueba `RotacionFormularioTest` lo verifica.
6. **Botón "Registrar consulta" en `RegistroViewModel`.** `ConsultaViewModel` maneja solo productos, como pide la pauta.
7. **Al cambiar de sección se vuelven a leer los datos.** Así Productos muestra el stock después de un pedido, y el resumen de Inicio refleja los pedidos recientes.
8. **Una sola operación asíncrona.** La carga simulada de `MainViewModel.refrescar()` es la única espera. Lo demás es síncrono en memoria. Esa carga evita lanzar dos a la vez (`trabajoCarga`) y maneja excepciones: el error se muestra en Inicio y el indicador de progreso siempre se apaga (`finally`).

## 4. Pruebas

### 4.1 Pruebas JVM (`gradlew testDebugUnitTest --no-configuration-cache`)

| Módulo | Clase | Pruebas | Resultado |
|---|---|---|---|
| datos | `ServicioClientesTest` | 10 | Pasan |
| datos | `ServicioPedidosTest` | 7 | Pasan |
| ui | `FormularioPedidoTest` | 10 | Pasan |
| utilidades | `FormatoTest` | 1 | Pasan |
| utilidades | `ValidacionesTest` | 5 | Pasan |
| **Total** | | **33** | **Pasan** |

Las 13 pruebas de S6 se migraron a `ServicioClientesTest` y `ServicioPedidosTest` con las mismas aserciones. Se agregaron pruebas de repositorio (sin duplicados, orden de registro), del formulario (tope de unidades, errores de correo y teléfono) y del descuento todo o nada.

### 4.2 Pruebas instrumentadas (`gradlew connectedDebugAndroidTest --no-configuration-cache`, AVD Pixel_4)

| Clase | Qué verifica | Resultado |
|---|---|---|
| `NavegacionMenuTest` (de S6) | Menú → Pedidos muestra el formulario | Pasa |
| `FlujoPedidoTest` | Pedido confirmado descuenta el stock visible en Productos | Pasa |
| `ProgresoCargaTest` | "Actualizar resumen" muestra "Generando resumen..." y luego vuelve el contenido | Pasa |
| `FormularioValidacionTest` | Correo inválido deshabilita "Confirmar pedido" hasta corregirlo | Pasa |
| `RotacionFormularioTest` | Nombre y cantidad se conservan al girar la pantalla | Pasa |
| `ExampleInstrumentedTest` | Plantilla de Android (contexto de la app) | Pasa |

**Total: 6 de 6 pasan.** Detalle en `evidencias/resultados/RESUMEN.md`.

## 5. Cobertura

No hay una herramienta de cobertura numérica configurada (JaCoCo), así que el porcentaje no está medido. La tabla muestra qué se verifica en cada capa:

| Capa | Qué se verifica | Dónde | Estado |
|---|---|---|---|
| Reglas de clientes, mascotas y consultas | Reutilizar cliente, mascota repetida, consulta sin motivo | `ServicioClientesTest` | Cubierta (JVM) |
| Reglas de pedidos | Stock, faltantes, descuento todo o nada, pedido previo, dueño nuevo | `ServicioPedidosTest` | Cubierta (JVM) |
| Repositorios | Sin duplicados, orden de registro | `ServicioClientesTest`, `ServicioPedidosTest` | Cubierta (JVM) |
| Formulario de pedido (`FormularioPedido`) | Campos obligatorios, correo y teléfono, tope de 10 unidades, stock | `FormularioPedidoTest` | Cubierta (JVM) |
| Utilidades | Formato de montos y nombres, validaciones | `FormatoTest`, `ValidacionesTest` | Cubierta (JVM) |
| `MainViewModel` | Progreso de carga, resumen, navegación | `ProgresoCargaTest`, `NavegacionMenuTest` | Cubierta (instrumentada) |
| `RegistroViewModel` | Confirmación del pedido, validación en pantalla, conservación al girar | `FlujoPedidoTest`, `FormularioValidacionTest`, `RotacionFormularioTest` | Cubierta (instrumentada) |
| `ConsultaViewModel` | Stock actualizado en Productos tras un pedido | `FlujoPedidoTest` | Cubierta (instrumentada) |
| Botón "Registrar consulta" | Registrar una consulta desde Dueños y mascotas | — | **Sin prueba** |
| Error de carga en `refrescar()` | Mensaje de error y apagado del progreso ante excepción | — | **Sin prueba** (la rama `catch` no se puede disparar con los datos en memoria) |
| Animaciones Fade In/Out | Que la transición ocurra | — | **Sin aserción directa**: se espera el resultado final, no la animación |

## 6. Limitaciones conocidas

- **Datos en memoria.** Al cerrar la app, todo vuelve a `DatosIniciales`. Igual que en S6.
- **La demora de carga es simulada** (`MainViewModel.DEMORA_CARGA_MS`). No mide rendimiento real.
- **El faltante de stock no aparece en la pantalla.** El formulario no deja elegir más unidades que el stock disponible, así que el mensaje de faltante solo se produce en las pruebas JVM de `ServicioPedidos`. En una app de un solo usuario, el stock no cambia entre que se elige la cantidad y se confirma.
- **Los pedidos pendientes por falta de stock no se guardan.** Solo se informa el faltante.
- **Los ViewModels no tienen pruebas JVM.** Dependen de `LiveData` y de `viewModelScope`, que necesitan Android. Se cubren con las pruebas instrumentadas.

## 7. Evidencias

| # | Qué muestra | Archivo | Estado |
|---|---|---|---|
| E1 | Estructura modular en el explorador de archivos (módulos `app`, `datos`, `ui`, `utilidades`) | `evidencias/E1-estructura-explorador.png` | Hecha |
| E1b | Paquete `ui/pantallas` en el explorador | `evidencias/E1b-ui-pantallas-explorador.png` | Hecha |
| E2 | Estructura en la vista Project de Android Studio (módulos del proyecto) | `evidencias/E2-estructura-android-studio.png` | Hecha |
| E2b | Vista Android de Android Studio con `ui/pantallas` y `ui/componentes` | `evidencias/E2b-android-studio-ui-pantallas.png` | Hecha |
| E3 | Inicio mostrando el indicador "Generando resumen..." | `evidencias/E3-inicio-progreso.png` | Hecha |
| E4 | Pedidos: formulario con cantidades y stock | `evidencias/E4-pedidos-formulario.png` | Hecha |
| E5 | Productos con el stock del catálogo | `evidencias/E5-productos-stock.png` | Hecha |
| E6 | Dueños y mascotas con el botón "Registrar consulta" | `evidencias/E6-duenos-mascotas.png` | Hecha |
| E7 | Resultado de las 33 pruebas JVM | `evidencias/resultados/` (`jvm/`, `RESUMEN.md`) | Hecha |
| E8 | Resultado de las 6 pruebas instrumentadas | `evidencias/resultados/instrumentadas/` | Hecha |

Las capturas E3 y E6 se tomaron en el emulador Pixel_4 desde Android Studio. Las E4 y E5 se tomaron del mismo emulador con `adb`.

## 8. Retroalimentación de S6

El profesor Miguel Puebla dejó observaciones sobre la entrega de S6. Esto es lo que se aplicó en S7:

| Observación | Qué se hizo |
|---|---|
| Separar las pantallas en archivos independientes y los componentes en paquetes | Hecho: `ui/pantallas/` (una pantalla por archivo) y `ui/componentes/`. `Secciones.kt` se eliminó |
| Manejo de excepciones y control de operaciones asíncronas simultáneas | Hecho en `MainViewModel.refrescar()`: `Job` para evitar cargas simultáneas, `try / catch / finally`, `CancellationException` relanzada, error visible en Inicio |
| Ampliar las pruebas instrumentadas (animaciones, progreso, validaciones) | Hecho para progreso y validación de formulario. Las animaciones no tienen aserción directa (ver sección 5) |
| Conservar las cantidades seleccionadas al girar la pantalla | Hecho: el formulario vive en `RegistroViewModel` y `RotacionFormularioTest` lo verifica |

Las observaciones generales del profesor se publicarán en el foro de la semana 6; no están incluidas en este README.
