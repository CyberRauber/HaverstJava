# Arquitetura

## Módulos

- `core`: modelos, regras de jogo, progressão, interpretador, serviços e UI libGDX.
- `android`: launcher Android, manifest, orientação portrait e teclado virtual.
- `lwjgl3`: cliente Desktop para testes de desenvolvimento.
- `assets`: sprites e áudio carregados offline por `Gdx.files.internal`.

## Lógica de jogo

`GameSession` é o ponto de composição. `FarmWorld` e `MineWorld` são modelos independentes da renderização. `Inventory`, `Shop`, `TechTree`, `Progression` e `DroneFleet` cuidam de seus respectivos domínios.

Os drones possuem posições individuais sobre uma grade compartilhada. `FarmWorld.move(droneId, direction)` impede sair do mapa e entrar em uma célula ocupada. O inventário e os terrenos são compartilhados. O jogador escolhe qual drone editar/executar; ainda não há execução concorrente nem roteador global de tarefas.

## Interpretador

`Lexer` transforma texto em tokens; `Parser` constrói AST; `SemanticAnalyzer` verifica nomes, escopos, chamadas/API e tipos de condições; `RuntimeContext` executa nós com limites e APIs whitelisted. Nenhuma classe de usuário é carregada/refletida e nenhuma instrução é enviada para o sistema operacional.

## Salvamento

`GameSave` é um DTO versionado serializado por libGDX JSON. `SaveService` grava `nexo-rural-save.json.tmp`, mantém `nexo-rural-save.json.bak` e substitui o save local. Em caso de corrupção, tenta recuperar o backup.

## UI

A UI usa `FitViewport` de 480×800, `ShapeRenderer`, `SpriteBatch`, `BitmapFont`, `InputAdapter`, teclado virtual, preferências locais para áudio e assets internos. A renderização é desacoplada das regras do jogo.
