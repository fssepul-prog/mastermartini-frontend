# Master Martini · App de contenidos técnicos

App móvil para Android pensada para los clientes de **Master Martini Chile**, una empresa que vende insumos para panaderías, pastelerías, heladerías y negocios gastronómicos.

La idea es simple: que un emprendedor pueda encontrar **recetas, videos y cursos** en un solo lugar, desde su teléfono, ver los **productos Master Martini** que usa cada receta, y que la empresa conozca mejor a sus clientes para ofrecerles contenido según sus intereses.

> Proyecto académico de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Duoc UC), Evaluación Parcial 3.
>
> Desarrollado por **Felipe Echeverría**.
>
> Los videos utilizados son únicamente **referenciales**.

---

## ¿Para quién es?

Para dueños y trabajadores de negocios gastronómicos. Muchos de ellos tienen más de 50 años y no usan tanto la tecnología, por eso la app usa:

- textos grandes y una opción de **letra aún más grande**;
- botones amplios y fáciles de tocar;
- mensajes de error claros, con texto e ícono (no solo color rojo).

---

## ¿Qué se puede hacer?

| Pantalla | Qué hace |
|---|---|
| **Carga** | Muestra el logo mientras la app inicia. Si tenías una sesión abierta, te lleva a la capa de tu rol (cliente, vendedor o administrador). |
| **Registro** | Te pide nombre, correo, teléfono, RUT de tu empresa, tipo de negocio y contraseña, y crea tu cuenta en el servidor. Si algo está mal escrito (o el correo ya existe), te avisa en ese mismo campo. |
| **Iniciar sesión** | Es opcional: las recetas y los videos son libres. La sesión se pide para comprar y ver tus pedidos. |
| **Inicio** | Te saluda por tu nombre y muestra el curso destacado, los contenidos **populares** (primero los que destaca el administrador y luego los más vistos), las líneas de negocio y las últimas recetas. Cada línea de negocio abre el catálogo con sus productos. Tiene un menú lateral (☰) con acceso a Preferencias. |
| **Postres del mundo** | Desde Inicio ("Inspiración internacional"). Lista de postres internacionales de la API externa **TheMealDB**, con búsqueda por nombre y detalle con foto o video, ingredientes y preparación. El contenido viene en inglés, tal como lo entrega la API; el país de origen se muestra en español. |
| **Contenidos** | Lista de recetas, videos y cursos. Puedes filtrar por tipo de contenido y por tipo de preparación. Al tocar uno, su detalle muestra el video dentro de la app y, según corresponda, ingredientes, implementos, un resumen y los **productos Master Martini para esta receta**, con el botón **Añadir todos al carro**. El curso se divide en 6 módulos, cada uno con su propio video y sus productos. En tablet, la lista y el detalle se ven lado a lado. |
| **Catálogo** | Los 150 productos Master Martini con foto, formato y **precio referencial**. Se puede buscar por nombre o código (sin importar tildes) y filtrar por línea de negocio y categoría. |
| **Producto** | Ficha con foto, sellos (vegano, plant based…), formato, líneas de negocio y precio. Eliges la cantidad (de 1 a 200) y lo añades al carro. |
| **Carro** | Exige sesión. Muestra cada producto con su cantidad (1 a 200, nunca negativa), subtotal y el total. Queda guardado en el teléfono y se vacía al cerrar sesión. **Continuar compra** lleva a confirmar el pedido. |
| **Confirmar compra** | Pide despacho a domicilio (calle y número, comuna y región) o retiro en sucursal, y boleta o factura (con razón social). La dirección se completa sola desde tu cuenta y queda guardada para la próxima compra. Al enviar, el carro se vacía. No se paga en la app: el pago se coordina con el vendedor. |
| **Mis pedidos** | Desde Perfil. Lista tus pedidos con su estado; mientras están pendientes los puedes cancelar. |
| **Perfil** | Sin sesión invita a entrar o crear una cuenta. Con sesión muestra tus datos, la foto de perfil (cámara o galería), **Cerrar sesión** y **Eliminar mi cuenta**: confirmas escribiendo tu correo y la cuenta se borra 12 días después (puedes cancelar antes). No se puede si tienes pedidos pendientes. |
| **Cuentas · Administrador** | El administrador ve todas las cuentas, crea cuentas nuevas, cambia su rol y programa o cancela su eliminación. |
| **Productos · Administrador** | Crea, edita y elimina productos del catálogo con un formulario validado (código, formato, precio mínimo $100, al menos una línea de negocio) y sube su foto desde el teléfono (JPG o PNG hasta 2 MB). |
| **Contenidos · Administrador** | Muestra las visitas de cada contenido y permite destacarlos para que aparezcan primero en Inicio. |
| **Pedidos · Vendedor** | Lista de pedidos con filtro por estado. En el detalle ve al cliente, la dirección, el documento y los productos, y avanza el estado: confirmado → despachado o listo para retiro → entregado (o cancelado). |
| **Ventas · Administrador** | La misma gestión de pedidos del vendedor, más **Reportes de ventas**: total vendido y cantidad de pedidos, ticket promedio, pedidos por estado, los 5 productos más vendidos, ventas por línea de negocio y por tipo de negocio del cliente. Se eligen los últimos 7 o 30 días, o un rango de fechas. |
| **Preferencias** | Activa la **letra grande**, los avisos de nuevos cursos y elige los temas que te interesan. Al guardar, aparece un mensaje animado de confirmación. |

