package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.data.model.CambiarEstado
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.PedidoSolicitud
import cl.duoc.mastermartini.data.remote.PedidosApi
import java.time.LocalDate

class PedidoRepository(private val api: PedidosApi) {

    suspend fun crear(datos: PedidoSolicitud) = llamarApi { api.crear(datos) }

    suspend fun mios() = llamarApi { api.mios() }

    suspend fun cancelar(id: Long) = llamarApi { api.cancelar(id) }

    suspend fun listar(estado: EstadoPedido?) = llamarApi { api.listar(estado) }

    suspend fun cambiarEstado(id: Long, estado: EstadoPedido) = llamarApi { api.cambiarEstado(id, CambiarEstado(estado)) }

    suspend fun reporte(desde: LocalDate, hasta: LocalDate) = llamarApi { api.reporte(desde.toString(), hasta.toString()) }
}
