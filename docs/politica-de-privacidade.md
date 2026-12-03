# Política de privacidade / Privacy policy

> Rascunho. Preencha os campos entre [colchetes], confira cada frase com o que o app faz hoje e, se possível, peça uma revisão jurídica antes de publicar. Hospede a página numa URL pública e copie o endereço para `PRIVACY_URL` (`Links.kt`) e para o Play Console. / Draft: fill in the [bracketed] fields, check every sentence against what the app does, and ideally get a legal review before publishing.

---

# Neonwire Privacy Policy

Last updated: [DATE]

Neonwire ("the app") is an Android launcher developed by [DEVELOPER NAME] ("we"). Contact: [CONTACT E-MAIL].

## In short

- No account, no ads, and no analytics or tracking tools.
- We have no servers. We do not receive, store, sell or share your data.
- The only data that leaves your device is your **approximate location**, sent to the Open-Meteo weather service to get the forecast, and only if you use the forecast.
- Everything else stays on your device.

## What the app uses and why

| What | Why | Leaves your device? |
| --- | --- | --- |
| Launchable apps installed on your device | Show the app drawer, dock, core and recents | No |
| Notification access (optional) | Show your notifications in the home panel, control the media card and play the arrival effect. The text is read and shown on the device; it is not saved or sent | No |
| Media sessions | Show title, artist, app and position in the media card and player, and control playback | No |
| Vault folder (optional) | Read and write the .md notes and images in the folder you choose, so you can browse, open and edit your Obsidian vault. Access is limited to that folder and you can change it at any time | No |
| Accessibility service (optional) | Draw, over other apps, the navigation buttons (Back, Home, Recents), the recent apps window, color filters and notification effects, and lock the screen when you ask. It does not read what is on your screen, what you type or your passwords, and it does not collect or share data. It only reacts to window changes to keep its buttons in place | No |
| Location (optional) | Forecast for where you are. Android also requires this permission to read the name of the Wi-Fi network you are connected to | Only approximate coordinates (see below). The Wi-Fi name never leaves the device |
| Network, battery, storage, temperature and Bluetooth status | Show the device panel | No |
| Wallpaper | Only if you choose to generate a wallpaper with your palette colors | No |
| Internet | Weather forecast only | See below |

## Weather service (Open-Meteo)

To show the forecast, the app sends a request over HTTPS to `api.open-meteo.com` with your coordinates **rounded to two decimals (about 1 km)**. As with any internet request, the service also receives technical data such as your IP address. Terms and privacy information: https://open-meteo.com/. Weather data by Open-Meteo.com (CC BY 4.0).

If you do not want your real location used, type other coordinates in Config, or do not use the forecast.

## What is stored on your device

Your settings, palettes, dock and core apps, the list of recent apps, manual coordinates and your **Notes**. Notes are stored **without encryption**: do not use them for passwords or other secrets. Cloud backup is turned off for the app. All data is deleted when you clear the app data or uninstall it.

## Your choices

All permissions are optional and can be revoked at any time in Android Settings (notification access, accessibility, location). Without them the app keeps working, with fewer features. The introduction screens and Config > Permissions and services explain what each one does.

## Children

The app is not directed to children and we do not knowingly collect data from anyone.

## Security

Network traffic uses HTTPS. Since we have no servers, there is no database of user data on our side.

## Changes to this policy

When this policy changes, we update this page and the date above. Major changes are noted in the app update notes.

## Contact

[CONTACT E-MAIL]

---

# Política de Privacidade do Neonwire

Última atualização: [DATA]

O Neonwire ("o app") é um launcher para Android desenvolvido por [NOME DO DESENVOLVEDOR] ("nós"). Contato: [E-MAIL DE CONTATO].

## Em resumo

