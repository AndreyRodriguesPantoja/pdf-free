package com.andrey.pdffree.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andrey.pdffree.data.PdfRepository
import com.andrey.pdffree.model.ArquivoPdf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado da tela de lista de PDFs.
 */
data class EstadoLista(
    val carregando: Boolean = false,
    val arquivos: List<ArquivoPdf> = emptyList(),
    val permissaoConcedida: Boolean = false,
    val erro: String? = null
)

class PdfListViewModel(
    private val repositorio: PdfRepository = PdfRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLista())
    val estado: StateFlow<EstadoLista> = _estado.asStateFlow()

    /**
     * Chamado quando a tela sabe que a permissão foi concedida.
     */
    fun atualizarPermissao(concedida: Boolean) {
        _estado.value = _estado.value.copy(permissaoConcedida = concedida)
        if (concedida) carregarPdfs()
    }

    fun carregarPdfs() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(carregando = true, erro = null)
            try {
                val lista = repositorio.buscarPdfs()
                _estado.value = _estado.value.copy(
                    carregando = false,
                    arquivos = lista
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    carregando = false,
                    erro = "Não foi possível ler os arquivos: ${e.message}"
                )
            }
        }
    }

    /**
     * Renomeia o arquivo mantendo a extensão .pdf.
     * Retorna true se deu certo.
     */
    fun renomearPdf(arquivo: ArquivoPdf, novoNome: String): Boolean {
        val nomeLimpo = novoNome.trim()
        if (nomeLimpo.isEmpty()) return false

        val nomeFinal = if (nomeLimpo.endsWith(".pdf", ignoreCase = true)) nomeLimpo else "$nomeLimpo.pdf"
        val origem = java.io.File(arquivo.caminho)
        val destino = java.io.File(origem.parentFile, nomeFinal)

        if (destino.exists()) return false
        val ok = origem.renameTo(destino)
        if (ok) carregarPdfs()
        return ok
    }

    /**
     * Exclui o arquivo do armazenamento.
     */
    fun excluirPdf(arquivo: ArquivoPdf): Boolean {
        val ok = java.io.File(arquivo.caminho).delete()
        if (ok) carregarPdfs()
        return ok
    }
}