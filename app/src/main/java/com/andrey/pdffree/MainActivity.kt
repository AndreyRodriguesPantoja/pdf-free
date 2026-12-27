package com.andrey.pdffree

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andrey.pdffree.model.ArquivoPdf
import com.andrey.pdffree.ui.lista.TelaListaPdf
import com.andrey.pdffree.ui.lista.TelaPermissao
import com.andrey.pdffree.ui.theme.PdfFreeTheme
import com.andrey.pdffree.ui.visualizador.TelaVisualizador
import com.andrey.pdffree.viewmodel.PdfListViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PdfFreeTheme {
                AppPdfFree()
            }
        }
    }
}

/**
 * Decide o que mostrar: a tela de permissão, a lista de PDFs ou o visualizador.
 */
@Composable
fun AppPdfFree(viewModel: PdfListViewModel = viewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var temPermissao by remember { mutableStateOf(verificarPermissao(context)) }
    // Arquivo que está aberto no momento. Nulo significa que a lista está visível.
    var arquivoAberto by remember { mutableStateOf<ArquivoPdf?>(null) }

    // Quando o usuário volta da tela de configurações, verifica de novo a permissão
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                temPermissao = verificarPermissao(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observador) }
    }

    // Para Android 10 ou anterior: pedido de permissão comum (caixa de diálogo)
    val pedirPermissaoAntiga = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        temPermissao = concedida
    }

    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Informa o ViewModel sempre que a permissão mudar
    LaunchedEffect(temPermissao) {
        viewModel.atualizarPermissao(temPermissao)
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { espacamento ->
        Box(modifier = Modifier.padding(espacamento)) {
            val aberto = arquivoAberto

            when {
                !temPermissao -> {
                    TelaPermissao(
                        onConceder = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                abrirTelaAcessoTodosArquivos(context)
                            } else {
                                pedirPermissaoAntiga.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                            }
                        }
                    )
                }

                aberto != null -> {
                    // Botão "voltar" do celular fecha o PDF e volta à lista
                    BackHandler { arquivoAberto = null }
                    TelaVisualizador(
                        arquivo = aberto,
                        onVoltar = { arquivoAberto = null }
                    )
                }

                else -> {
                    TelaListaPdf(
                        estado = estado,
                        onAbrir = { arquivo -> arquivoAberto = arquivo },
                        onRenomear = { arquivo, novoNome -> viewModel.renomearPdf(arquivo, novoNome) },
                        onExcluir = { arquivo -> viewModel.excluirPdf(arquivo) },
                        onCompartilhar = { arquivo -> compartilharPdf(context, arquivo) },
                        onAtualizar = { viewModel.carregarPdfs()}
                    )
                }
            }
        }
    }
}

/**
 * Verifica se o app já tem acesso aos arquivos, de acordo com a versão do Android.
 */
private fun verificarPermissao(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
}

/**
 * Abre a tela do sistema "Acesso a todos os arquivos" já com o nosso app selecionado.
 */
@RequiresApi(Build.VERSION_CODES.R)
private fun abrirTelaAcessoTodosArquivos(context: Context) {
    val intent = Intent(
        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
        "package:${context.packageName}".toUri()
    )
    context.startActivity(intent)
}

/**
 * Abre o menu de compartilhamento do Android com o PDF.
 * Usa FileProvider porque apps externos não podem acessar o caminho direto.
 */
private fun compartilharPdf(context: Context, arquivo: ArquivoPdf) {
    val uri = androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        java.io.File(arquivo.caminho)
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartilhar PDF"))
}