# Maps HUD

Aplicativo Android simples que **lê as notificações do Google Maps** durante a
navegação e mostra, numa tela **toda preta com letras brancas**, a **setinha da
manobra** (virar à direita, à esquerda, seguir em frente, rotatória…) e a
**distância** (ex.: `300 m`). Serve como display auxiliar no celular enquanto o
GPS principal roda na central do carro.

> Funciona apenas no **Android**. A setinha exibida é exatamente o ícone da
> manobra que o próprio Google Maps coloca na notificação.

---

## Como gerar o APK

### Opção A — clicar no `build.bat` (no seu PC)

1. Dê **dois cliques** em `build.bat`.
2. Na primeira vez ele baixa sozinho o Java, o Android SDK e o Gradle
   (~700 MB) dentro da pasta `.buildtools`. Precisa de internet só nessa vez.
3. Ao terminar, o arquivo **`MapsHUD.apk`** aparece nesta pasta.
4. Copie o `MapsHUD.apk` para o celular e instale (veja abaixo).

### Opção B — build na nuvem (sem instalar nada)

1. Suba o projeto para o GitHub (`git push`).
2. Abra a aba **Actions** do repositório → workflow **Build APK**.
3. Quando terminar (✓ verde), baixe o APK em **Artifacts → MapsHUD-apk**.

---

## Como instalar e usar no celular

1. Copie o `MapsHUD.apk` para o celular e toque para instalar
   (permita "instalar de fontes desconhecidas" se pedir).
2. Abra o **Maps HUD**. Toque em **"Permitir acesso às notificações"** e ative
   o `Maps HUD` na lista (é o que deixa o app ler as notificações do Maps).
3. Volte ao app, inicie uma navegação no **Google Maps** e deixe o **Maps HUD**
   aberto. A setinha e a distância vão aparecer na tela preta.

---

## Estrutura

- `app/src/main/java/com/mapshud/MapsNotificationListener.kt` — lê a notificação
  do Maps e extrai setinha + distância + instrução.
- `app/src/main/java/com/mapshud/MainActivity.kt` — a tela preta que exibe tudo.
- `app/src/main/java/com/mapshud/NavBus.kt` — liga o leitor à tela.

## Ajustes finos

Se em algum aparelho a distância ou a setinha não vierem certas, o ponto de
ajuste é o `MapsNotificationListener.kt` (a forma como os campos da notificação
são lidos varia um pouco entre versões do Google Maps).

## Privacidade

O app processa **tudo localmente no seu aparelho**. Ele usa a permissão de
acesso a notificações apenas para ler a notificação de navegação do Google Maps
e exibir a setinha e a distância na tela. **Nenhum dado é coletado, armazenado
ou enviado para qualquer servidor** — não há internet, contas, nem rastreamento.

## Licença

Distribuído sob a licença **MIT**. Veja o arquivo [LICENSE](LICENSE).
