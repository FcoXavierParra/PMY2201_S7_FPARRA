# Veterinaria · Utilizando patrones en Aplicaciones Móviles

**Actividad:** Semana 7 · Actividad formativa individual · Desarrollo App Móviles I (PMY2201)
**Estudiante:** Francisco Parra
**Estado:** reestructuración MVVM implementada y probada en JVM. Pruebas instrumentadas compiladas, pendientes de ejecución en emulador. Capturas pendientes.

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
| **ViewModel** | `MainViewModel` | Inicio y menú: sección activa, resumen, progreso | `ui/.../MainViewModel.kt` |
| **ViewModel** | `RegistroViewModel` | Formulario de pedido, dueños, mascotas y consultas | `ui/.../RegistroViewModel.kt` |
| **ViewModel** | `ConsultaViewModel` | Sección Productos: catálogo y stock | `ui/.../ConsultaViewModel.kt` |
| **Presentación** | `FormularioPedido` | Reglas de presentación del formulario (sin Android) | `ui/.../PedidoFormulario.kt` |
| **Presentación** | `ResumenUi`, `EstadoRegistro`, `ProductoUi`, `FilaPedidoUi`, `MascotaUi` | Datos ya preparados que muestran las vistas | `ui/.../ModelosUi.kt` |
| **View** | `PantallaVeterinaria`, `Secciones` | Composables: menú, animaciones, progreso y secciones | `ui/.../PantallaVeterinaria.kt`, `ui/.../Secciones.kt` |
| **Entrada** | `MainActivity` | Observa los tres ViewModels y reenvía acciones | `app/.../MainActivity.kt` |

**Dependencias:** `app → ui → datos → utilidades`, y `ui → utilidades`. Sin ciclos.

**Flujo de una acción:** `Composable` → `ViewModel` → `Servicio` → `Repositorio` (interfaz). El resultado vuelve como `LiveData` al `ViewModel`, y de ahí a la vista.

## 2. Cómo se cumple cada paso de la pauta

| Criterio | Cómo se cumple |
|---|---|
| 1. Organización MVVM | Paquetes por capa; el mapa de la sección 1 |
| 2. Modelo y repositorios | Interfaces `Repositorio<T>` y `ProductoRepositorio`; cada servicio tiene una sola responsabilidad (clientes o pedidos) |
| 3. ViewModels | Un ViewModel por pantalla principal. Ninguno usa `Context` ni Composables |
| 4. Vistas simples (KISS) | Los Composables reciben `ResumenUi`, `EstadoRegistro` y `ProductoUi`. El formateo, la validación y el tope de unidades están en `ui`, no en la vista |
| 5. SOLID y KISS | SRP (un servicio por tema), DIP (servicios y ViewModels dependen de interfaces), ISP (interfaces pequeñas), KISS (sin librerías nuevas) |
| 6. Pruebas | Ver sección 4 |
| 7. Entrega | Este README, evidencias en `evidencias/` y ZIP (pendientes) |

## 3. Decisiones

1. **Base: S6.** Se conserva el comportamiento de S6: `DropdownMenu`, animaciones Fade In/Out, progreso con `LiveData` y la demora simulada de 1,2 s.
2. **Repositorios en memoria con interfaz.** S7 pide una lista local. No se usan Room, Retrofit ni Hilt.
3. **Inyección manual sin `ViewModelFactory`.** Cada ViewModel recibe sus dependencias por constructor, con valor por defecto tomado de `ContenedorCompartido`. Así Android puede crearlos sin factoría y las dependencias siguen siendo interfaces.
4. **`LiveData`, no `StateFlow`.** Se mantiene lo de S6 por coherencia entre semanas.
5. **El formulario vive en `RegistroViewModel`.** En S6 estaba en la vista y se perdía al girar la pantalla. Ahora se conserva.
6. **Botón "Registrar consulta" en `RegistroViewModel`.** `ConsultaViewModel` maneja solo productos, como pide la pauta.
7. **Al cambiar de sección se vuelven a leer los datos.** Así Productos muestra el stock después de un pedido, y el resumen de Inicio refleja los pedidos recientes.
8. **Sin trabajo asíncrono real.** La única espera es la carga simulada de `MainViewModel.refrescar()`. Lo demás es síncrono en memoria.

