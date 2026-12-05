# Como jogar

## Primeiros minutos

1. Entre em **Novo jogo**. Você começa com um drone, sementes de trigo e algumas moedas.
2. Toque em um quadrado do talhão. O drone ativo se desloca até ali; drones não podem ocupar o mesmo quadrado.
3. Toque em **Preparar**, depois **Plantar**, selecione a cultura disponível e **Irrigar**.
4. Use **Avançar dia** para aumentar o estágio de crescimento das plantas irrigadas.
5. Quando o terreno estiver pronto, toque em **Colher**. O produto vai para o inventário.
6. Mova-se até árvores e arbustos do mapa (eles aparecem como elementos do cenário) para coletar madeira com `drone.chop()` ou `drone.gather()`. Árvores fornecem três unidades; arbustos fornecem uma.
7. Venda itens no Armazém e use as moedas para comprar sementes e pesquisas.

## Aprender programando

Abra **Código**. O exemplo da missão atual aparece no editor. Toque na área de código para abrir o teclado do Android (ou use o teclado físico no Desktop). Execute o programa e observe o drone agir.

- **Executar**: altera a fazenda e os recursos reais.
- **Simular**: executa em uma cópia da fazenda; é adequado para testar rotas e condições sem gastar sementes/minérios do save.
- **Documentação**: lista a sintaxe e os comandos da API interna.
- **Salvar**: grava manualmente. Há também salvamento automático após alterações no código e ações do jogo.

A execução tem limite de 20.000 instruções e 250 ms por programa. Um loop infinito é encerrado com mensagem de erro, sem executar código Java arbitrário.

## Drones

A pesquisa **Oficina de automação** libera até quatro drones. Use **Drone** na fazenda para alternar o ativo. Cada drone guarda seu próprio programa e coordenadas; o mundo e o inventário são compartilhados. Se um drone tentar entrar em uma célula ocupada, `drone.move(...)` retorna `false`.

## Mineração

Entre em **Mina** e toque em uma célula para posicionar o drone de mineração. Use as setas e **Minerar**. Depósitos mais duros exigem brocas melhores. A pesquisa **Mineração profunda** libera camadas adicionais.

## Salvamento

O save é offline, armazenado na área local do aplicativo. Ele contém terreno, progresso, culturas, recursos, moedas, programas por drone, drone ativo, mina, tecnologias e missões concluídas. O serviço escreve um arquivo temporário e mantém uma cópia `.bak` do save anterior para recuperação.
