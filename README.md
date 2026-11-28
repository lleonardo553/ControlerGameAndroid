# ControlerGameAndroid

Aplicativo Android (`.APK`) em **Português (Brasil)** para **adaptar, configurar e testar controles de videogame** (Sony PS4 DualShock 4, PS5 DualSense, Xbox, Nintendo Switch Pro, 8BitDo e gamepads genéricos Bluetooth/USB OTG), inspirado no **DS4Windows**.

---

## Informações do Projeto

- **Nome do projeto:** `ControlerGameAndroid`
- **Desenvolvedor:** `Leonardo Marcelino e Inteligência artificial`
- **Data do começo do desenvolvimento:** `27/11/2026`
- **Repositório oficial:** https://github.com/lleonardo553/ControlerGameAndroid
- **Site oficial do criador:** https://lleonardo553.netlify.app/

---

## Onde Baixar (Fontes Oficiais Exclusivas)

Por determinação da licença deste projeto, o código-fonte e os arquivos `.APK` devem ser baixados **exclusivamente** através de um dos dois canais oficiais:

1. **Repositório Oficial no GitHub:** https://github.com/lleonardo553/ControlerGameAndroid *(aba Releases / GitHub Actions)*
2. **Site Oficial do Criador:** https://lleonardo553.netlify.app/

> ⚠️ **Aviso de Licença:** É **proibida a venda, revenda ou exploração comercial** deste projeto ou do arquivo `.APK`, bem como a redistribuição em sites ou lojas de terceiros. Consulte o arquivo [`LICENSE`](LICENSE).

---

## Principais Funcionalidades

### 1. Identificação Automática de Controles
- Reconhece automaticamente controles via **Bluetooth** e **USB OTG** usando `Vendor ID (VID)` e `Product ID (PID)`:
  - **Sony DualShock 4 (PS4)** (`0x054C:0x05C4`, `0x09CC`, `0x0BA0`)
  - **Sony DualSense (PS5)** (`0x054C:0x0CE6`, `0x0DF2`)
  - **Microsoft Xbox (XInput)** (`0x045E`)
  - **Nintendo Switch Pro / Joy-Con** (`0x057E`)
  - **8BitDo, Logitech e Gamepads Genéricos / HID**
- Exibe tipo de conexão, nível de bateria (Android 12+) e se o controle possui suporte a motores de vibração.

### 2. Menu Completo de Testes (`Aba Testes`)
- **Teste de Botões em Tempo Real:**
  - Desenho interativo do controle que acende todos os botões (`✕/A`, `○/B`, `□/X`, `△/Y`, `L1`, `R1`, `L2`, `R2`, `L3`, `R3`, `D-Pad`, `Share`, `Options`, `PS`, `Touchpad`) simultaneamente.
  - Mostra o `KeyCode` Android, `ScanCode` e qual ação do perfil está sendo aplicada.
- **Teste de Analógicos, Circularidade e Drift:**
  - Visualização cartesiana XY ao vivo para os analógicos **Esquerdo (LS)** e **Direito (RS)** comparando sinal bruto vs. sinal adaptado (após Zona Morta e Curva de Resposta).
  - Rastro de circularidade e barras percentuais em tempo real para os gatilhos analógicos **L2 / R2**.
  - **Diagnóstico Automático de Drift (3 segundos):** mede o desvio em repouso e aplica com 1 toque a **Zona Morta recomendada**.
- **Teste de Vibração (Rumble) & LED RGB:**
  - Detecta automaticamente se o controle possui motores de vibração (`VibratorManager` no Android 12+, `InputDevice.vibrator` ou driver USB direto para DualShock 4).
  - Permite testar **Motor Esquerdo (Forte)**, **Motor Direito (Leve)**, **Ambos**, **Pulso Duplo** e **Batimento**, com controle de **Intensidade** e **Duração**.
  - Inclui opção de simular no motor do próprio celular caso o gamepad conectado não possua vibração suportada.
  - **Exclusivo DualShock 4 via USB OTG:** troca em tempo real a cor da **Barra de Luz (Lightbar RGB)** usando protocolo HID direto (`Output Report 0x05`).

