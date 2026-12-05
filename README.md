# Nexo Rural — Aprenda Java automatizando uma fazenda

**Nexo Rural** é um jogo educativo offline, em Java/libGDX, no qual você aprende programação ao controlar drones, produzir recursos, explorar uma mina e desbloquear tecnologias.

O projeto possui clientes Android e Desktop. A lógica de jogo e o interpretador são Java puro no módulo `core`; libGDX é usado para renderização, áudio, entrada e ciclo de vida.

> **Estado desta entrega:** versão de desenvolvimento (0.4.0). Os caminhos principais — fazenda, editor, interpretador, seis aulas, inventário/comércio, mineração, pesquisa, múltiplos drones, simulação e save local — estão implementados. Ainda não é uma versão comercial final: a linguagem interna é um subconjunto didático de Java e algumas funções avançadas de automação/depuração ainda são incrementais.

## Como jogar

- **Fazenda:** o drone é controlado por código. Toque em um terreno para inspecioná-lo; a colheita de grama produz feno e regenera após ciclos.
- **Avançar dia:** cada ciclo faz as plantações irrigadas crescerem uma etapa.
- **Código:** abra o editor, toque no painel escuro e digite. O teclado do dispositivo aparece no Android. A linguagem começa limitada; variáveis, operadores, laços, condições, sensores, plantio e funções são liberados com feno, madeira e pré-requisitos. Enter cria uma nova linha com indentação automática.
- **Executar:** acompanha o drone no campo, com atraso entre ações e botão para interromper. **Simular:** roda uma cópia isolada da fazenda e não altera os recursos/terrenos reais.
- **Aulas:** conclua as seis missões usando os conceitos de Java apresentados.
- **Pesquisa:** compre tecnologias com moedas para liberar novas culturas, brocas e drones.
- **Mina:** selecione depósitos, mova o drone, minere e desça quando a tecnologia permitir.
- **Armazém:** compre sementes e venda colheitas. O inventário é compartilhado entre os drones.
- **Drones:** depois de pesquisar a Oficina de automação, troque o drone ativo na fazenda. Cada drone guarda seu próprio programa e posição; eles compartilham o mapa/inventário e não podem ocupar o mesmo terreno.

## Estrutura

```text
Nexo-Rural/
├── core/                 # Regras, mundo, editor/DSL e testes JUnit
├── android/              # Launcher e empacotamento Android
├── lwjgl3/               # Cliente desktop para desenvolvimento
├── assets/               # Sprites e áudio originais do jogo
├── docs/                 # Documentação de jogo, linguagem e build
├── tools/check-core.sh   # Testes executáveis sem Gradle/JUnit
└── settings.gradle
```

## Pré-requisitos para compilar

- JDK 17 (o código é compilado para Java 17; Gradle pode rodar com JDK 17 ou 21).
- Android Studio recente com Android SDK Platform 36 e Build Tools instalados para o APK.
- Gradle 8.13.
- Dependências Maven Central/Google disponíveis na primeira sincronização.

O projeto está fixado em libGDX 1.14.2, Android Gradle Plugin 8.13.2 e Gradle 8.13. Essa combinação está de acordo com os requisitos oficiais do AGP 8.13 (Gradle 8.13 e JDK 17). O ambiente usado para preparar esta entrega tinha JDK 21, mas não tinha Gradle, Android SDK nem acesso aos repositórios de dependências; por isso **não foi possível gerar ou verificar um APK neste ambiente**. A partir do celular, use o workflow GitHub Actions documentado em [Gerar APK usando somente o celular](docs/ANDROID_PELO_CELULAR.md); não é necessário Android Studio.

### Testar o núcleo Java sem Android SDK

Este comando compila os módulos independentes de libGDX e executa cenários reais do interpretador e da simulação:

```bash
./tools/check-core.sh
```

A verificação usa `javac` e não substitui o conjunto JUnit/Gradle.

### Desktop

Com Gradle 8.13 instalado e dependências acessíveis:

```bash
gradle :lwjgl3:run
```

### Android

No Android Studio, selecione a configuração `android` e execute em um emulador/dispositivo. Para gerar APK debug pelo terminal:

```bash
gradle :android:assembleDebug
```

O APK, se a compilação ocorrer, estará em `android/build/outputs/apk/debug/`.

## Documentação

- [Como jogar](docs/COMO_JOGAR.md)
- [Linguagem Nexo Java e API](docs/LINGUAGEM_NEXO_JAVA.md)
- [Aulas e progressão](docs/PROGRESSAO.md)
- [Arquitetura e segurança](docs/ARQUITETURA.md)
- [Build Android/Desktop e validação](docs/BUILD_E_TESTES.md)
- [Arte e áudio](assets/ART_PROVENANCE.md)

## Limites honestos desta versão

A linguagem do jogo **não é o compilador Java completo**. Ela interpreta um subconjunto controlado, com variáveis, operações, condicionais, laços, métodos, parâmetros, retornos e API do jogo. Arrays do jogador, imports, classes arbitrárias, herança, exceções e bibliotecas Java externas não são suportados. O runtime bloqueia acesso a arquivos/rede/processos/reflexão e aplica limites de caracteres, instruções, tempo e recursão.

Os drones possuem posição e programa individuais, colisão básica e inventário compartilhado. A execução é comandada pelo jogador, um drone por vez; ainda não há um scheduler concorrente avançado, roteamento automático de tráfego ou prioridades sofisticadas.

O teste de núcleo é executado localmente com `tools/check-core.sh`. **Nenhum teste em aparelho físico Android, build Gradle, APK assinado ou benchmark de Poco X6 foi executado nesta entrega.**

## Desenvolver e gerar APK usando apenas Android

Você pode trabalhar a partir do celular. O workflow GitHub Actions em `.github/workflows/android-apk.yml` executa os testes Java, compila os módulos desktop e Android e disponibiliza o APK de debug como artifact. Consulte [docs/ANDROID_PELO_CELULAR.md](docs/ANDROID_PELO_CELULAR.md). O script `tools/publish-to-github.sh` já aponta para `CyberRauber/HaverstJava` e simplifica o primeiro envio pelo Termux. A compilação roda na nuvem; não instale Android Studio/SDK no celular.
