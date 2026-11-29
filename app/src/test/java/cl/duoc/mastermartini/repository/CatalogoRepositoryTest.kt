package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.ProductoSolicitud
import cl.duoc.mastermartini.data.remote.CatalogoApi
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import okhttp3.MultipartBody
import okio.Buffer

class CatalogoRepositoryTest : StringSpec({

    val solicitud = ProductoSolicitud("MAR-01", "Gran Master Hoja", "Margarinas y mantecas", "20 x 1 kg", emptyList(), listOf("PP"), null, 95990, null)

    "lista, crea, actualiza y elimina productos" {
        val api = mockk<CatalogoApi> {
            coEvery { productos() } returns listOf(Datos.hoja)
            coEvery { crear(solicitud) } returns Datos.hoja
            coEvery { actualizar("MAR-01", solicitud) } returns Datos.hoja
            coEvery { eliminar("MAR-01") } just runs
        }
        val repo = CatalogoRepository(api)

        repo.productos() shouldBe Resultado.Exito(listOf(Datos.hoja))
        repo.crear(solicitud) shouldBe Resultado.Exito(Datos.hoja)
        repo.actualizar(solicitud) shouldBe Resultado.Exito(Datos.hoja)
        repo.eliminar("MAR-01") shouldBe Resultado.Exito(Unit)
        coVerify { api.eliminar("MAR-01") }
    }

    "la foto viaja en el campo archivo con el nombre del código" {
        val parte = slot<MultipartBody.Part>()
        val api = mockk<CatalogoApi> { coEvery { subirImagen("MAR-01", capture(parte)) } returns Datos.hoja }

        CatalogoRepository(api).subirImagen("MAR-01", byteArrayOf(1, 2, 3), "image/png") shouldBe Resultado.Exito(Datos.hoja)

        parte.captured.headers?.get("Content-Disposition")!! shouldContain "name=\"archivo\"; filename=\"MAR-01.png\""
        parte.captured.body.contentType().toString() shouldBe "image/png"
        Buffer().also { parte.captured.body.writeTo(it) }.readByteArray().toList() shouldBe listOf<Byte>(1, 2, 3)
    }

    "un JPG se nombra .jpg" {
        val parte = slot<MultipartBody.Part>()
        val api = mockk<CatalogoApi> { coEvery { subirImagen(any(), capture(parte)) } returns Datos.hoja }

        CatalogoRepository(api).subirImagen("MAR-01", byteArrayOf(1), "image/jpeg")

        parte.captured.headers?.get("Content-Disposition")!! shouldContain "MAR-01.jpg"
    }
})
