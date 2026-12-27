# PDF FREE

Aplicativo Android para listar, visualizar e gerenciar os arquivos PDF salvos no celular.

<p align="center">
  <a href="https://github.com/AndreyRodriguesPantoja/pdf-free/releases/latest/download/app-debug.apk">
    <img src="imagens/download.png" alt="Baixar APK" width="70" />
    &nbsp;&nbsp;
    <img src="imagens/android.png" alt="Android" width="70" />
    <br />
    <b>Baixar PDF FREE (APK)</b>
  </a>
</p>

Clique no botão acima para baixar o aplicativo direto no celular.
Ou acesse a [página de releases](https://github.com/AndreyRodriguesPantoja/pdf-free/releases) para ver todas as versões.

## Como instalar no celular

1. Baixe o arquivo `free-pdf.apk` pelo botão acima.
2. Abra o arquivo no celular. Se aparecer um aviso, permita a instalação para o navegador ou gerenciador de arquivos (**Configurações → Instalar apps desconhecidos**).
3. Ao abrir o PDF FREE, toque em **Conceder acesso** e ligue a permissão **Permitir gerenciamento de todos os arquivos**.

Sem anúncios, sem login e sem conexão com a internet.
## Funcionalidades

- Lista todos os PDFs encontrados no armazenamento do celular
- Busca pelo nome do arquivo
- Ordenação por data, nome ou tamanho
- Visualização do PDF página por página
- Lembra a última página lida de cada arquivo
- Compartilhar, renomear e excluir (toque longo no arquivo)

Sem anúncios, sem login e sem conexão com a internet.

## Tecnologias

- Kotlin
- Jetpack Compose com Material 3
- Arquitetura MVVM (ViewModel e StateFlow)
- Coroutines (leitura de arquivos em segundo plano)
- `PdfRenderer` (renderização nativa do PDF)
- `FileProvider` (compartilhamento seguro de arquivos)
- SharedPreferences (memória da última página)

## Arquitetura

```
com.andrey.pdffree
├── model/          → ArquivoPdf (dados de um PDF)
├── data/           → PdfRepository (busca os arquivos no armazenamento)
├── viewmodel/      → PdfListViewModel e PdfViewerViewModel (estado das telas)
├── ui/
│   ├── lista/      → tela de permissão e lista de PDFs
│   ├── visualizador/ → tela que mostra o PDF
│   └── theme/      → cores e tipografia da marca
└── MainActivity.kt → decide qual tela exibir
```

## Permissões

- `MANAGE_EXTERNAL_STORAGE` (Android 11 ou superior): necessária para encontrar PDFs em qualquer pasta do celular. O usuário concede o acesso na tela do sistema, aberta pelo próprio botão do app.
- `READ_EXTERNAL_STORAGE` (Android 10 ou anterior).

## Como executar

1. Clone o repositório:
