package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.BuildConfig
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class RetrofitInstanceTest : StringSpec({

    "cada microservicio usa su propio puerto del mismo servidor" {
        RetrofitInstance.crear(Microservicio.Catalogo, "http://192.168.1.10").baseUrl().toString() shouldBe
            "http://192.168.1.10:8083/"
    }

    "sin servidor indicado usa la dirección configurada para la app" {
        RetrofitInstance.crear(Microservicio.Usuarios).baseUrl().toString() shouldBe "${BuildConfig.API_URL}:8081/"
    }

    "los 4 microservicios tienen puertos distintos" {
        Microservicio.entries.map { it.puerto } shouldBe listOf(8081, 8082, 8083, 8084)
    }
})