Las cuentas, los contenidos, el catálogo y los pedidos viven en el **backend** (microservicios de usuarios, contenidos, catálogo y pedidos). En el teléfono quedan la sesión, el carro y tus preferencias, así que siguen ahí aunque cierres la app.

---

## ¿Cómo está construida?

La app está hecha en **Kotlin** con **Jetpack Compose** y **Material 3**, y sigue el patrón **MVVM**, que separa el código en capas para que cada parte tenga una sola tarea:

```
app/src/main/java/cl/duoc/mastermartini/
├── model/        Cómo son los datos (usuario, contenido, preferencias)
├── repository/   De dónde salen y dónde se guardan los datos (DataStore)
├── viewmodel/    La lógica: validaciones, filtros y estado de cada pantalla
├── navigation/   Las rutas entre pantallas
└── ui/
    ├── screens/      Las pantallas
    ├── components/   Piezas reutilizables (barras, foto de perfil, imágenes, video)
    ├── theme/        Colores y tamaños de letra
    └── utils/        Detección del tamaño de pantalla (teléfono o tablet)
```

En pocas palabras: **la pantalla solo muestra y avisa**, el **ViewModel decide** (por ejemplo, si un RUT es válido) y el **repositorio guarda**.

### Funciones destacadas

- **Navegación** con barra inferior, menú lateral y botón para volver.
- **Formularios validados**: correo con formato correcto, teléfono de 9 dígitos, RUT con dígito verificador y, para los productos, código, formato, precio y foto con las mismas reglas del servidor.
- **Conexión a la API** con Retrofit: cada microservicio en su puerto; el token de sesión viaja en cada petición.
- **API externa** TheMealDB con Retrofit: va directo desde la app, sin pasar por los microservicios ni enviar el token de sesión.
- **Guardado local** con DataStore: la sesión, el carro y las preferencias.
- **Animaciones**: indicador de carga, cambio de color animado y mensaje que aparece y desaparece.
- **Recursos del teléfono**: cámara (con permiso) y galería.
- **Videos dentro de la app** con WebView, con la opción de abrirlos en YouTube.
- **Diseño adaptable**: en pantallas grandes cambia la distribución.
- **Reportes con gráficos de barras** dibujados con Compose, sin librerías externas.
- **Pruebas automáticas** de las validaciones, los filtros, el carro, la compra, los estados de los pedidos, los reportes y la conexión con cada microservicio.

---

## API externa: TheMealDB

API pública y gratuita de recetas. No pide registro: la `1` de la dirección es su clave pública de prueba.

| Uso en la app | Método y endpoint |
|---|---|
| Listar postres | `GET https://www.themealdb.com/api/json/v1/1/filter.php?c=Dessert` |
| Detalle de un postre | `GET https://www.themealdb.com/api/json/v1/1/lookup.php?i={id}` |

