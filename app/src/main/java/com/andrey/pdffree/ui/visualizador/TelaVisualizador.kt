package com.andrey.pdffree.ui.visualizador

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.snapshotFlow
import com.andrey.pdffree.model.ArquivoPdf
import com.andrey.pdffree.viewmodel.PdfViewerViewModel

/**
 * Mostra o PDF aberto, uma página abaixo da outra.
 * Mostra "página atual / total" e lembra onde o usuário parou.
 */
@Composable
fun TelaVisualizador(arquivo: ArquivoPdf, onVoltar: () -> Unit) {
    val viewModel: PdfViewerViewModel = viewModel(key = arquivo.caminho)
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val prefs = remember { context.getSharedPreferences("leitura_pdf", Context.MODE_PRIVATE) }
    val chave = "pagina_${arquivo.caminho.hashCode()}"
    val listState = rememberLazyListState()
    var restaurado by remember { mutableStateOf(false) }

    LaunchedEffect(arquivo.caminho) {
        viewModel.abrir(arquivo.caminho)
    }

    // Quando o PDF terminar de abrir, volta para a última página lida
    LaunchedEffect(estado.totalPaginas) {
        if (estado.totalPaginas > 0 && !restaurado) {
            val salva = prefs.getInt(chave, 0).coerceIn(0, estado.totalPaginas - 1)
            if (salva > 0) listState.scrollToItem(salva)
            restaurado = true
        }
    }

    // Salva a página visível enquanto o usuário rola (só depois de restaurar)
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { indice ->
            if (restaurado) prefs.edit().putInt(chave, indice).apply()
        }
    }

    val paginaAtual by remember {
        derivedStateOf { listState.firstVisibleItemIndex + 1 }
    }

    val densidade = LocalDensity.current.density
    val larguraPx = (LocalConfiguration.current.screenWidthDp * densidade).toInt()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Column(modifier = Modifier.padding(start = 4.dp).weight(1f)) {
                Text(
                    text = arquivo.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                estado.carregando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                estado.erro != null -> {
                    Text(
                        text = estado.erro ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(estado.totalPaginas) { indice ->
                            PaginaPdf(
                                viewModel = viewModel,
                                indice = indice,
                                larguraPx = larguraPx
                            )
                        }
                    }
                }
            }
        }

        // Rodapé com o indicador de página
        if (estado.totalPaginas > 0) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$paginaAtual / ${estado.totalPaginas}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
            }
        }
    }
}

/**
 * Renderiza uma única página. Enquanto não fica pronta, mostra um indicador.
 */
@Composable
private fun PaginaPdf(
    viewModel: PdfViewerViewModel,
    indice: Int,
    larguraPx: Int
) {
    val imagem by produceState<ImageBitmap?>(initialValue = null, indice, larguraPx) {
        value = viewModel.renderizarPagina(indice, larguraPx)?.asImageBitmap()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp),
        contentAlignment = Alignment.Center
    ) {
        val pronta = imagem
        if (pronta != null) {
            Image(
                bitmap = pronta,
                contentDescription = "Página ${indice + 1}",
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            CircularProgressIndicator()
        }
    }
}