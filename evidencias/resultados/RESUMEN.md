# Resultados de pruebas · Veterinaria S7

Ejecutado el 2026-12-06 con el código final de la entrega.

## E7 · Pruebas JVM (`gradlew testDebugUnitTest`)

| Módulo | Clase | Pruebas | Resultado |
|---|---|---|---|
| datos | ServicioClientesTest | 10 | Pasan |
| datos | ServicioPedidosTest | 7 | Pasan |
| ui | FormularioPedidoTest | 10 | Pasan |
| utilidades | FormatoTest | 1 | Pasan |
| utilidades | ValidacionesTest | 5 | Pasan |
| **Total** | | **33** | **33 pasan, 0 fallan** |

XML original: `jvm/`.

## E8 · Pruebas instrumentadas (`gradlew connectedDebugAndroidTest`, AVD Pixel_4)

| Clase | Qué verifica | Resultado |
|---|---|---|
| NavegacionMenuTest | Menú → Pedidos muestra el formulario | Pasa |
| FlujoPedidoTest | Pedido confirmado descuenta stock en Productos | Pasa |
| ProgresoCargaTest | "Actualizar resumen" muestra el progreso y luego el contenido | Pasa |
| FormularioValidacionTest | Correo inválido deshabilita "Confirmar pedido" hasta corregirlo | Pasa |
| RotacionFormularioTest | Nombre y cantidad se conservan al girar la pantalla | Pasa |
| ExampleInstrumentedTest | Plantilla de Android (contexto de la app) | Pasa |

**Total: 6 de 6 pasan.** XML original: `instrumentadas/`.