- Interfaz Retrofit: `data/remote/MealDbApi.kt`; repositorio: `repository/PostresRepository.kt`; lógica: `viewmodel/PostresViewModel.kt`.
- La búsqueda se hace en el teléfono sobre la lista ya descargada, así no se llama a la API en cada letra.
- Si no hay internet, Inicio y la lista muestran un aviso con **Reintentar** y el resto de la app sigue funcionando.

---

## ¿Cómo ejecutarla?

**Necesitas:**
- Una versión reciente de **Android Studio** (compatible con Android Gradle Plugin 9.4).
- Un teléfono o emulador con **Android 13 o superior**.
- Conexión a **internet** para ver los videos.
- El **backend** corriendo: publicado en AWS EC2 (`http://54.90.118.204`, el que usa el APK de entrega) o en tu computador (repositorio `mastermartini-backend`), que desde el emulador se ve como `http://10.0.2.2` y es la dirección por defecto al ejecutar desde Android Studio.

**Pasos:**
1. Clona el repositorio:
   ```bash
   git clone https://github.com/fssepul-prog/mastermartini-frontend.git
   ```
2. En Android Studio, ve a **File → Open** y elige la carpeta del proyecto.
3. Espera a que termine de sincronizar (la primera vez descarga lo necesario).
4. Elige un emulador o conecta tu teléfono con la **depuración USB** activada.
5. Presiona **Run ▶**.

**Para probar la app:**
- Usa un RUT de ejemplo válido: `76.123.456-0`.
- En **Android 17**, al abrir la app acepta el permiso de **red local**: sin él no puede llegar al backend de tu computador. Con el backend publicado en internet no se pide.
- Para el carro y la compra, inicia sesión con una cuenta de cliente (o crea una en **Registro**).
- Para atender pedidos, el administrador crea una cuenta con rol **vendedor** en Cuentas.
- El administrador por defecto es `admin@mastermartini.local`; su contraseña es la que pusiste en `ADMIN_PASSWORD` del backend.
- En **Perfil**, prueba la cámara y la galería (en un teléfono real funciona mejor que en el emulador).

## APK firmado

El APK de *release* se firma con una llave propia del proyecto (`mastermartini-release.jks`). La llave y sus contraseñas **no se suben al repositorio**: viven en el computador de quien publica la app.

**Generar el APK firmado:**
1. Pon la llave `mastermartini-release.jks` en la raíz del proyecto.
2. Copia `keystore.properties.example` como `keystore.properties` y completa las contraseñas.
3. Ejecuta:
   ```bash
   ./gradlew assembleRelease
   ```
4. El APK queda en `app/build/outputs/apk/release/app-release.apk`.

**Comprobar la firma:**
```bash
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```
Debe responder `Verifies` y mostrar el certificado `CN=Master Martini, OU=DSY1105, O=Duoc UC`.

- Sin `keystore.properties`, `assembleRelease` genera el APK **sin firmar**: así cualquiera puede compilar el proyecto sin tener la llave.
- La llave dura 10.000 días. Si se pierde, no se pueden publicar actualizaciones con la misma firma: guarda una copia de la llave y de `keystore.properties` fuera del computador.
- **¿A qué servidor se conecta?** Lo decide `-PapiUrl` al generar el APK:
  - Backend publicado en **AWS EC2** (el APK de entrega):
    ```bash
    ./gradlew assembleRelease -PapiUrl=http://54.90.118.204
    ```
  - Backend en tu computador, visto desde el emulador: sin `-PapiUrl` (usa `http://10.0.2.2`).
  - Otra dirección (por ejemplo, la IP de tu computador para un teléfono real): agrégala también en `app/src/main/res/xml/network_security_config.xml`, porque los microservicios usan HTTP sin cifrar.
- Para instalarlo en un emulador que ya tiene la versión de desarrollo, primero desinstala esa versión: Android no reemplaza una app firmada con otra llave.

**Para correr las pruebas automáticas y medir su cobertura:**
```bash
./gradlew verificarCobertura
```
- Ejecuta las pruebas unitarias (JUnit, Kotest y MockK) y falla si cubren **menos del 80 %** de la lógica.
- Se mide la lógica de la app: ViewModel, repositorios, validaciones y conexión a la API. Las pantallas de Compose no se pueden ejecutar en pruebas unitarias.
- El reporte queda en `app/build/reports/jacoco/reporteCobertura/html/index.html`.
