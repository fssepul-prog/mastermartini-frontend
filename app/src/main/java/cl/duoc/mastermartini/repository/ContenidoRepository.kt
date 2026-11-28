package cl.duoc.mastermartini.repository
import cl.duoc.mastermartini.R
import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.model.Ingrediente
import cl.duoc.mastermartini.model.Modulo
import cl.duoc.mastermartini.model.Receta
import cl.duoc.mastermartini.model.TipoContenido
import cl.duoc.mastermartini.model.VideoReferencia

object ContenidoRepository {
    val lineasDeNegocio = listOf("Panadería y Pastelería", "Gelatería", "Food Service", "Retail")

    fun obtenerContenidos(): List<Contenido> = listOf(
        Contenido(1, TipoContenido.Receta, CategoriaPreparacion.Bolleria, "Croissant casero",
            "Video de 19 min · Intermedia",
            "Aprende a preparar croissants caseros, desde la masa hasta el laminado. En el video se explica paso a paso cómo hacer la masa de hojaldre, trabajando la mantequilla con el rodillo.",
            imagen = R.drawable.receta_croissant,
            video = VideoReferencia("Croissant casero paso a paso", "2n9IwTcRQSk"),
            receta = Receta(
                ingredientes = listOf(
                    Ingrediente("Harina de fuerza", "285 g"),
                    Ingrediente("Azúcar", "35 g"),
                    Ingrediente("Agua", "142 g"),
                    Ingrediente("Levadura fresca", "12 g"),
                    Ingrediente("Mantequilla (masa)", "57 g"),
                    Ingrediente("Mantequilla (laminado)", "200 g"),
                    Ingrediente("Huevo batido (para pintar)", "1 unidad"),
                ),
                implementos = listOf(
                    "Rodillo",
                ),
                resumen = listOf(
                    "Prepara la masa con la harina, el azúcar, el agua, la levadura y 57 g de mantequilla.",
                    "Incorpora los 200 g de mantequilla restantes con ayuda del rodillo.",
                    "Pinta los croissants con huevo batido antes de hornear para darles color.",
                ),
            )),

        Contenido(2, TipoContenido.Video, CategoriaPreparacion.Chocolateria, "Templado de chocolate",
            "4 min · Avanzada",
            "Aprende a templar chocolate para que quede brillante y con un quiebre limpio, ideal para bombones, tabletas y coberturas. El video explica las temperaturas del chocolate amargo y semiamargo.",
            imagen = R.drawable.video_templado,
            video = VideoReferencia("Atemperado de chocolate oscuro", "GSh0k8sJ4ro"),
            receta = Receta(
                resumen = listOf(
                    "Funde el chocolate a 45–50 °C.",
                    "Enfríalo hasta 27–28 °C.",
                    "Trabájalo a 29–31 °C.",
                ),
            )),

        Contenido(3, TipoContenido.Curso, CategoriaPreparacion.Pasteleria, "Pastelería de vitrina",
            "6 módulos · 1 h 17 min · Intermedia",
            "Aprende bases como el bizcochuelo, la crema pastelera y la masa para tartas, y termina armando tartas de fruta, lemon pie y selva negra. Elige un módulo para ver su video.",
            imagen = R.drawable.curso_vitrina,
            modulos = listOf(
                Modulo("Bizcochuelo esponjoso", "13 min", VideoReferencia("Cómo hacer bizcochuelo esponjoso", "SIN622PrRQg"), Receta(
                    ingredientes = listOf(
                        Ingrediente("Huevo", "220 g"),
                        Ingrediente("Azúcar", "120 g"),
                        Ingrediente("Harina 0000", "120 g"),
                        Ingrediente("Esencia de vainilla", "Al gusto"),
                    ),
                )),
                Modulo("Crema pastelera", "7 min", VideoReferencia("Crema pastelera", "0VbrIgpM_lM"), Receta(
                    ingredientes = listOf(
                        Ingrediente("Leche", "1 litro"),
                        Ingrediente("Azúcar", "250 g"),
                        Ingrediente("Yemas", "12 unidades"),
                        Ingrediente("Maicena", "80 g"),
                    ),
                )),
                Modulo("Masa sablée para tartas", "11 min", VideoReferencia("Masa sablée para tartas", "Os3F3OpURLk"), Receta(
                    ingredientes = listOf(
                        Ingrediente("Harina 0000", "500 g"),
                        Ingrediente("Mantequilla", "300 g"),
                        Ingrediente("Azúcar flor", "225 g"),
                        Ingrediente("Yema", "90 g"),
                        Ingrediente("Sal", "5 g"),
                        Ingrediente("Ralladura de limón", "Al gusto"),
                        Ingrediente("Vainilla", "Al gusto"),
                    ),
                )),
                Modulo("Tartas de fruta de estación", "9 min", VideoReferencia("Tartas de fruta de estación", "CrwR0j3nRfs"), Receta(
                    resumen = listOf(
                        "Usa la crema pastelera del módulo 2 y la masa sablée del módulo 3.",
                    ),
                )),
                Modulo("Lemon pie", "18 min", VideoReferencia("Lemon pie", "MbQ0UFdZlr8"), Receta(
                    resumen = listOf(
                        "El video muestra el armado final con masa brisée, crema pastelera de limón y merengue.",
                    ),
                )),
                Modulo("Selva negra", "20 min", VideoReferencia("Selva negra paso a paso", "Y7zN__sPsJs"), Receta(
                    ingredientes = listOf(
                        Ingrediente("Crema de leche (chantilly)", "250 g"),
                        Ingrediente("Azúcar (chantilly)", "50 g"),
                        Ingrediente("Crema de leche (chantilly de chocolate)", "150 g"),
                        Ingrediente("Chocolate semiamargo", "90 g"),
                        Ingrediente("Agua (chantilly de chocolate)", "30 cc"),
                        Ingrediente("Agua (almíbar)", "115 cc"),
                        Ingrediente("Azúcar (almíbar)", "130 cc"),
                    ),
                )),
            )),

        Contenido(4, TipoContenido.Receta, CategoriaPreparacion.Galleteria, "Galletas de mantequilla",
            "Video de 12 min · Básica",
            "Una receta base de galletas de mantequilla, ideal para la producción diaria. El video muestra cómo formarlas con manga pastelera y sacar distintas variedades de una sola masa.",
            imagen = R.drawable.receta_galletas,
            video = VideoReferencia("Galletas de mantequilla o danesas", "98yCiolqY14"),
            receta = Receta(
                ingredientes = listOf(
                    Ingrediente("Mantequilla sin sal a temperatura ambiente", "400 g"),
                    Ingrediente("Azúcar glass", "200 g"),
                    Ingrediente("Esencia de vainilla", "2 cdtas."),
                    Ingrediente("Huevo y clara", "1 + 1"),
                    Ingrediente("Sal", "1/4 cdta."),
                    Ingrediente("Harina de trigo todo uso", "485 g"),
                ),
                implementos = listOf(
                    "Manga pastelera",
                ),
                resumen = listOf(
                    "Prepara la masa base y forma las galletas con la manga pastelera.",
                    "Usa la misma masa para hacer variedades de nuez y de chocolate.",
                    "Decora con glasé o mermelada, chocolate de cobertura, azúcar glass, granillos o pistaches.",
                ),
            )),

        Contenido(5, TipoContenido.Video, CategoriaPreparacion.Heladeria, "Base de helado cremoso",
            "46 min · Intermedia",
            "Entiende cómo se formula una base neutra para helados artesanales. El video explica cómo equilibrar azúcares y sólidos para lograr un helado cremoso y con buen sabor.",
            R.drawable.video_helado,
            video = VideoReferencia("Formulación de gelato artesanal italiano", "yrdno9C2uhw"),
            receta = Receta(
                resumen = listOf(
                    "Diferencias entre el gelato italiano y el helado tradicional.",
                    "Función de los azúcares y balance de sólidos.",
                    "Cálculo del poder anticongelante (PAC) y del poder edulcorante (POD).",
                    "Cómo adaptar la receta a la temperatura de la vitrina.",
                    "Ejercicio práctico para formular una receta base.",
                ),
            )),

        Contenido(6, TipoContenido.Receta, CategoriaPreparacion.HorneoSalado, "Empanadas de horno",
            "Video de 29 min · Intermedia",
            "Aprende a preparar la masa y armar empanadas de horno con un dorado parejo. El video es una clase magistral de empanadas de pino chilenas.",
            imagen = R.drawable.receta_empanadas,
            video = VideoReferencia("Clase de empanadas de pino chilenas", "3_LIXlYMqPI")),
    )
}
