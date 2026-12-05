# Progressão por recursos e programação

A progressão tem duas trilhas conectadas: desbloqueios da linguagem, pagos com recursos produzidos no campo, e tecnologias da fazenda, pesquisadas com moedas e nível. O jogador começa com poucas instruções e libera novas ferramentas conforme produz.

## Início

- A colheita de grama (drone.harvest()) produz FENO.
- O movimento básico (drone.move(...)) fica disponível desde o início para que o drone possa percorrer o campo e coletar recursos.
- A grama colhida volta a crescer depois de dois ciclos da fazenda.
- O primeiro programa coleta uma fileira de grama; a partir daí, o jogador pode escrever rotinas próprias para continuar produzindo.

## Desbloqueios da linguagem

| Recurso/etapa | Desbloqueio | Custo | Pré-requisito |
|---|---|---:|---|
| Inicial | Colheita | Inicial | — |
| Inicial | Movimento do drone | Inicial | Colheita |
| Feno | Variáveis | 2 | Colheita |
| Feno | Operadores | 2 | Variáveis |
| Feno | Laços de repetição | 4 | Variáveis e operadores |
| Feno | Decisões (if/else) | 4 | Operadores |
| Feno | Sensores do campo | 4 | Movimento |
| Feno | Preparação do solo | 4 | Movimento |
| Feno | Plantio | 4 | Preparação do solo |
| Feno | Irrigação | 4 | Plantio |
| Madeira | Funções próprias | 3 | Variáveis e laços |
| Madeira | Comandos de mineração | 6 | Sensores |

Os pré-requisitos são verificados pelo jogo, e a linguagem recusa comandos que ainda não foram desbloqueados. A pesquisa mostra quais itens estão disponíveis, bloqueados ou já liberados. Os desbloqueios e o estado da grama são gravados no save versão 6.

## Aulas

| Aula | Conceito | Critério principal |
|---|---|---|
| 01 · Primeiro voo | Sequência | Colher grama para obter feno |
| 02 · Estoque inteligente | Variáveis | Declarar e usar uma variável |
| 03 · Colheita cuidadosa | Decisões | Usar if e drone.canHarvest() |
| 04 · Trabalho repetitivo | Laços | Usar while ou for |
| 05 · Rotina reutilizável | Funções | Declarar e chamar um método |
| 06 · Abaixo da superfície | Mineração | Usar mine.dig() ou mine.descend() |

Concluir uma aula concede moedas e XP. O nível continua sendo derivado do XP, mas não substitui o custo em recursos e os pré-requisitos da linguagem.

## Tecnologias da fazenda

A segunda trilha usa moedas e níveis para irrigação eficiente, sementes de cenoura, brocas, oficina de automação, culturas avançadas, cultivo xerófilo, laboratório de fungos e mineração profunda.

## Validação

O jogo valida sintaxe, comandos desbloqueados e o conceito associado à missão. A avaliação pedagógica ainda não compara eficiência entre soluções diferentes; a detecção de conclusão de cada aula utiliza o conteúdo e a execução do programa.
