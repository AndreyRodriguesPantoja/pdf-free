package com.andrey.pdffree.model

import android.net.Uri

/**
 * Representa um arquivo PDF encontrado no celular.
 */
data class ArquivoPdf(
    val nome: String,
    val caminho: String,
    val uri: Uri,
    val tamanhoBytes: Long,
    val dataModificacao: Long
)