# Proveniência de arte e áudio

- `source-sprite-sheet.png`: folha de sprites original gerada para Nexo Rural nesta conversa com OpenAI ImageGen. As 16 imagens foram recortadas em `sprites/`, o fundo verde uniforme foi removido e as imagens foram redimensionadas em nearest-neighbour para preservar o aspecto pixel-art.
- `audio/ambient_farm.wav`, `button.wav`, `harvest.wav` e `unlock.wav`: ondas sonoras originais sintetizadas por script local (senoides, envelopes e arpejo). Não usam músicas, samples ou efeitos de terceiros.
- A UI utiliza formas vetoriais libGDX como fallback se um sprite não puder ser carregado.

A folha-fonte está mantida para rastreabilidade; o jogo carrega os PNGs individuais em `sprites/`.
