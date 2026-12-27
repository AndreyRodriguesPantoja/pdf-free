package com.andrey.pdffree.viewmodel

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Estado da tela do visualizador: carregando, total de páginas ou erro.
 */
data class EstadoVisualizador(
    val carregando: Boolean = true,
    val totalPaginas: Int = 0,
    val erro: String? = null
)

class PdfViewerViewModel : ViewModel() {

    private val _estado = MutableStateFlow(EstadoVisualizador())
    val estado: StateFlow<EstadoVisualizador> = _estado.asStateFlow()

    private var descritor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    private var caminhoAberto: String? = null

    /**
     * Abre o PDF no caminho informado. Se já estiver aberto, não faz nada.
     */
    fun abrir(caminho: String) {
        if (caminhoAberto == caminho) return
        fechar()
        caminhoAberto = caminho

        viewModelScope.launch {
            _estado.value = EstadoVisualizador(carregando = true)
            try {
                val (desc, rend) = withContext(Dispatchers.IO) {
                    val d = ParcelFileDescriptor.open(
                        File(caminho),
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                    d to PdfRenderer(d)
                }
                descritor = desc
                renderer = rend
                _estado.value = EstadoVisualizador(
                    carregando = false,
                    totalPaginas = rend.pageCount
                )
            } catch (e: Exception) {
                caminhoAberto = null
                _estado.value = EstadoVisualizador(
                    carregando = false,
                    erro = "Não foi possível abrir este PDF."
                )
            }
        }
    }

    /**
     * Desenha uma página como Bitmap na largura pedida.
     * O PdfRenderer aceita apenas uma página aberta por vez, por isso o bloco é sincronizado.
     */
    suspend fun renderizarPagina(indice: Int, larguraAlvo: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            val rend = renderer ?: return@withContext null
            synchronized(rend) {
                rend.openPage(indice).use { pagina ->
                    val escala = larguraAlvo.toFloat() / pagina.width
                    val altura = (pagina.height * escala).toInt()
                    val bitmap = Bitmap.createBitmap(larguraAlvo, altura, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    pagina.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                }
            }
        }

    /**
     * Libera o arquivo e o renderizador.
     */
    private fun fechar() {
        renderer?.let { rend -> synchronized(rend) { rend.close() } }
        descritor?.close()
        renderer = null
        descritor = null
        caminhoAberto = null
    }

    override fun onCleared() {
        fechar()
    }
}