### 3. Configuração Fácil Estilo DS4Windows (`Aba Configurar`)
- **5 Perfis Prontos com 1 Toque:**
  - `Padrão PS4 (DualShock 4)`
  - `Modo Xbox / Jogos Android` (adapta `✕` e `○` para padrão ABXY)
  - `Mira Precisa (FPS / Ação)` (curva suave e gatilho rápido L2/R2)
  - `Mídia & Android TV` (Voltar, Início, Play/Pause, Volume e faixas)
  - `Toque na Tela (Jogos Mobile)` (preset inicial para jogos sem suporte nativo a controle)
- Ajustes simples por barra deslizante: **Zona Morta**, **Sensibilidade**, **Curva de Resposta** (`Linear`, `Precisa`, `Rápida`), **Inversão de Eixos**, **Gatilho Rápido (Hair-Trigger)** e **Força da Vibração**.
- **Remapeamento por Captura ("Toque e Aperte"):** toque em capturar e pressione o botão físico no controle para configurar.
- **Adaptador Global Sem Root (Serviço de Acessibilidade + Editor Flutuante):**
  - Permite disparar ações do Android (Voltar, Início, Recentes, Print, Notificações, Volume, Mídia) e **toques virtuais na tela** posicionando alvos arrastáveis diretamente sobre qualquer jogo.
- **Backup em JSON:** exporte e importe perfis personalizados facilmente.

---

## Como Gerar / Compilar o `.APK`

### Opção 1: Automático pelo GitHub Actions (Recomendado)
Este repositório já possui o workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml). A cada push na branch principal (ou execução manual em **Actions -> Compilar APK - ControlerGameAndroid -> Run workflow**):
1. O GitHub Actions executa os testes unitários (`testDebugUnitTest`) e o `lintDebug`.
2. Compila `app-debug.apk` e `app-release-unsigned.apk`.
3. Disponibiliza os arquivos em **Artifacts -> ControlerGameAndroid-APKs** para download direto.

### Opção 2: Localmente pelo Terminal ou Android Studio
Pré-requisitos: **JDK 17+**, **Android Studio** ou **Android SDK** (`compileSdk 37` / `minSdk 26`).

```bash
# Clonar exclusivamente do repositório oficial
git clone https://github.com/lleonardo553/ControlerGameAndroid.git
cd ControlerGameAndroid

# Rodar testes unitários
./gradlew testDebugUnitTest

# Compilar APK Debug instalável
./gradlew assembleDebug
```

O APK será gerado em:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Estrutura do Repositório

```text
ControlerGameAndroid/
├── .github/workflows/build-apk.yml   # CI oficial que compila o .APK e roda testes
├── LICENSE                           # Licença restrita (proíbe venda; download exclusivo oficial)
├── README.md                         # Documentação em Português
├── build.gradle.kts                  # Configuração Gradle raiz
├── settings.gradle.kts               # Módulos do projeto
├── gradle/libs.versions.toml         # Catálogo de versões (Kotlin, AGP, Jetpack Compose)
└── app/
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/                  # Ícones, strings PT-BR, filtro USB e Acessibilidade
        │   └── kotlin/br/com/lleonardo553/controlergameandroid/
        │       ├── data/             # Modelos, perfis predefinidos e persistência JSON
        │       ├── engine/           # Detector VID/PID, DSP analógicos, Vibração e Driver USB DS4
        │       ├── service/          # Serviço de Acessibilidade e Editor Flutuante (Overlay)
        │       └── ui/               # Telas Compose (Início, Testes, Configurar, Sobre)
        └── test/                     # Testes unitários JUnit4
```

---

## Licença

Copyright © 2026 **Leonardo Marcelino e Inteligência artificial** (Início do desenvolvimento: **27/11/2026**).

Este projeto é distribuído sob licença proprietária não comercial descrita em [`LICENSE`](LICENSE):
- **Venda proibida:** É proibida qualquer venda, revenda ou monetização comercial do código ou `.APK`.
- **Download exclusivo:** Somente por https://github.com/lleonardo553/ControlerGameAndroid ou https://lleonardo553.netlify.app/.
