package com.andrey.pdffree.ui.lista

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.andrey.pdffree.model.ArquivoPdf
import com.andrey.pdffree.viewmodel.EstadoLista
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Opções de ordenação da lista. */
enum class OrdemLista(val rotulo: String) {
    DATA("Recentes"),
    NOME("Nome"),
    TAMANHO("Tamanho")
}

/**
 * Tela exibida enquanto o usuário ainda não concedeu o acesso aos arquivos.
 */
@Composable
fun TelaPermissao(onConceder: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Folder,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "PDF FREE",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Para mostrar os PDFs salvos no seu celular, o app precisa de permissão para acessar os arquivos.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Button(
            onClick = onConceder,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Conceder acesso", style = MaterialTheme.typography.titleMedium)
        }
    }
}

/**
 * Tela principal: cabeçalho, busca, ordenação e lista de PDFs.
 * Toque curto abre o arquivo. Toque longo abre o menu de ações.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TelaListaPdf(
    estado: EstadoLista,
    onAbrir: (ArquivoPdf) -> Unit,
    onRenomear: (ArquivoPdf, String) -> Boolean,
    onExcluir: (ArquivoPdf) -> Boolean,
    onCompartilhar: (ArquivoPdf) -> Unit,
    onAtualizar: () -> Unit
) {
    var arquivoSelecionado by remember { mutableStateOf<ArquivoPdf?>(null) }
    var mostrarRenomear by remember { mutableStateOf(false) }
    var mostrarExcluir by remember { mutableStateOf(false) }
    var busca by remember { mutableStateOf("") }
    var ordem by remember { mutableStateOf(OrdemLista.DATA) }

    // Filtra pelo nome e ordena. Recalcula só quando algo muda.
    val exibidos = remember(estado.arquivos, busca, ordem) {
        val filtrados = estado.arquivos.filter {
            it.nome.contains(busca.trim(), ignoreCase = true)
        }
        when (ordem) {
            OrdemLista.DATA -> filtrados.sortedByDescending { it.dataModificacao }
            OrdemLista.NOME -> filtrados.sortedBy { it.nome.lowercase() }
            OrdemLista.TAMANHO -> filtrados.sortedByDescending { it.tamanhoBytes }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Cabecalho(total = estado.arquivos.size, onAtualizar = onAtualizar)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar PDF pelo nome") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (busca.isNotEmpty()) {
                    IconButton(onClick = { busca = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar busca")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OrdemLista.entries.forEach { opcao ->
                FilterChip(
                    selected = ordem == opcao,
                    onClick = { ordem = opcao },
                    label = { Text(opcao.rotulo) }
                )
            }
        }

        when {
            estado.carregando -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Procurando PDFs...",
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }

            estado.erro != null -> {
                Text(
                    text = estado.erro,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            estado.arquivos.isEmpty() -> {
                EstadoVazio(
                    icone = Icons.Default.PictureAsPdf,
                    titulo = "Nenhum PDF encontrado",
                    detalhe = "Quando você salvar um PDF no celular, ele aparecerá aqui."
                )
            }

            exibidos.isEmpty() -> {
                EstadoVazio(
                    icone = Icons.Default.Search,
                    titulo = "Nenhum resultado",
                    detalhe = "Tente buscar por outro nome."
                )
            }

            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(exibidos, key = { it.caminho }) { arquivo ->
                        CartaoPdf(
                            arquivo = arquivo,
                            onClick = { onAbrir(arquivo) },
                            onLongClick = { arquivoSelecionado = arquivo }
                        )
                    }
                }
            }
        }
    }

    // Menu de ações (aparece ao segurar um item)
    arquivoSelecionado?.let { arquivo ->
        ModalBottomSheet(onDismissRequest = { arquivoSelecionado = null }) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = arquivo.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                AcaoMenu(
                    texto = "Compartilhar",
                    icone = Icons.Default.Share,
                    onClick = {
                        onCompartilhar(arquivo)
                        arquivoSelecionado = null
                    }
                )
                AcaoMenu(
                    texto = "Renomear",
                    icone = Icons.Default.Edit,
                    onClick = { mostrarRenomear = true }
                )
                AcaoMenu(
                    texto = "Excluir",
                    icone = Icons.Default.Delete,
                    onClick = { mostrarExcluir = true }
                )
            }
        }
    }

    // Diálogo de renomear
    if (mostrarRenomear && arquivoSelecionado != null) {
        val arquivo = arquivoSelecionado!!
        var novoNome by remember(arquivo) {
            mutableStateOf(arquivo.nome.removeSuffix(".pdf"))
        }
        var erroNome by remember(arquivo) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarRenomear = false },
            title = { Text("Renomear PDF") },
            text = {
                Column {
                    OutlinedTextField(
                        value = novoNome,
                        onValueChange = {
                            novoNome = it
                            erroNome = null
                        },
                        label = { Text("Novo nome") },
                        singleLine = true,
                        isError = erroNome != null
                    )
                    erroNome?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (onRenomear(arquivo, novoNome)) {
                        mostrarRenomear = false
                        arquivoSelecionado = null
                    } else {
                        erroNome = "Nome vazio ou já existe um arquivo com este nome."
                    }
                }) { Text("Salvar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRenomear = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo de confirmação de exclusão
    if (mostrarExcluir && arquivoSelecionado != null) {
        val arquivo = arquivoSelecionado!!
        AlertDialog(
            onDismissRequest = { mostrarExcluir = false },
            title = { Text("Excluir PDF?") },
            text = { Text("\"${arquivo.nome}\" será apagado do celular. Essa ação não pode ser desfeita.") },
            confirmButton = {
                Button(onClick = {
                    onExcluir(arquivo)
                    mostrarExcluir = false
                    arquivoSelecionado = null
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarExcluir = false }) { Text("Cancelar") }
            }
        )
    }
}

/** Cabeçalho com a marca, a contagem de arquivos e o botão de atualizar. */
@Composable
private fun Cabecalho(total: Int, onAtualizar: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PDF FREE",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$total arquivo(s) no celular",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onAtualizar) {
            Icon(Icons.Default.Refresh, contentDescription = "Atualizar lista")
        }
    }
}

/** Card de cada PDF: ícone à esquerda, nome, tamanho e data. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CartaoPdf(
    arquivo: ArquivoPdf,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = arquivo.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatarTamanho(arquivo.tamanhoBytes)}  •  ${formatarData(arquivo.dataModificacao)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

/** Tela de estado vazio: ícone grande, título e explicação. */
@Composable
private fun EstadoVazio(icone: ImageVector, titulo: String, detalhe: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = detalhe,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/** Linha de uma ação do menu. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AcaoMenu(
    texto: String,
    icone: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icone, contentDescription = null)
        Text(text = texto, modifier = Modifier.padding(start = 16.dp))
    }
}

/** Converte bytes em KB ou MB para facilitar a leitura. */
private fun formatarTamanho(bytes: Long): String {
    val kb = bytes / 1024.0
    return if (kb < 1024) {
        String.format(Locale.forLanguageTag("pt-BR"), "%.0f KB", kb)
    } else {
        String.format(Locale.forLanguageTag("pt-BR"), "%.1f MB", kb / 1024.0)
    }
}

/** Formata a data no padrão brasileiro. */
private fun formatarData(millis: Long): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(Date(millis))
}