- Sem conta, sem anúncios e sem ferramentas de análise ou rastreamento.
- Não temos servidores. Não recebemos, guardamos, vendemos nem compartilhamos os seus dados.
- O único dado que sai do aparelho é a sua **localização aproximada**, enviada ao serviço de clima Open-Meteo para obter a previsão, e só se você usar a previsão.
- Todo o resto fica no seu aparelho.

## O que o app usa e para quê

| O quê | Para quê | Sai do aparelho? |
| --- | --- | --- |
| Apps instalados que podem ser abertos | Mostrar a gaveta de apps, a dock, o núcleo e os recentes | Não |
| Acesso a notificações (opcional) | Mostrar as notificações no painel da tela inicial, controlar o cartão de mídia e exibir o efeito de chegada. O texto é lido e mostrado no aparelho; não é guardado nem enviado | Não |
| Sessões de mídia | Mostrar título, artista, app e posição no cartão de mídia e no player, e controlar a reprodução | Não |
| Pasta do vault (opcional) | Ler e gravar as notas .md e as imagens da pasta que você escolher, para navegar, abrir e editar o seu vault do Obsidian. O acesso fica restrito a essa pasta e você pode trocá-la quando quiser | Não |
| Serviço de acessibilidade (opcional) | Desenhar, por cima de outros apps, os botões de navegação (Voltar, Início, Recentes), a janela de apps recentes, os filtros de cor e os efeitos de notificação, e bloquear a tela quando você pedir. Ele não lê o que está na tela, o que você digita nem suas senhas, e não coleta nem compartilha dados. Só reage a mudanças de janela para manter os botões no lugar | Não |
| Localização (opcional) | Previsão do tempo de onde você está. O Android também exige essa permissão para ler o nome da rede Wi-Fi conectada | Só coordenadas aproximadas (veja abaixo). O nome do Wi-Fi nunca sai do aparelho |
| Estado de rede, bateria, armazenamento, temperatura e Bluetooth | Mostrar o painel do aparelho | Não |
| Papel de parede | Só se você escolher gerar um papel de parede com as cores da paleta | Não |
| Internet | Somente a previsão do tempo | Veja abaixo |

## Serviço de clima (Open-Meteo)

Para mostrar a previsão, o app envia uma requisição por HTTPS a `api.open-meteo.com` com as suas coordenadas **arredondadas para duas casas decimais (cerca de 1 km)**. Como em qualquer requisição de internet, o serviço também recebe dados técnicos, como o seu endereço IP. Termos e informações de privacidade: https://open-meteo.com/. Dados de clima por Open-Meteo.com (CC BY 4.0).

Se você não quer usar a sua localização real, digite outras coordenadas em Config ou não use a previsão.

## O que fica guardado no seu aparelho

Suas configurações, paletas, apps da dock e do núcleo, a lista de apps recentes, as coordenadas manuais e as suas **Notas**. As Notas ficam **sem criptografia**: não use para senhas nem outros segredos. O backup na nuvem está desligado para o app. Tudo é apagado ao limpar os dados do app ou desinstalá-lo.

## Suas escolhas

Todas as permissões são opcionais e podem ser retiradas a qualquer momento nas configurações do Android (acesso a notificações, acessibilidade e localização). Sem elas o app continua funcionando, com menos recursos. As telas iniciais e Config > Permissões e serviços explicam o que cada uma faz.

## Direitos sobre os seus dados

Como não mantemos dados seus em servidor, não há o que consultar, corrigir ou excluir do nosso lado. Para dúvidas, escreva para o contato abaixo. Sobre os dados tratados pelo Open-Meteo, consulte a política dele.

## Crianças

O app não é direcionado a crianças e não coletamos dados de ninguém de forma intencional.

## Segurança

O tráfego de rede usa HTTPS. Como não temos servidores, não existe base de dados de usuários do nosso lado.

## Mudanças nesta política

Quando esta política mudar, atualizamos esta página e a data acima. Mudanças importantes aparecem nas notas da atualização do app.

## Contato

[E-MAIL DE CONTATO]
