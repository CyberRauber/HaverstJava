# Build e testes

## Ferramentas

- JDK 17 como alvo (`sourceCompatibility` / `targetCompatibility` Java 17)
- Gradle 8.13
- Android Gradle Plugin 8.13.2
- Android SDK Platform 36 / Build Tools instalados
- libGDX 1.14.2

O projeto ainda não inclui o `gradle-wrapper.jar`. O workflow `.github/workflows/android-apk.yml` instala Gradle 8.13 no runner do GitHub Actions, sem depender de Gradle instalado no aparelho do jogador.

## Teste sem SDK / sem Gradle

```bash
./tools/check-core.sh
```

O script compila com `javac` os pacotes Java puros e executa um conjunto de verificações determinísticas: wrapper `Main`, variáveis, decisões, laços, métodos, rejeição de APIs não permitidas, limite de instruções, missões, pesquisa, mineração, simulação, save/restore e múltiplos drones.

## Testes JUnit

O módulo `core` contém testes JUnit 5 em `core/src/test/java`. Quando Gradle e dependências estiverem disponíveis:

```bash
gradle :core:test
```

## Compilação na nuvem pelo celular

O workflow `Build Android APK` executa `:core:test`, `:lwjgl3:compileJava` e `:android:assembleDebug`. O APK é disponibilizado no artifact `Nexo-Rural-debug-APK` por 14 dias. Consulte [ANDROID_PELO_CELULAR.md](ANDROID_PELO_CELULAR.md) para publicar o código e baixar o APK pelo Android.

## Build de Desktop / Android

```bash
gradle :lwjgl3:run
gradle :android:assembleDebug
```

O APK debug será gerado em `android/build/outputs/apk/debug/`; o nome exato do arquivo é determinado pelo Android Gradle Plugin.

## Evidência disponível nesta preparação

Executado nesta revisão: `javac` nos módulos Java puros e `tools/check-core.sh` (55 verificações aprovadas). Os registros da falha anterior 0.3.0 foram mantidos em `verification/*0.3.0-failure.log`. Também foi feita uma compilação de sintaxe de `NexoRuralGame`, `SaveService` e launcher desktop contra stubs locais da API libGDX para detectar erros Java; isso não substitui compilar contra as bibliotecas reais.

Não executado: Gradle real, resolução Maven, JUnit via Gradle, empacotamento APK, instalação Android, teste em Poco X6 5G, benchmark, assinatura ou validação de áudio no dispositivo. O ambiente não tinha Gradle nem Android SDK e não conseguia acessar repositórios de dependência.
