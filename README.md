# RAM RESET ULTIMATE 3.0 — KAIKODEV

Android nativo • Kotlin • Jetpack Compose • MVVM • Android 8.0+

## O que o aplicativo realmente faz

- Lê RAM total, RAM disponível, limite de pouca memória e o sinal oficial de baixa memória com `ActivityManager.MemoryInfo`.
- Mostra PSS e heap Java do próprio RAM RESET, sem fingir que essas leituras representam outros aplicativos.
- Calcula uma estimativa de RAM usada como total menos disponível. O Android também usa RAM livre para cache.
- Mede o espaço livre e total da partição de dados interna com `StatFs`.
- Mede a quantidade de arquivos nos diretórios de cache pertencentes ao próprio RAM RESET.
- Limpa os diretórios `cacheDir`, `codeCacheDir` e cache externo deste aplicativo; compara o tamanho antes e depois.
- Lê percentual, temperatura, estado, saúde reportada e tecnologia da bateria quando informados pelo dispositivo.
- Lê o estado térmico público do Android 10+ quando disponível.
- Exibe fabricante, modelo, versão do Android, nível de API, patch de segurança, número de núcleos visíveis e ABI principal.
- Exibe o tipo de conexão ativa e o indicador de rede tarifada fornecidos pelo Android.
- Lê SwapTotal e SwapFree de `/proc/meminfo` quando o acesso é permitido. Isso não confirma que o dispositivo usa ZRAM.
- Salva localmente até 50 relatórios de limpeza.
- Abre telas oficiais de armazenamento, aplicativos, bateria, Wi-Fi, tela e informações do telefone.
- O perfil econômico reduz apenas a frequência de atualização do painel do RAM RESET. Não promete FPS adicional em jogos.

## Limites reais do Android sem root

Um aplicativo comum não pode apagar o cache privado de todos os outros aplicativos em lote, encerrar à força processos de terceiros, controlar CPU/kernel, redimensionar ZRAM ou alterar configurações protegidas do sistema. O Android não fornece uma API pública geral que permita ler o consumo de RAM de cada app. Para limpeza global, o RAM RESET encaminha o usuário às telas oficiais do Android, onde as opções dependem do fabricante e da versão do sistema.

O botão de limpeza não apaga fotos, downloads, documentos, dados de usuário nem arquivos de outros aplicativos. Ele remove apenas arquivos temporários nos diretórios de cache do próprio RAM RESET.

## Projeto e compilação

Arquivos de build na raiz do repositório. Código-fonte Android dentro de `app/src`.

- JDK 17
- Android Gradle Plugin 9.4.1
- Gradle 9.9.3
- Kotlin 2.4.21
- Android SDK Platform 36 / Build Tools 36.0.0
- Min SDK 26 (Android 8.0)

Comandos:
```bash
gradle testDebugUnitTest --no-daemon
gradle assembleDebug --no-daemon
```

O GitHub Actions executa os testes, compila `app-debug.apk` e publica o arquivo como artefato quando a execução termina com sucesso.
