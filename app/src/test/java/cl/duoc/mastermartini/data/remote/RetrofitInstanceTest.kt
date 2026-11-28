package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.BuildConfig
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response

class RetrofitInstanceTest : StringSpec({

    "cada microservicio usa su propio puerto del mismo servidor" {
        RetrofitInstance.crear(Microservicio.Catalogo, "http://192.168.1.10").baseUrl().toString() shouldBe
            "http://192.168.1.10:8083/"
    }

    "sin servidor indicado usa la dirección configurada para la app" {
        RetrofitInstance.crear(Microservicio.Usuarios).baseUrl().toString() shouldBe "${BuildConfig.API_URL}:8081/"
    }

    "reconoce cuándo el servidor está en la red local" {
        esServidorLocal("http://10.0.2.2") shouldBe true
        esServidorLocal("http://192.168.1.20:8081") shouldBe true
        esServidorLocal("http://172.20.0.5") shouldBe true
        esServidorLocal("http://localhost") shouldBe true
        esServidorLocal("http://127.0.0.1") shouldBe true
        esServidorLocal("http://54.210.10.20") shouldBe false
        esServidorLocal("http://172.40.0.5") shouldBe false
        esServidorLocal("https://mastermartini.cl") shouldBe false
    }

    "los 4 microservicios tienen puertos distintos" {
        Microservicio.entries.map { it.puerto } shouldBe listOf(8081, 8082, 8083, 8084)
    }

    fun ejecutar(interceptor: TokenInterceptor): Request {
        val enviada = slot<Request>()
        val original = Request.Builder().url("http://10.0.2.2:8081/api/v1/usuarios/me").build()
        val cadena = mockk<Interceptor.Chain> {
            every { request() } returns original
            every { proceed(capture(enviada)) } answers {
                Response.Builder().request(enviada.captured).protocol(Protocol.HTTP_1_1).code(200).message("OK").build()
            }
        }
        interceptor.intercept(cadena)
        return enviada.captured
    }

    "con sesión agrega el token en la cabecera Authorization" {
        ejecutar(TokenInterceptor { "abc" }).header("Authorization") shouldBe "Bearer abc"
    }

    "sin sesión la petición sale sin cabecera" {
        ejecutar(TokenInterceptor { null }).header("Authorization") shouldBe null
    }
})
