package com.andrey.pdffree.data

import android.net.Uri
import android.os.Environment
import com.andrey.pdffree.model.ArquivoPdf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Responsável por buscar os PDFs salvos no celular.
 */
class PdfRepository {

    /**
     * Varre o armazenamento externo em uma thread de fundo
     * e devolve a lista de PDFs encontrados, ordenada pelo mais recente.
     */
    suspend fun buscarPdfs(): List<ArquivoPdf> = withContext(Dispatchers.IO) {
        val raiz = Environment.getExternalStorageDirectory()
        val encontrados = mutableListOf<ArquivoPdf>()

        varrerPasta(raiz, encontrados)

        encontrados.sortedByDescending { it.dataModificacao }
    }

    /**
     * Percorre recursivamente as pastas, ignorando as ocultas
     * (que começam com ponto) e as do sistema Android.
     */
    private fun varrerPasta(pasta: File, resultado: MutableList<ArquivoPdf>) {
        val conteudo = pasta.listFiles() ?: return

        for (item in conteudo) {
            if (item.isDirectory) {
                if (!item.name.startsWith(".") && item.name != "Android") {
                    varrerPasta(item, resultado)
                }
            } else if (item.extension.equals("pdf", ignoreCase = true)) {
                resultado.add(
                    ArquivoPdf(
                        nome = item.name,
                        caminho = item.absolutePath,
                        uri = Uri.fromFile(item),
                        tamanhoBytes = item.length(),
                        dataModificacao = item.lastModified()
                    )
                )
            }
        }
    }
}