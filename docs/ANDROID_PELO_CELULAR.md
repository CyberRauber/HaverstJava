# Gerar o APK usando somente o celular

Você não precisa compilar o jogo no Poco X6 5G. O GitHub Actions compila o projeto na nuvem; o celular é usado para enviar o código, acompanhar o resultado e instalar o APK.

## Configuração inicial pelo Android

O repositório já criado para este projeto é **https://github.com/CyberRauber/HaverstJava**. Não crie outro repositório.

1. Instale e abra o Termux. Dê acesso aos arquivos com `termux-setup-storage`.
2. Instale Git, unzip e GitHub CLI: `pkg update && pkg install git unzip gh`.
3. Baixe o ZIP do Nexo Rural, extraia-o na pasta Downloads e entre na pasta `Nexo-Rural-0.3.1`. No Termux, normalmente o caminho é `~/storage/downloads/Nexo-Rural-0.3.1`.
4. Entre na sua conta GitHub pelo navegador usando `gh auth login`. Escolha GitHub.com, HTTPS e autenticação pelo navegador. Depois execute `gh auth setup-git`.
5. Dentro da pasta do projeto, execute:

```sh
./tools/publish-to-github.sh
```

O script já está configurado para `CyberRauber/HaverstJava`. Ele preserva o README inicial que já existe no repositório, envia os arquivos do jogo para a branch `main` e não pede que você cole tokens ou senhas no chat.

## Gerar e baixar o APK

1. Depois do envio, abra https://github.com/CyberRauber/HaverstJava/actions.
2. Entre na execução chamada **Build Android APK**. O envio para `main` inicia a compilação automaticamente.
3. Aguarde o resultado. Verde significa que os testes e a compilação passaram; vermelho indica falha e permite abrir os logs para identificar o problema.
4. Na execução concluída com sucesso, abra **Artifacts** e baixe `Nexo-Rural-debug-APK`.
5. Extraia o arquivo baixado e toque no APK para instalar. O Android poderá pedir autorização para instalar apps dessa origem.

O artifact fica disponível por 14 dias. Você pode iniciar uma nova execução pela aba Actions quando precisar gerar outro APK.

## Atualizar o projeto depois

Depois do primeiro envio, use o Termux dentro da mesma pasta do projeto:

```sh
git add .
git commit -m "Atualiza Nexo Rural"
git push
```

Cada envio para `main` inicia uma nova compilação.

## Limitações importantes

- O APK gerado é de **debug**, destinado a testes no seu aparelho. Não é uma versão assinada para publicação na Play Store.
- Um build verde comprova que os testes automatizados e o empacotamento passaram no runner Linux. Ainda é necessário instalar e testar o jogo no Poco X6 5G.
- Você não precisa instalar Java, Gradle, Android SDK ou Android Studio no celular.