## 4. Pruebas

```
gradlew testDebugUnitTest --no-configuration-cache
```

| Módulo | Clase | Pruebas | Resultado |
|---|---|---|---|
| datos | `ServicioClientesTest` | 10 | Pasan |
| datos | `ServicioPedidosTest` | 7 | Pasan |
| ui | `FormularioPedidoTest` | 10 | Pasan |
| utilidades | `FormatoTest`, `ValidacionesTest` | 6 | Pasan |
| **Total JVM** | | **33** | **Pasan** |

Las 13 pruebas de S6 se migraron a `ServicioClientesTest` y `ServicioPedidosTest` con las mismas aserciones. Se agregaron pruebas de repositorio (sin duplicados, orden de registro), del formulario (tope de unidades, errores de correo y teléfono) y del descuento todo o nada.

**Prueba de integración instrumentada** (`app/src/androidTest`):

```
gradlew connectedDebugAndroidTest --no-configuration-cache
```

- `NavegacionMenuTest` (de S6): abrir el menú y llegar a Pedidos.
- `FlujoPedidoTest` (nueva): leer el stock de Consulta general en Productos, confirmar un pedido de una unidad desde Pedidos y comprobar que el stock bajó en una unidad.

Ambas pruebas **compilan**, pero **no se han ejecutado** en emulador. Ver sección 6.

## 5. Limitaciones conocidas

- **Datos en memoria.** Al cerrar la app, todo vuelve a `DatosIniciales`. Igual que en S6.
- **La demora de carga es simulada** (`MainViewModel.DEMORA_CARGA_MS`). No mide rendimiento real.
- **Los pedidos pendientes por falta de stock no se guardan.** Solo se informa el faltante.
- **Los ViewModels no tienen pruebas JVM.** Dependen de `LiveData` y de `viewModelScope`, que necesitan Android. Su comportamiento se cubre con la prueba instrumentada y las pruebas manuales.
- **Pruebas instrumentadas sin ejecutar** en este entorno (ver sección 6).

## 6. Pendiente de validación manual

Las siguientes tareas se hacen en el equipo del estudiante, con el AVD (Pixel 4, API 37):

- [ ] Ejecutar `gradlew connectedDebugAndroidTest` y guardar el resultado en `evidencias/`.
- [ ] Tomar las capturas de la lista de evidencias (sección 7).
- [ ] Revisar el flujo en el AVD: Inicio con progreso, Pedidos con mensaje de faltante, Productos con stock actualizado, Dueños con consulta registrada.
- [ ] Confirmar que el formulario conserva sus datos al girar la pantalla.

## 7. Evidencias

| # | Qué muestra | Estado |
|---|---|---|
| E1 | Estructura modular en el explorador de archivos | Pendiente |
| E2 | Estructura en la vista Project de Android Studio | Pendiente |
| E3 | Inicio con el progreso de `MainViewModel` | Pendiente |
| E4 | Pedidos con el mensaje de faltante de stock | Pendiente |
| E5 | Productos con el stock actualizado después de un pedido | Pendiente |
| E6 | Dueños y mascotas con una consulta registrada | Pendiente |
| E7 | Resultado de las 33 pruebas JVM | Pendiente de guardar en `evidencias/` |
| E8 | Resultado de las pruebas instrumentadas | Pendiente |

## 8. Retroalimentación

La retroalimentación de S6 aún no llega. Si cambia alguna parte compartida con S7 (paquetes, pruebas, modelo), se revisará en esta entrega.
