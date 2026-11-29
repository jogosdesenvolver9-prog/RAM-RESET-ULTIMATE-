# RAM RESET ULTIMATE 3.0 — KAIKODEV

Android nativo • Kotlin • Jetpack Compose • MVVM • Android 8.0+

## Funcionalidades reais
- RAM total/disponível, limite de baixa memória e sinal oficial via ActivityManager.MemoryInfo.
- PSS e heap Java do próprio RAM RESET.
- Estimativa de RAM em uso identificada como total menos disponível.
- Armazenamento total/livre na partição de dados interna via StatFs.
- Tamanho dos diretórios de cache pertencentes ao RAM RESET.
- Limpeza dos diretórios cacheDir, codeCacheDir e cache externo deste app, com medição antes/depois.
- Percentual, temperatura, estado, saúde reportada e tecnologia da bateria quando disponíveis.
- Estado térmico público do Android 10+.
- Fabricante, modelo, Android, API, patch de segurança, número de CPUs visíveis e ABI.
- Tipo de conexão e indicador de rede tarifada.
- SwapTotal/SwapFree em /proc/meminfo quando acessível; isso não prova a presença de ZRAM.
- Histórico local de até 50 operações.
- Atalhos para as telas oficiais de armazenamento, aplicativos, bateria, Wi-Fi, tela e informações do telefone.
- Perfil econômico que reduz somente a frequência de atualização da interface deste aplicativo.

## Limites reais sem root
Um aplicativo Android comum não pode limpar o cache privado de todos os outros apps em lote, encerrar à força seus processos, controlar CPU/kernel, redimensionar ZRAM ou alterar configurações protegidas. O Android não oferece API pública geral para ler o uso de RAM de todos os aplicativos. Para limpeza global, o RAM RESET abre as telas oficiais do sistema, onde as opções dependem do fabricante e da versão.

A limpeza interna não apaga fotos, downloads, documentos, dados de usuário ou arquivos de outros aplicativos. Ela remove somente arquivos temporários dos caches do RAM RESET.

## Build
- JDK 17
- Android Gradle Plugin 9.4.1 (Kotlin integrado)
- Gradle 9.9.3
- Kotlin 2.4.21 via plugin Compose
- Android SDK Platform 37 / Build Tools 37.0.0
- Compose BOM 2026.11.01
- Activity 1.13.0 / Core KTX 1.19.1 / Lifecycle 2.11.1
- minSdk 26 / targetSdk 36

Na raiz do repositório:
```bash
gradle testDebugUnitTest --no-daemon
gradle assembleDebug --no-daemon
```

O GitHub Actions executa os testes, compila app-debug.apk e publica o arquivo como artefato somente quando a execução termina com sucesso.
