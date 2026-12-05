# Como jogar

## Primeiros minutos

1. Entre em Novo jogo. O campo começa com grama; colheita e movimento básico já estão liberados.
2. Abra Código e execute o programa inicial. Ele percorre uma fileira e colhe oito unidades de feno.
3. Volte à Fazenda para acompanhar o drone, os terrenos e o inventário. Toque em um terreno apenas para selecioná-lo/inspecioná-lo; isso não teletransporta o drone.
4. Abra Pesquisa e selecione a aba Linguagem. Use o feno para liberar variáveis, operadores e laços, respeitando os pré-requisitos.
5. Depois de liberar laços, programe uma rotina para percorrer novas fileiras e coletar mais recursos. A grama retorna após dois ciclos da fazenda.
6. Use a madeira coletada em árvores e arbustos para liberar funções próprias e comandos de mineração.
7. Desbloqueie preparação do solo, plantio, irrigação e novos recursos para avançar a produção. As tecnologias da fazenda ficam na aba Fazenda da pesquisa.

## Programar e executar

Abra Código, toque no painel de código e use o teclado do Android. O editor suporta linhas, indentação automática e destaque básico. Execute para ver o drone trabalhar no campo.

- Executar: altera a fazenda e o inventário reais. A rotina é executada com intervalo visual entre ações.
- Parar execução: solicita o cancelamento da rotina ativa.
- Simular: executa uma cópia isolada da fazenda e não altera os recursos/terrenos reais.
- Documentação: lista a sintaxe e os comandos da linguagem Nexo Java.
- Salvar: grava manualmente. Há também salvamento automático após alterações no código e ações do jogo.

A execução tem limite de 20.000 instruções. A execução visual aceita até 30 segundos para permitir que o jogador acompanhe os passos. A linguagem é um subconjunto controlado de Java; não executa classes arbitrárias, acesso a arquivos, rede ou processos.

## Pesquisa e progressão

A aba Linguagem libera comandos e estruturas com feno e madeira. Uma linha marcada como disponível pode ser comprada quando o inventário tem recursos suficientes; linhas bloqueadas ainda exigem seus pré-requisitos. A aba Fazenda mantém tecnologias pagas com moedas e nível, como sementes, brocas e a oficina de automação.

## Drones

A pesquisa Oficina de automação libera drones adicionais. Cada drone mantém programa e posição próprios; o campo e o inventário são compartilhados. Drones não podem ocupar a mesma célula. Nesta versão, o jogador seleciona e executa um drone por vez; não há ainda um agendador simultâneo para todos eles.

## Mineração

Entre em Mina para explorar depósitos. Use os controles de direção e Minerar para mover e coletar. Depósitos mais duros exigem brocas melhores; a pesquisa Mineração profunda libera camadas adicionais.

## Salvamento

O save é offline, armazenado na área local do aplicativo. Ele contém terreno, progresso, culturas, recursos, moedas, programas por drone, drone ativo, mina, tecnologias, desbloqueios da linguagem e missões concluídas. O serviço mantém uma cópia de backup do save anterior.

Importante ao atualizar da versão 0.3.2: saves antigos são carregados com os comandos antigos liberados para preservar programas e fazendas existentes. Para experimentar a progressão nova desde o começo, selecione Novo jogo.
