# AdmEz

## Descargar

**[AdmEz 1.5 (APK) en Releases](https://github.com/Gaen17/AdmEz/releases/latest)**. Requiere Android 12L (API 32) o posterior y conexión a internet.

1. Desde el teléfono, abre el enlace y descarga `AdmEz-1.5.apk` en la sección **Assets**.
2. Abre el archivo descargado. Si Android lo pide, permite que tu navegador instale aplicaciones desconocidas.
3. Pulsa **Instalar**.

Si tienes instalada una versión de depuración, Android no permite instalar este APK encima. Desinstalarla borra la sesión anónima y sus pedidos dejan de ser visibles.

Una tienda Android para pequeños negocios que necesitan controlar su inventario, revisar ventas o contratar una asesoría. El cliente arma un pedido y sigue su estado. El administrador mantiene el catálogo y revisa la demanda desde la misma aplicación.

**Kotlin · Jetpack Compose · Material 3 · Firebase Authentication · Cloud Firestore**

<p align="center">
  <img src="docs/cliente.png" alt="Catálogo en la vista de cliente" width="240">
  <img src="docs/carrito.png" alt="Carrito con el total del pedido" width="240">
  <img src="docs/admin.png" alt="Panel de administración con ventas y pedidos" width="240">
</p>

*Capturas de la versión 1.5: catálogo, carrito y panel de administración.*

## Un pedido, dos vistas

| Cliente | Administración |
|---|---|
| Explora el catálogo y ajusta cantidades | Crea, edita y elimina servicios |
| Confirma un pedido con precios vigentes | Consulta el historial y resuelve solicitudes pendientes |
| Sigue sus pedidos y sus estados | Revisa ventas completadas, conteos y los cinco servicios más solicitados |
| Personaliza su nombre y apariencia | Puede abrir la vista de cliente desde Perfil |

La compra registra una solicitud sin cobrar. Las ventas representan el importe de pedidos marcados como completados. No hay integración con una pasarela de pagos. El ranking excluye cancelaciones.

## Cómo funciona

- [Dominio](app/src/main/java/com/gaen17/admez/domain/Servicio.kt). Modelos, contrato de la tienda, importes en céntimos y resumen de ventas.
- [Datos](app/src/main/java/com/gaen17/admez/data/ServicioRepository.kt). Autenticación, lectura en tiempo real y transacción que vuelve a comprobar cada servicio antes de registrar el pedido.
- [Presentación](app/src/main/java/com/gaen17/admez/presentation). ViewModel, navegación por rol y pantallas en Compose. La paleta y el modo visual se guardan por separado.
- [Permisos](firestore.rules). El catálogo es público. Los clientes solo pueden consultar sus propias órdenes. La autorización administrativa se comprueba en Firestore. La aplicación no puede asignarse permisos.

## Ejecutar con un Firebase propio

1. Abre la carpeta raíz en Android Studio con JDK 17 o posterior compatible con Gradle y Android SDK 37. Usa un dispositivo con API 32 o posterior.
2. Crea un proyecto en Firebase y registra una app Android con el identificador de aplicación de tu copia. Si utilizas un paquete diferente, cambia applicationId en app/build.gradle.kts. Registra la huella SHA-1 de tu firma. Puedes consultarla con el comando de Gradle signingReport.
3. Habilita el acceso anónimo en Authentication. Para usar el botón de Google, habilita también ese proveedor, configura el correo de asistencia y registra la firma de cada entorno. Descarga el archivo actualizado y guárdalo en app/google-services.json. Este archivo queda fuera de Git.
4. Crea la base de datos predeterminada de Firestore. Publica las reglas en un proyecto nuevo de pruebas. No reemplaces las reglas de un proyecto compartido sin integrar primero los permisos de las demás colecciones.
5. Crea un documento en servicios con los campos del ejemplo. Usa un ID automático y un valor numérico para precio.

~~~json
{
  "nombre": "Plantilla de inventario",
  "tipo": "plantilla",
  "descripcion": "Controla las existencias de tu negocio.",
  "precio": 19.90
}
~~~

En PowerShell, desde la raíz del repositorio, con Firebase CLI instalada y autenticada:

~~~powershell
firebase deploy --only firestore:rules --project TU_PROYECTO
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
~~~

En Linux o macOS usa ./gradlew en lugar de .\gradlew.bat. Para las pruebas unitarias se requiere la configuración local de Google Services durante la compilación.

### Configurar una cuenta de administración

Abre la app e inicia sesión con Google en Perfil. Identifica tu propio UID verificado en Firebase Authentication. Desde la consola de Firestore crea administradores/{uid} con el campo booleano activo en true. Pulsa Actualizar en la app. Para revocar el acceso, cambia activo a false.

Prueba con otro usuario y comprueba que solo ve sus propios pedidos. La vista de cliente de un administrador cambia la interfaz, pero mantiene la identidad autenticada. Una sesión anónima sin vincular puede perderse al desinstalar la aplicación.

## Versión 1.5

Al actualizar el catálogo se conserva la cantidad de cada servicio por identificador. Si hay cambios en el precio o se retira un servicio, se pide revisar el carrito. La transacción comprueba de nuevo los datos antes de guardar el pedido.

Las lecturas aíslan los registros inválidos y señalan los resultados parciales. El historial informa si la primera respuesta tarda más de diez segundos y sigue escuchando. El formulario valida los límites de Firestore y conserva los campos ante un error de escritura.

La navegación usa fundidos y desplazamientos breves. Los controles de cantidad tienen etiquetas accesibles y se animan el total, las unidades y el icono del carrito.

## Validación y alcance

Las [pruebas unitarias](app/src/test/java/com/gaen17/admez) cubren importes, cantidades, pedidos vacíos, ventas, pendientes, cancelaciones, cambios de precio, fallos de compra y recuperación de la conexión simulada. El flujo admite hasta cinco servicios distintos y 99 unidades por línea. Los estados finales son completado y cancelado.

Esta versión está pensada para un catálogo pequeño. Antes de operar a gran escala conviene paginar los pedidos, trasladar las agregaciones al servidor y configurar App Check, límites de uso y alertas de consumo.

La tipografía Lato se distribuye con su [licencia SIL Open Font License](app/src/main/res/raw/lato_license.txt).
