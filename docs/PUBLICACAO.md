# Roteiro de publicação (Google Play)

Marque cada item ao concluir. Tudo o que depende de conta, dinheiro ou decisão sua fica indicado.

## Onde estamos

- [x] Versão do app em um só lugar (`app/build.gradle.kts`: `verMajor`, `verMinor`, `verPatch`); o `versionCode` é calculado e sempre sobe.
- [x] Versão visível em Config > Sobre; histórico no `CHANGELOG.md`.
- [x] `targetSdk` 36 (exigência atual da Play) e `<queries>` em vez de `QUERY_ALL_PACKAGES`.
- [x] Release com R8 ligado (`isMinifyEnabled` e `isShrinkResources`).
- [x] Sem permissões sensíveis desnecessárias (telefone, NFC e `WRITE_SECURE_SETTINGS` saíram).
- [x] Português e inglês, telas iniciais, aviso de divulgação da acessibilidade, ícone adaptativo e PNG de 512 px (`store/`).
- [x] Atalhos (navegação, recentes e cartão de notificação) desligados com a tela bloqueada.

## 1. Versão (a cada envio)

1. Aumente `verMajor`, `verMinor` ou `verPatch`. O `versionCode` precisa ser **maior** que o do último envio (1.0.0 = 10000, 1.0.1 = 10001, 1.1.0 = 10100, 2.0.0 = 20000).
2. Escreva a mudança em `CHANGELOG.md`.
3. Gere o pacote e envie.

## 2. Assinatura de release

- [ ] Gere a chave de envio (uma vez) e guarde o arquivo em local seguro, com cópia em outro lugar. Sem ela você não consegue publicar atualizações.

  ```bash
  keytool -genkeypair -v -keystore upload-keystore.jks -alias upload \
    -keyalg RSA -keysize 2048 -validity 10000
  ```

- [ ] Crie `keystore.properties` na raiz do projeto (o `.gitignore` já ignora este arquivo e `*.jks`):

  ```properties
  storeFile=upload-keystore.jks
  storePassword=SUA_SENHA
  keyAlias=upload
  keyPassword=SUA_SENHA
  ```

- [ ] No Play Console, use **Play App Signing** (a Google guarda a chave final; a sua é só de envio).

## 3. Build de release e testes

- [ ] `./gradlew lintRelease` e corrija os erros.
- [ ] `./gradlew assembleRelease`, instale o APK e teste num aparelho real. O R8 pode remover algo que o debug não perde, então passe por tudo: telas iniciais, barra de navegação, recentes, filtros, efeitos, notificações, mídia, clima, idiomas e Config.
- [ ] Se aparecer classe faltando, acrescente a regra em `app/proguard-rules.pro`.
- [ ] `./gradlew bundleRelease`: o pacote para a loja sai em `app/build/outputs/bundle/release/app-release.aab`.
- [ ] Teste em pelo menos 3 aparelhos ou emuladores: Xiaomi/HyperOS, Pixel (Android puro) e um tablet ou tela grande, de Android 8 a 16.
- [ ] Passe pelo TalkBack, com fonte grande e com "Reduzir efeitos" ligado.
- [ ] Tela bloqueada: confirme que nenhum atalho aparece ou responde.

## 4. Política de privacidade

- [x] Rascunho pronto em `docs/politica-de-privacidade.md` (português e inglês). Falta preencher os campos entre [colchetes] e revisar. Ela deve dizer, no mínimo:
  - não há conta, anúncios nem análise de uso;
  - localização aproximada (~1 km) é enviada ao Open-Meteo só para a previsão; o nome do Wi-Fi não sai do aparelho;
  - o texto das notificações é lido e mostrado só no aparelho, sem envio nem armazenamento;
  - o serviço de acessibilidade não lê a tela nem o que se digita;
  - as Notas ficam no aparelho, sem criptografia;
  - como pedir esclarecimentos (e-mail de contato).
- [ ] Publicar numa URL pública (por exemplo, GitHub Pages) e usar essa URL no Play Console.
- [ ] Colar a URL em `PRIVACY_URL` (`Links.kt`): o link passa a aparecer em Config > Sobre. A Play exige o link dentro do app.

## 5. Ficha da loja

- [x] Rascunhos dos textos (título, descrições curta e completa, novidades) em `docs/ficha-da-loja.md`, em português e inglês, já dentro dos limites.
- [ ] Nome (até 30 caracteres): Neonwire. Antes de criar o app, confira a busca na Play e a pesquisa de marca no INPI.
- [ ] Descrição curta (até 80 caracteres) e completa (até 4000), em inglês e português. Descreva o visual como neon, terminal e retrofuturista, sem citar jogos ou marcas.
- [ ] Ícone 512 × 512 (`store/play_store_icon_512.png`).
- [ ] Imagem de destaque 1024 × 500.
- [ ] Capturas de tela de celular (mínimo de 2; o ideal é de 4 a 8): Home, gaveta, janela de recentes, player, Config e telas iniciais.
- [ ] Categoria: Personalização.
- [ ] E-mail de contato e URL da política de privacidade.

## 6. Declarações no Play Console

- [ ] (Respostas sugeridas em `docs/ficha-da-loja.md`.)
- [ ] **Segurança dos dados:** localização aproximada, compartilhada com o Open-Meteo; dados em trânsito criptografados (HTTPS); sem coleta de contas, anúncios ou análise de uso. Confira o preenchimento com a política.
- [ ] **Serviço de acessibilidade:** o app não é uma ferramenta de acessibilidade. Descreva o uso e envie o vídeo mostrando o aviso de divulgação (etapa 4 das telas iniciais) e o recurso funcionando.
- [ ] **Permissões:** localização (uso opcional e explicado), `SET_WALLPAPER` (só se o usuário escolher) e acesso a notificações.
- [ ] **Classificação de conteúdo:** responda o questionário (livre, sem conteúdo sensível).
- [ ] **Público-alvo:** não direcionado a crianças.
- [ ] **Anúncios:** não há.
- [ ] **Preço e países:** gratuito.
- [ ] Contas de desenvolvedor novas costumam precisar de um **teste fechado** com testadores por alguns dias antes da produção. Confirme as regras atuais no Play Console antes de planejar a data.

## 7. Lançamento

- [ ] Teste interno, depois fechado (se exigido) e produção.
- [ ] Lance de forma gradual (10 a 20% dos usuários) e acompanhe falhas e travamentos em *Android vitals*.
- [ ] Responda avaliações e acompanhe o que os usuários pedem.

## 8. Depois do lançamento

- [ ] A cada correção: aumente a versão, atualize o `CHANGELOG.md`, gere o `.aab` e envie.
- [ ] Ao acrescentar uma permissão nova, aumente `ONBOARDING_VERSION` (`Onboarding.kt`) para mostrar as telas iniciais de novo e revise a política e o Segurança dos dados.
