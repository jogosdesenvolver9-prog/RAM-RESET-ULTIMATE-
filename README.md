# RAM RESET ULTIMATE — KAIKODEV 2.0
Android nativo • Kotlin • Jetpack Compose • MVVM • Android 8.0+

## Funcionalidades
- RAM total/disponível e pressão via ActivityManager.MemoryInfo.
- PSS e heap Java do próprio app.
- Temperatura da bateria e percentual via broadcast oficial.
- Estado térmico Android 10+ quando disponível.
- SwapTotal/SwapFree de /proc/meminfo quando acessível; swap não é prova de ZRAM.
- Limpeza apenas do cache privado do RAM RESET, com relatório antes/depois.
- Histórico local limitado a 50 operações.
- Perfil econômico reduz a frequência de atualização do painel; não promete FPS.
- Atalhos para configurações oficiais do Android.
- Interface clara editorial em verde-sálvia, sem estética neon genérica.

## Limitações
Apps comuns não podem matar processos de terceiros nem limpar o cache de outros apps. O Android não oferece API pública geral para uso de RAM por aplicativo. O app não altera kernel, ZRAM, CPU ou configurações protegidas. Medições antes/depois não provam causalidade.

## Build
JDK 17, Android SDK Platform 35 e Gradle 8.11.1.
Na raiz: gradle testDebugUnitTest --no-daemon e gradle assembleDebug --no-daemon.
O GitHub Actions compila e publica o APK debug como artefato.
