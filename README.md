# Neonwire: launcher Android

Launcher para Android com visual neon/terminal retrofuturista (inspirado no gênero cyberpunk), feito em **Kotlin + Jetpack Compose**.
Nasceu como protótipo HTML e funciona em Android 8.0 ou mais novo.

---

## Sumário

1. [Recursos](#recursos)
2. [Requisitos e como abrir o projeto](#requisitos-e-como-abrir-o-projeto)
3. [Primeiro uso](#primeiro-uso)
4. [Guia da tela inicial](#guia-da-tela-inicial)
5. [Gestos e atalhos](#gestos-e-atalhos)
6. [Config do launcher](#config-do-launcher)
7. [Permissões e serviços](#permissões-e-serviços)
8. [Dicas de sistema](#dicas-de-sistema)
9. [Privacidade](#privacidade)
10. [Estrutura do projeto](#estrutura-do-projeto)
11. [Limites conhecidos](#limites-conhecidos)
12. [Problemas comuns](#problemas-comuns)
13. [O que ainda não existe](#o-que-ainda-não-existe)

---

## Recursos

- **Topo fixo:** relógio com efeito glitch, ícones de status (só aparecem os ativos), bateria com porcentagem e rede (nome do Wi-Fi ou MÓVEL).
- **Bateria animada:** carregando (brilho que varre o preenchimento), economia (contorno tracejado pulsando) e baixa (vermelha piscando).
- **Cartão de mídia:** controla o áudio que estiver tocando (anterior, pausar, próxima) com barra de progresso.
- **SKYWATCH:** previsão do tempo real (Open-Meteo), com as próximas horas e o dia seguinte.
- **NOTIFICAÇÕES:** painel próprio com formato configurável.
- **Faixa de data, Bluetooth e GPS:** Bluetooth e GPS só mudam de cor (ligado ou desligado).
- **RECENTES:** os últimos apps abertos pelo launcher.
- **DIAGNÓSTICO:** RAM, armazenamento, temperatura e bateria, com gráfico de RAM. Tocar abre a economia de bateria do sistema.
- **NÚCLEO:** gaveta de até 6 apps fixados por arrastar e soltar.
- **Dock editável:** botão APPS e 4 espaços para apps, também por arrastar e soltar.
- **Gaveta de apps:** semitransparente, com busca, abas (TUDO, TOOLS, GAMES, SOCIAL) e índice A–Z.
- **Barra de navegação oculta:** Voltar, Início e Recentes por cima de qualquer app, revelada ao deslizar a partir da borda (inferior, esquerda ou direita).
- **Paletas:** 25 de fábrica e paletas criadas por você (nome e cor de cada área).
- **Ícones:** monograma estilo terminal ou ícone real do app.
- **Filtros de tela:** cor da paleta, âmbar (descanso para os olhos) e escurecer, por cima de qualquer app, com intensidade ajustável.

---

## Requisitos e como abrir o projeto

| Item | Versão usada |
|---|---|
| Android Studio | Rabbit 2 (ou mais novo) |
| Android Gradle Plugin | 9.4.0 |
| Gradle | 9.6.0 |
| Plugin do compilador do Compose | 2.4.10 |
| Compose BOM | 2026.09.00 |
| `compileSdk` / `targetSdk` / `minSdk` | 37 / 36 / 26 |
| JDK | 17 ou mais novo (o do Studio serve) |


---

## Primeiro uso

1. Aperte o botão **Início** do celular e escolha **Neonwire** > **Sempre**. Alternativa: Config > Permissões > *Definir como launcher padrão*.
2. Abra a **Config** (segure o relógio, ou use o app "Config" na gaveta, ou o botão `[ SYS // CONFIG ]`).
3. Na seção **Permissões e serviços**, ative o que quiser usar:
   - **Acesso a notificações:** controle de mídia e painel NOTIFICAÇÕES.
   - **Serviço de acessibilidade:** botões de navegação por cima de qualquer app.
   - **Localização:** nome do Wi-Fi.
4. (Opcional) Digite latitude e longitude em *Previsão: coordenadas* para a previsão não depender da localização.

O launcher esconde as barras do sistema (modo imersivo). Deslize a partir da borda superior ou inferior para vê-las por um instante.

---

## Guia da tela inicial

De cima para baixo:

| Área | O que mostra | Toque |
|---|---|---|
| **Topo fixo** | Relógio, ícones de status ativos, bateria, rede | Relógio: abre o app Relógio. Segurar o relógio: abre a Config |
| **Cartão amarelo** | Mídia em reprodução e controles | Botões ◁◁ ❚❚ ▷▷. Sem acesso, o toque abre a liberação de notificações |
| **SKYWATCH // PREVISÃO** | Temperatura, condição e chance de chuva | Abre/fecha a previsão das próximas horas |
| **NOTIFICAÇÕES** | Notificações ativas | Abre a notificação. ✕ dispensa. `[ LIMPAR TUDO ]` dispensa todas |
| **Faixa de data** | Data, BLUETOOTH, GPS | Data: abre a Agenda. Bluetooth e GPS só mudam de cor |
| **RECENTES** | Últimos 8 apps abertos pelo launcher e há quanto tempo | Abre o app |
| **DIAGNÓSTICO** | RAM, ARMAZ., TEMP, BAT e gráfico de RAM | Abre a economia de bateria do sistema (veja [Energia](#energia)) |
| **NÚCLEO** | Até 6 apps fixados | Abre o app. Arrastar reorganiza |
| **Acesso rápido** | `[ SYS // CONFIG ]` `[ MAPS // NAV ]` `[ TERMUX // SHELL ]` | Abre a Config, o app de mapas e o Termux |
| **Dock** (fixa embaixo) | APPS + 4 apps | APPS abre a gaveta. Arrastar edita |

O topo fica parado quando a tela rola; o resto rola por baixo dele.

### Ícones de status (topo)

Aparecem só quando ativos: modo avião, silencioso, não perturbe, hotspot e alarme. São apenas indicadores, não ligam nem desligam nada.

### Rede

- Wi-Fi: mostra `WI-FI // nome-da-rede` (precisa da permissão de localização).
- Dados móveis: aparece só `MÓVEL` (o Android exige uma permissão sensível de estado do telefone para distinguir 4G e 5G, e o app não a usa).

---

## Gestos e atalhos

| Gesto | Resultado |
|---|---|
| Puxar para cima **a partir dos 10% inferiores da tela** (ou da dock) | Abre a gaveta de apps |
| Arrastar em qualquer outra região | Só rola a tela inicial |
| Puxar a barrinha do topo da gaveta para baixo | Fecha a gaveta |
| Botão Voltar | Fecha gaveta/Config e volta ao início |
| Botão Início | Volta à tela inicial |
| Segurar o relógio | Abre a Config |
| Tocar no relógio / na data | Abre Relógio / Agenda |
| **Segurar** um app e arrastar | Veja [Arrastar e soltar](#arrastar-e-soltar) |
| Deslizar da borda configurada para dentro | Mostra a barra Voltar / Início / Recentes (some em ~3 s) |

### Arrastar e soltar

Segure um app por meio segundo e arraste:

- **Da gaveta para a dock ou para o NÚCLEO:** fixa o app (a tela rola sozinha até o NÚCLEO e a linha sob o dedo acende).
- **Dentro de uma lista:** reorganiza (os dois apps trocam de lugar).
- **Entre a dock e o NÚCLEO:** copia o app para a outra lista.
- **Soltar fora de qualquer lista:** remove o app da lista de onde ele saiu (da gaveta, só cancela).

### Barra de navegação

Funciona com o serviço de acessibilidade ativo.

- **Posição:** inferior, esquerda ou direita. Nas laterais, ela fica a 45% da altura da tela (segundo terço, um pouco acima do meio).
- **Linha-guia:** fina linha na borda que indica onde deslizar (pode ser ocultada).
- **Afastamento da borda:** 0, 16, 32 ou 48 dp. Aumente se o deslize brigar com o gesto de voltar do sistema.
- **Botões:** ◁ Voltar, ○ Início, □ Recentes (acionam as ações do sistema).

---

## Config do launcher

As seções são retráteis: toque no título para abrir ou fechar.

| Seção | Opções |
|---|---|
| **Barra de navegação** | Posição, linha-guia, afastamento da borda |
| **Ícones dos apps** | Monograma ou ícone real |
| **Notificações** | Formato do painel (compacto, detalhado, oculto) e quantas mostrar (3, 5 ou 8) |
| **Paletas de cores** | 25 paletas de fábrica, criar, editar e apagar paletas próprias |
| **Filtros de tela** | Modo (desligado, paleta, âmbar, escuro) e intensidade |
| **Previsão: coordenadas** | Latitude e longitude opcionais |
| **Permissões e serviços** | Atalhos para cada permissão e para o launcher padrão. Se o serviço dos botões parar, aparece um aviso para desligar e ligar de novo |

### Criar uma paleta

1. Config > **Paletas de cores** > **+ CRIAR PALETA**.
2. Dê um nome e digite a cor de cada área em hexadecimal de 6 dígitos (ex.: `FCEE09`):

| Área | Para que serve |
|---|---|
| Destaque | Cor principal: textos, bordas, relógio |
| Acento | Cor secundária: previsão, rede, tags |
| Alerta | Bateria baixa, efeitos glitch, modo avião |
| Fundo / Fundo 2 | Degradê do plano de fundo |
| Painéis | Fundo dos painéis |
| Texto apagado | Textos de apoio |
| Desligado | Itens inativos (Bluetooth/GPS desligados) |

3. Confira a prévia e toque em **SALVAR**. A paleta é aplicada na hora.

A janela NÚCLEO usa a cor de **acento** da paleta, para se diferenciar dos RECENTES.

### Notificações

O visual das notificações do sistema (barra de cima e pop-ups) é controlado pelo próprio sistema e um launcher não consegue trocá-lo. O que o launcher personaliza é o **painel NOTIFICAÇÕES** da tela inicial:

- **Compacto:** uma linha por notificação (`APP // título`).
- **Detalhado:** app, horário, título e até duas linhas de texto.
- **Oculto:** só o nome do app (útil para privacidade).

### Energia

Tocar no **DIAGNÓSTICO** abre a tela de economia de bateria do sistema. Modos de desempenho próprios do fabricante são controlados pelo sistema e um app comum não consegue trocá-los.

### Filtros de tela

Em Config > **Filtros de tela** escolha o modo e a intensidade (20, 40, 60 ou 80%). O efeito aparece na hora, por cima de todos os apps, e não atrapalha os toques.

| Modo | O que faz |
|---|---|
| **Desligado** | Sem filtro |
| **Paleta** | Tinge a tela com a cor de destaque da paleta em uso |
| **Âmbar** | Tom quente para descansar os olhos (menos luz azul percebida) |
| **Escuro** | Escurece a tela |

Como funciona por trás:

- **Paleta, Âmbar e Escuro** são uma camada colorida translúcida desenhada pelo **serviço de acessibilidade**. Ele precisa estar ativo.
- Se o serviço parar (por exemplo, ao limpar os apps recentes), a camada some até ele ser religado.

---

## Permissões e serviços

| Permissão / serviço | Para que serve | Obrigatória? |
|---|---|---|
| `INTERNET` | Previsão do tempo | Para a previsão |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | Estado da rede | Sim (concedidas na instalação) |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Nome do Wi-Fi e previsão sem coordenadas | Opcional |
| `READ_PHONE_STATE` | Distinguir 4G e 5G | Opcional |
| **Acesso a notificações** | Cartão de mídia e painel NOTIFICAÇÕES | Opcional |
| **Serviço de acessibilidade** | Botões de navegação por cima de qualquer app | Opcional |

O serviço de acessibilidade **não lê o conteúdo da tela** (`canRetrieveWindowContent` desligado). Ele só desenha a faixa de gesto e a barra e dispara as ações Voltar, Início e Recentes.

---

## Dicas de sistema

- **Configurações restritas:** em versões recentes do Android, o sistema pode bloquear o serviço de acessibilidade de apps instalados fora da loja. Em Configurações > Apps > Neonwire, abra o menu ⋮ e escolha **Permitir configurações restritas**; depois ative o serviço.
- **Bateria:** em alguns sistemas a economia de bateria encerra serviços em segundo plano. Nas configurações de bateria do app, escolha **Sem restrições** e permita o **início automático**, se existir. Sem isso, a leitura de mídia, as notificações e os botões podem parar.
- **Recentes:** trave o app na lista de recentes para o sistema não fechá-lo.
- **Limpar todos os recentes:** esse gesto pode encerrar o processo do launcher e parar o serviço dos botões. Se isso acontecer, desligue e ligue o serviço nas configurações de acessibilidade (a Config avisa quando ele parou).
- **Gestos de tela cheia:** a faixa de gesto nas laterais pode competir com o gesto de voltar do sistema. Use a barra inferior ou aumente o afastamento da borda.

---

## Privacidade

- Tudo fica no aparelho (configurações, dock, NÚCLEO, recentes e paletas criadas).
- A **única conexão de rede** é a previsão do tempo para a Open-Meteo, que recebe as coordenadas usadas (manuais ou as da última localização), arredondadas para cerca de 1 km.
- O conteúdo das notificações é lido só para exibir no painel; não é salvo nem enviado.
- O app não tem anúncios, análise de uso nem contas.

---

## Estrutura do projeto

```
Neonwire/
├── .gitignore
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/app/neonwire/launcher/
        │   ├── MainActivity.kt   Activity de início, modo imersivo
        │   ├── NcApp.kt          Raiz do app: estados, camadas, arrastar e soltar
        │   ├── Home.kt           Tela inicial, cartão de mídia, relógio, dock
        │   ├── Drawer.kt         Gaveta de apps (busca, abas, índice A–Z)
        │   ├── Settings.kt       Tela de Config e criador de paletas
        │   ├── Drag.kt           Arrastar e soltar (dock e NÚCLEO)
        │   ├── Ui.kt             Componentes: painéis, ícones de status, bateria
        │   ├── Palette.kt        Paletas e ajudantes de cor
        │   ├── Prefs.kt          Configurações guardadas no aparelho
        │   ├── Apps.kt           Lista de apps instalados e ícones
        │   ├── Device.kt         Leitura de bateria, rede, modos, Bluetooth, GPS
        │   ├── Media.kt          Sessão de mídia (controle de áudio)
        │   ├── Notifs.kt         Serviço e lista de notificações
        │   ├── Weather.kt        Previsão do tempo (Open-Meteo)
        │   ├── NavService.kt     Serviço de acessibilidade: barra de navegação e camada de filtro
        │   └── Filters.kt        Regras dos filtros de tela
        └── res/
            ├── values/ (strings.xml, themes.xml)
            ├── xml/accessibility_service_config.xml
            └── drawable/ic_launcher.xml
```

### Onde mexer para...

| Quero... | Arquivo |
|---|---|
| Adicionar uma paleta de fábrica | `Palette.kt` (uma linha `pal(...)` na lista `Palettes`) |
| Mudar o que aparece na tela inicial | `Home.kt` (`HomeScreen`) |
| Mudar a quantidade de recentes | `Home.kt` (`recents.take(...)`) e `NcApp.kt` (`.take(10)`) |
| Mudar o número de apps do NÚCLEO | `Drag.kt` (`DAEMON_SLOTS`) |
| Ajustar a altura da barra lateral | `NavService.kt` (`sideTop`, fator `0.45f`) |
| Ajustar a força de cada filtro | `Filters.kt` (fatores `0.40f`, `0.45f`, `0.60f`, `0.85f`) |
| Ajustar a área de toque da gaveta (10% inferiores) e a sensibilidade | `Home.kt` (fração `0.90f` e `thresholdPx`) |
| Adicionar um novo ajuste | `Prefs.kt` + `NcApp.kt` + `Settings.kt` |
| Trocar o app aberto ao tocar em Maps/Agenda/Relógio | `NcApp.kt` (`openMaps`, `openCalendar`, `openClock`) |

### Dados guardados (`SharedPreferences` "nc")

`navPos`, `palKey`, `guide`, `iconMode`, `edgeInset`, `lat`, `lon`, `dock`, `recents`, `nc_daemons`, `notifStyle`, `notifMax`, `filterMode`, `filterLevel`, `customPalettes`.

---

## Limites conhecidos

- **Hotspot** depende de um aviso interno do sistema e pode não aparecer em todo aparelho.
- **5G não autônomo** aparece como 4G LTE.
- **Faixa de gesto nas laterais** pode competir com o gesto de voltar do sistema.
- **RECENTES** mostra apenas apps abertos **pelo launcher**, não a lista real de recentes do sistema (apps de terceiros não têm acesso a ela).
- **Previsão** precisa de internet e de coordenadas manuais ou de uma localização conhecida.

---

## Se os atalhos pararem de funcionar

**Sintoma:** depois de abrir apps e limpar os recentes, a barra de navegação e o atalho de recentes deixam de aparecer, mas nas configurações do Android o serviço continua "ligado".

**Causa provável:** em alguns celulares (principalmente Xiaomi/HyperOS) o sistema encerra o processo do app ao limpar os recentes ou ao liberar memória e depois não religa o serviço de acessibilidade. A lista de serviços ligados do Android não muda, por isso a configuração continua mostrando "ligado". O app não consegue religar esse serviço sozinho (isso exigiria uma permissão que só se concede por adb e que a Play não aceita).

**O que o app faz:**
- Ao voltar para o launcher, confere se o serviço realmente conectou. Se não, mostra a faixa **ATALHOS DE NAVEGAÇÃO PARADOS · TOQUE PARA CORRIGIR**, que abre a ajuda com os passos e atalhos para as telas certas do sistema.
- Tenta religar o acesso a notificações com o pedido oficial de religação do Android.
- Guarda um registro curto (últimas 40 linhas) do que aconteceu: processo iniciado, serviço conectado ou desconectado e, no Android 11 ou mais novo, **o motivo da última morte do processo** (por exemplo `USER_REQUESTED`, `SIGNALED`, `OTHER`, com a descrição do sistema).

**Como rastrear:**
1. Em Config > Permissões e serviços > **Diagnóstico e ajuda dos serviços**, veja os eventos recentes e use **COPIAR DIAGNÓSTICO** para colar numa conversa de suporte.
2. Pelo computador, com o celular conectado: `adb shell dumpsys activity exit-info app.neonwire.launcher` mostra por que o processo morreu, e `adb logcat -s NcNav` mostra o ciclo de vida do serviço.
3. Procure o padrão: uma linha `EXIT ...` logo depois de limpar os recentes, seguida de `APP: processo iniciado` e **sem** `NAV: servico conectado` indica que o sistema impediu o serviço de voltar.

**Como evitar (no aparelho):**
- Desligar e ligar o serviço em Acessibilidade.
- Travar o Neonwire na tela de recentes (Xiaomi/HyperOS: segurar o cartão do app e tocar no cadeado).
- Permitir o início automático e deixar a bateria em "Sem restrições" para o app.

## Problemas comuns

| Sintoma | O que fazer |
|---|---|
| Erro de versão ao sincronizar | Aceite a atualização sugerida pelo Studio ou ajuste as versões nos arquivos `.kts` |
| "SDK Platform 37 not found" | SDK Manager > instale a plataforma Android 37 |
| Botões de navegação não aparecem | Ative o serviço de acessibilidade em Config; veja as dicas de configurações restritas |
| Barra some sozinha depois de um tempo | Tire o app das restrições de bateria do sistema |
| Filtro de tela não aparece | Ative o serviço de acessibilidade (Âmbar, Paleta e Escuro dependem dele) |
| Faixa de gesto some depois de limpar os recentes | Desligue e ligue o serviço de acessibilidade (Config > Permissões e serviços abre a tela). Para investigar: `adb logcat -s NcNav` |
| Cartão de mídia pede acesso | Libere o Acesso a notificações (Config > Permissões) |
| Nome do Wi-Fi não aparece | Conceda a permissão de localização e deixe a localização do aparelho ligada |
| Previsão diz "DEFINA COORDENADAS EM CONFIG" | Digite latitude e longitude em Config ou libere a localização |
| Gaveta abre sem querer | Ela só abre puxando a partir dos 10% inferiores; ajuste `thresholdPx` se precisar |
| Voltar o launcher padrão do sistema | Configurações > Apps > Apps padrão > Tela inicial |

---

## O que ainda não existe

Previsto para versões futuras:

- Tela de bloqueio própria com leitor de digital e tela sempre ligada (AOD) com efeito glitch ao notificar.
- Painel de ferramentas ao deslizar de cima para baixo.
- Agendamento dos filtros (ligar e desligar em horários).
- Páginas na tela inicial, pastas, widgets, papel de parede.
- Busca universal (apps, contatos, web) e emblemas de notificação nos ícones.
- Menu de atalhos ao segurar um app (informações, desinstalar, ocultar).

## Notas e vault do Obsidian

A tela de Notas tem duas abas: **OBSIDIAN** e **LOCAL** (as notas rápidas guardadas dentro do app, sem criptografia).

Na aba **OBSIDIAN** você escolhe a pasta do seu vault no seletor de pastas do Android. O app só enxerga essa pasta (sem permissão ampla de armazenamento) e funciona como leitor e gerenciador de arquivos do vault:

| Recurso | Como funciona |
| --- | --- |
| Navegar | Pastas e subpastas; arquivos que começam com ponto (como `.obsidian`) ficam escondidos |
| Notas `.md` | Títulos, negrito, itálico, tachado, destaque `==x==`, listas, tarefas `- [ ]` (tocar marca e grava no arquivo), citações, callouts `> [!note]`, código, tabelas, propriedades (frontmatter) recolhidas, `#tags` e comentários `%%x%%` ocultos |
| Links internos | `[[Nota]]`, `[[Nota\|apelido]]`, `[[Nota#Título]]` e `[texto](Nota.md)`, resolvidos como no Obsidian (pelo nome, sem diferenciar maiúsculas; com nomes repetidos vale a mesma pasta e depois o caminho mais curto). Link para nota que não existe pergunta se quer criá-la |
| Imagens | `![[foto.png]]`, `![[foto.png\|300]]` e `![](foto.png)` aparecem na nota; tocar abre em tela cheia, com zoom por pinça e toque duplo |
| Compartilhar | Imagens (o arquivo) e notas (o texto), pelo menu de compartilhamento do Android |
| Gerenciar | Criar pasta e nota, editar o texto, renomear e excluir (segure um item) |
| Buscar | Pelo nome dos arquivos de todo o vault |

**Ainda não faz:** tela de canvas, grafo, embeds de notas `![[Nota]]` (aparecem como link), fórmulas, notas de rodapé, plugins e busca no conteúdo dos arquivos.

**Cuidados:**
- A pasta precisa estar no armazenamento compartilhado (por exemplo, dentro de `Documentos`). O Android não deixa escolher a raiz do armazenamento, `Download` nem as pastas privadas de outros apps (como a de dados do Obsidian).
- Se o vault é sincronizado por outro app (Syncthing, FolderSync...), evite editar a mesma nota nos dois lugares ao mesmo tempo: o app grava direto no arquivo.
- Tudo acontece no aparelho. Nada é enviado.

## Acessibilidade e conforto

- **Leitores de tela (TalkBack):** os botões feitos só de símbolo (anterior, tocar/pausar, próximo, girar, fechar, dispensar notificação), os ícones de apps na gaveta e na Dock, a barra de busca do player, os seletores de opção (com o estado "selecionado") e as seções recolhíveis da Config têm descrição e papel próprios.
- **Reduzir efeitos** (Config): desliga o tremido de glitch, as animações giratórias do player, o pulso da bateria e o efeito de notificação em tela cheia (o cartão tocável da notificação continua). Também vale automaticamente quando as animações do Android estão desligadas.
- **Tela bloqueada:** com a tela bloqueada, a faixa de gesto, a barra de navegação, a janela de recentes e o cartão da notificação não aparecem nem respondem; voltam ao desbloquear.
- **Notas:** o bloco de notas guarda o texto no próprio aparelho, **sem criptografia**; por isso ele se chama Notas e não deve ser usado para senhas.
- **Ainda não coberto:** a janela de apps recentes é desenhada fora do Compose e ainda não tem descrição para o TalkBack; alguns alvos de toque pequenos ficam abaixo de 48 dp.

## Primeira abertura (telas iniciais)

Na primeira abertura o app mostra 7 etapas curtas, nos dois idiomas, que explicam cada permissão antes de pedi-la. Todas podem ser puladas, e o launcher funciona sem elas.

| Etapa | O que explica | Como pede |
| --- | --- | --- |
| Boas-vindas | O que é o app, com escolha de idioma | Nenhuma |
| Tela inicial | Virar o launcher padrão | Pedido de papel do Android (`ROLE_HOME`) |
| Notificações | Painel, cartão de mídia e efeito de chegada; o texto fica no aparelho | Abre a tela de acesso a notificações |
| Acessibilidade | Botões de navegação, janela de recentes, filtros e efeitos por cima dos apps, e bloquear a tela; não lê o conteúdo da tela | Aviso de divulgação com consentimento (**CONCORDO**) e só depois abre as configurações |
| Localização (opcional) | Previsão do tempo e nome do Wi-Fi; só coordenadas aproximadas (~1 km) vão ao Open-Meteo | Diálogo de permissão do sistema |
| Papel de parede | Gerar o papel de parede da paleta (padrão: desligado) | Escolha do usuário |
| Resumo | O que ficou ligado ou desligado | Nenhuma |

- O aviso de divulgação da acessibilidade também aparece quando o serviço é aberto a partir de Config, enquanto o usuário ainda não aceitou.
- Em Config > Permissões e serviços, o botão **Introdução e guia de permissões** reabre as telas.
- Para mostrar as telas de novo a todos depois de acrescentar uma permissão nova, aumente `ONBOARDING_VERSION` em `Onboarding.kt`.
- Apps instalados fora da loja têm as "configurações restritas" do Android: a etapa de notificações e a de acessibilidade explicam como liberar.

## Idiomas

O app tem **português** e **inglês**. Em Config > **IDIOMA** há três opções:

| Opção | Comportamento |
| --- | --- |
| **AUTO** (padrão) | Segue o sistema: português se o sistema estiver em português; qualquer outro idioma usa inglês |
| **PORTUGUÊS** / **ENGLISH** | Força o idioma, sem depender do sistema |

No Android 13 ou mais novo o app também aparece na tela de idioma por app do sistema (`res/xml/locales_config.xml`).

Como funciona: os textos ficam em `res/values/strings.xml` (inglês, padrão) e `res/values-pt/strings.xml` (português). No código, use `tr(R.string.chave)`, definido em `I18n.kt`, que vale em telas, serviços e Canvas e respeita a escolha do usuário. Trocar o idioma refaz a interface na hora, sem reiniciar.

Para adicionar um idioma: crie `res/values-xx/strings.xml` com todas as chaves, acrescente `<locale android:name="xx" />` em `locales_config.xml` e uma opção no seletor de `Settings.kt`.

## Créditos e avisos

- Neonwire é um projeto independente e **não tem relação** com nenhum jogo, estúdio ou marca. O visual é inspirado em estéticas neon, terminal e retrofuturista; qualquer semelhança de cores ou de estilo é de gênero, não de afiliação.
- Os nomes de algumas paletas (Dracula, Monokai, Nord, Solarized, One Dark, Gruvbox, Tokyo Night, Catppuccin, Rosé Pine e similares) identificam esquemas de cores abertos criados por terceiros, usados só para nomear as cores. Os nomes e as marcas pertencem aos seus autores.
- A previsão do tempo usa a API da [Open-Meteo](https://open-meteo.com/); confira os termos de uso e a atribuição exigida antes de distribuir.
