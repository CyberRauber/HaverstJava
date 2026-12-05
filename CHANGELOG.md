# Histórico de versões

## 0.4.0 — Progressão por recursos e automação mobile

- Colheita de grama produz feno e a grama regenera após dois ciclos.
- Movimento básico e colheita são as ações iniciais; variáveis, operadores, laços, condições, sensores, preparação, plantio, irrigação, funções e mineração são desbloqueados gradualmente com recursos e pré-requisitos.
- Desbloqueios da linguagem e estado da grama são persistidos no save versão 6; saves antigos continuam carregáveis.
- Execução visual do programa com intervalo entre comandos, cancelamento e limite de tempo apropriado para acompanhar o drone.
- Toque no campo seleciona/inspeciona o terreno em vez de teletransportar o drone.
- Interface da fazenda e pesquisa reorganizadas para separar linguagem e tecnologias da fazenda.
- Viewport móvel ajustado para aproveitar melhor telas altas.
- APK Android atualizado para 0.4.0 (versionCode 6).

## 0.3.1 — Correções de núcleo e compilação na nuvem

- Corrigidas referências ausentes de estatísticas e somatórios de recursos que impediam a compilação do núcleo.
- Estatísticas agora são serializadas no save versão 5 e preservadas ao restaurar; saves das versões anteriores continuam aceitos sem as métricas novas.
- Corrigido cenário automatizado de movimentação de dois drones para testar colisão de forma consistente.
- Corrigidos os comandos manuais de preparar, plantar e irrigar para atuarem no drone selecionado; colheitas e vendas manuais agora atualizam as estatísticas.
- Adicionado workflow GitHub Actions para executar os testes, compilar os módulos desktop/Android e publicar o APK debug como artifact.
- Adicionado guia de build e instalação usando apenas Android/Termux.
- Atualizada a versão Android para 0.3.1 (versionCode 4).

## 0.3.0 — Jogo educativo jogável

- Interpretador com lexer, parser, AST, validação semântica e limites de execução.
- Seis missões de aprendizagem Java.
- Fazenda, culturas, solo, irrigação, comércio e armazém.
- Árvores/arbustos colecionáveis e produção de madeira.
- Mina em camadas, minérios, brocas e pesquisas.
- Até quatro drones, programas individuais, posições independentes e bloqueio básico de colisões.
- Editor com teclado mobile, indentação automática, números de linha e destaque por linha.
- Simulação isolada, salvamento automático/manual e backup local.
- Sprites e áudio originais do projeto.
- Cliente Android e cliente Desktop libGDX.

## Limitações conhecidas

- Sem execução concorrente de drones/scheduler global; o jogador escolhe e executa cada drone.
- Depuração passo a passo, breakpoint, histórico extenso e sugestões contextuais ainda não implementados.
- A linguagem é um subconjunto didático de Java, não o compilador Java completo.
- O APK compila em GitHub Actions, mas a execução final ainda precisa ser validada no dispositivo Android físico.
