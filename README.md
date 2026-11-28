# Master Martini · App de contenidos técnicos

App móvil para Android pensada para los clientes de **Master Martini Chile**, una empresa que vende insumos para panaderías, pastelerías, heladerías y negocios gastronómicos.

La idea es simple: que un emprendedor pueda encontrar **recetas, videos y cursos** en un solo lugar, desde su teléfono, y que la empresa conozca mejor a sus clientes para ofrecerles contenido según sus intereses.

> Proyecto académico de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Duoc UC), Evaluación Parcial 2.
> Desarrollado por **Felipe Echeverría**.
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
| **Inicio** | Te saluda por tu nombre y muestra un curso destacado, las líneas de negocio y las últimas recetas. Tiene un menú lateral (☰). |
| **Postres del mundo** | Desde Inicio ("Inspiración internacional"). Lista de postres internacionales de la API externa **TheMealDB**, con búsqueda por nombre y detalle con foto o video, ingredientes y preparación. El contenido viene en inglés, tal como lo entrega la API; el país de origen se muestra en español. |
| **Contenidos** | Lista de recetas, videos y cursos. Puedes filtrar por tipo de contenido y por tipo de preparación. Al tocar uno, su detalle muestra el video dentro de la app y, según corresponda, ingredientes, implementos y un resumen. El curso se divide en 6 módulos, cada uno con su propio video. En tablet, la lista y el detalle se ven lado a lado. |
| **Perfil** | Sin sesión invita a entrar o crear una cuenta. Con sesión muestra tus datos, la foto de perfil (cámara o galería), **Cerrar sesión** y **Eliminar mi cuenta**: confirmas escribiendo tu correo y la cuenta se borra 12 días después (puedes cancelar antes). No se puede si tienes pedidos pendientes. |
| **Cuentas · Administrador** | El administrador ve todas las cuentas, crea cuentas nuevas, cambia su rol y programa o cancela su eliminación. |
| **Pedidos · Vendedor** | Capa del vendedor. Los pedidos llegan en la fase 4. |
| **Preferencias** | Activa la **letra grande**, los avisos de nuevos cursos y elige los temas que te interesan. Al guardar, aparece un mensaje animado de confirmación. |

Las cuentas viven en el **backend** (microservicio de usuarios). En el teléfono solo quedan la sesión y tus preferencias, así que siguen ahí aunque cierres la app.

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
- **Formulario validado**: correo con formato correcto, teléfono de 9 dígitos y RUT con dígito verificador.
- **Conexión a la API** con Retrofit: cada microservicio en su puerto; el token de sesión viaja en cada petición.
- **API externa** TheMealDB con Retrofit: va directo desde la app, sin pasar por los microservicios ni enviar el token de sesión.
- **Guardado local** con DataStore: la sesión y las preferencias.
- **Animaciones**: indicador de carga, cambio de color animado y mensaje que aparece y desaparece.
- **Recursos del teléfono**: cámara (con permiso) y galería.
- **Videos dentro de la app** con WebView, con la opción de abrirlos en YouTube.
- **Diseño adaptable**: en pantallas grandes cambia la distribución.
- **Pruebas automáticas** de las validaciones y del filtro de contenidos.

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
- El **backend** corriendo (repositorio `mastermartini-backend`). Desde el emulador, la app lo busca en `http://10.0.2.2` (tu computador).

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
- El administrador por defecto es `admin@mastermartini.local`; su contraseña es la que pusiste en `ADMIN_PASSWORD` del backend.
- En **Perfil**, prueba la cámara y la galería (en un teléfono real funciona mejor que en el emulador).

**Para correr las pruebas automáticas y medir su cobertura:**
```bash
./gradlew verificarCobertura
```
- Ejecuta las pruebas unitarias (JUnit, Kotest y MockK) y falla si cubren **menos del 80 %** de la lógica.
- Se mide la lógica de la app: ViewModel, repositorios, validaciones y conexión a la API. Las pantallas de Compose no se pueden ejecutar en pruebas unitarias.
- El reporte queda en `app/build/reports/jacoco/reporteCobertura/html/index.html`.
