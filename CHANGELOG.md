# Changelog

Formato: uma seção por versão publicada. A versão fica em `app/build.gradle.kts` (`verMajor`, `verMinor`, `verPatch`).

## [1.1.0] - em preparação

Primeira versão para a Google Play.

### Novo
- Português e inglês, com seletor de idioma (AUTO segue o sistema).
- Telas iniciais que explicam cada permissão, com aviso de divulgação da acessibilidade.
- Janela de apps recentes (cascata e dial) em um atalho na borda oposta à barra de navegação.
- Player de mídia em tela cheia, com animações de progressão (cassete, CD e futurista) e busca na faixa.
- Toque no cartão de mídia abre o app que está tocando; segurar abre o player.
- Gaveta: segurar um app por 2 s abre as informações do app no sistema.
- Toque em ARMAZ. abre o armazenamento do sistema.
- Cartão tocável nas notificações recém-chegadas; abrir e dispensar pelo painel.
- Reduzir efeitos (glitch, giros, pulsos e efeito de notificação em tela cheia).
- Ícone adaptativo, com versão monocromática.
- Seção Sobre em Config, com a versão.
- Notas: aba OBSIDIAN que abre a pasta de um vault (navegar, ler `.md` com links internos, estilos e imagens, compartilhar imagens, criar pastas e notas, editar, renomear e excluir).

### Alterado
- O app foi renomeado para Neonwire; nomes e termos ligados a outras marcas foram removidos da interface.
- Papel de parede do tema agora vem desligado por padrão.
- O bloco de notas passou a se chamar Notas (o texto é guardado sem criptografia).
- Coordenadas enviadas ao serviço de clima são arredondadas (~1 km).

### Removido
- Dependência de permissões liberadas por adb (economia de bateria direta e preto e branco do sistema).
- Permissões de estado do telefone e de NFC.
- Botões de teste dos efeitos.

### Corrigido
- Atalhos de navegação e de recentes que paravam depois de limpar os recentes: agora o app avisa, guia o ajuste e registra o motivo da parada.

### Segurança
- Com a tela bloqueada, a faixa de gesto, a barra de navegação, a janela de recentes e o cartão de notificação não aparecem nem respondem.
