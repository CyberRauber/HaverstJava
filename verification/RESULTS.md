# Resultado de verificação — Nexo Rural 0.3.1

## Estado da revisão anterior (0.3.0)

A revisão 0.3.0 falhava nas verificações do núcleo por referências ausentes em `GameSession`, `GameSave` e `TechTree`. A tentativa de compilação de sintaxe contra stubs também apontou métodos ausentes na interface do jogo. Os logs históricos estão preservados com sufixo `0.3.0-failure`.

## Revisão atual (0.3.1)

- `./tools/check-core.sh`: **APROVADO**, 55 verificações determinísticas.
- O conjunto cobre comandos Java-like, variáveis, condicionais, laços, métodos, bloqueio de acesso arbitrário à JVM, limites de execução, seis missões, pesquisas, mineração, árvores, simulação, drones, colisões e save/restore incluindo estatísticas.
- Ações manuais de preparar, plantar, irrigar e colher agora usam o drone ativo; colheitas e vendas manuais atualizam as métricas.

## Ainda não verificado

- `gradle :core:test` com JUnit real.
- `gradle :lwjgl3:compileJava` com dependências reais libGDX.
- `gradle :android:assembleDebug` e geração do APK.
- Instalação, teste funcional ou desempenho em Poco X6 5G.

O ambiente de preparação não tem Gradle/Android SDK disponíveis. O workflow `.github/workflows/android-apk.yml` foi adicionado para executar as etapas acima em um runner GitHub Actions, mas **ainda não foi disparado** porque este projeto ainda não está em um repositório GitHub.
