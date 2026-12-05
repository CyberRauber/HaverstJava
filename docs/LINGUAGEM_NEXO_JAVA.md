# Linguagem Nexo Java

O editor aceita uma linguagem didática inspirada em Java. O código passa por **lexer → parser → AST → validação semântica → execução**. Ela é interpretada pelo jogo; não chama `javac`, não carrega classes e não executa bytecode fornecido pelo jogador.

## Estrutura de programa

O wrapper Java é opcional. Quando presente, o jogo executa `main` automaticamente:

```java
public class Main {
    public static void main(String[] args) {
        drone.till();
        drone.plant(WHEAT);
        drone.water();
    }
}
```

Também é permitido escrever instruções diretamente no editor:

```java
int ciclos = 3;
while (ciclos > 0) {
    drone.water();
    ciclos = ciclos - 1;
}
```

## Recursos aceitos

| Recurso | Suporte |
|---|---|
| Tipos | `int`, `double`, `boolean`, `String` |
| Variáveis | declaração, inicialização e atribuição |
| Operações | `+`, `-`, `*`, `/`, `%` |
| Comparação | `==`, `!=`, `<`, `<=`, `>`, `>=` |
| Lógica | `&&`, `||`, `!` |
| Decisões | `if`, `else if`, `else` |
| Repetição | `while`, `for` tradicional |
| Métodos | declaração, parâmetros, chamadas e `return` |
| Incremento | `i++`, `i--` e atribuição explícita |
| Comentários | `//` e `/* ... */` |
| Main | wrapper `public class Main` e `public static void main(String[] args)` |

O parser também aceita expressões entre parênteses, strings com escapes `\n`, `\t`, `\"` e concatenação textual com `+`.

## API do drone

Os argumentos simbólicos são nomes como `NORTH`, `WHEAT` ou `COPPER`, sem aspas.

| Comando | Retorno / comportamento |
|---|---|
| `drone.move(NORTH)` | `boolean`; tenta mover o drone ativo, respeitando limites e colisões |
| `drone.till()` | `boolean`; prepara o solo atual |
| `drone.plant(WHEAT)` | `boolean`; consome uma semente e planta uma cultura desbloqueada |
| `drone.water()` | `boolean`; irriga a cultura atual |
| `drone.harvest()` | `boolean`; colhe se madura e houver espaço |
| `drone.canHarvest()` | `boolean`; informa se a cultura atual está madura |
| `drone.chop()` / `drone.canChop()` | corta uma árvore e coleta madeira |
| `drone.gather()` / `drone.canGather()` | coleta madeira/galhos de um arbusto |
| `drone.getX()`, `drone.getY()` | coordenadas do drone ativo |
| `drone.getDirection()` | texto com `NORTH`, `EAST`, `SOUTH` ou `WEST` |
| `drone.getWorldSize()` | texto como `8x8` |
| `drone.getEntityType()` | cultura, `TREE`, `SHRUB` ou `NONE` |
| `drone.getGroundType()` | `SOIL` ou `GRASS` |
| `drone.getWater()` | `boolean`; indica se o terreno atual está irrigado |
| `drone.getCompanion()` | `NONE` ou identificador de drone companheiro |
| `drone.spawnDrone()` | cria um drone adicional após liberar a Oficina de automação; retorna seu ID |
| `drone.waitFor(condition)` | devolve o booleano recebido; não bloqueia nem cria uma thread |

## Outras APIs

| API | Comandos |
|---|---|
| Inventário | `inventory.getItemCount(WHEAT)` |
| Comércio | `shop.getCost(WHEAT)`, `shop.trade(WHEAT)` (também vende madeira e minérios) |
| Mineração | `mine.canMine()`, `mine.dig()`, `mine.getOre()`, `mine.descend()`, `mine.getDepth()` |
| Jogo | `game.getTickCount()` |
| Console | `console.log("mensagem")`, `console.clear()` |

Os recursos válidos são definidos em `Resource`: WHEAT, CARROT, PUMPKIN, SUNFLOWER, CACTUS, MUSHROOM, sementes, WOOD, STONE, COPPER, IRON e CRYSTAL. Árvores e arbustos estão posicionados em células específicas do talhão; árvores fornecem três unidades de madeira e arbustos uma. Nem todas as culturas começam desbloqueadas.

## Erros e segurança

Erros de sintaxe são reportados com linha e coluna. A validação semântica verifica variáveis, escopos, métodos, APIs e tipo booleano das condições.

Limites da versão: 65.536 caracteres por programa, 20.000 instruções por execução, 250 ms e profundidade de chamada 16. Não são aceitos `import`, acesso a arquivos ou rede, reflexão, processos, threads, bibliotecas externas, exceções, herança, `switch`, `break`, `continue`, arrays do jogador ou classes Java arbitrárias. O único formato de classe aceito é o wrapper didático `Main`.
