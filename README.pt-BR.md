# Painel Ciano

[English](README.md) | **Português (Brasil)**

Launcher Android (tela inicial) feito sob medida para uma central multimídia automotiva Fitto
(plataforma FYT, Android 8.1 / API 27, tela 1280x720). Substitui a tela inicial original por uma
mais simples, com relógio, estado do Bluetooth e atalhos grandes.

![Desenho da tela inicial: relógio e cartão do Bluetooth à esquerda, atalhos à direita](docs/home-screen.png)

*Desenho da tela inicial, gerado a partir do `rascunho-launcher.html`, que o app reproduz.*

## O que ele faz

- Mostra hora e data em pt-BR.
- Mostra qual celular está conectado por Bluetooth e atualiza na hora quando isso muda.
- Abre Carlink (Android Auto), rádio, Bluetooth, equalizador e configurações com um toque.
- Tem uma gaveta com todos os apps instalados, em ordem alfabética.
- Avisa quando um app não existe ou está desativado, em vez de travar.

## Decisões técnicas

- **Kotlin sem bibliotecas extras:** só o Android e a biblioteca padrão do Kotlin.
- **Permissão mínima:** apenas `BLUETOOTH`. Sem permissão de internet.
- **Sem animações**, nem nas transições entre telas.
- **Nada rodando em segundo plano:** o app só escuta relógio e Bluetooth enquanto a tela inicial está visível.
- **Layout fiel ao rascunho:** a densidade é ajustada só dentro do app, para 1dp equivaler a 1px do
  desenho original (`rascunho-launcher.html`).
- **Build na nuvem:** o GitHub Actions compila e assina o APK, com as actions fixadas por SHA e a chave
  guardada nos Secrets.

## Estrutura

```
.github/workflows/build.yml   → receita do build na nuvem (gera o APK)
app/build.gradle.kts          → configuração do app (minSdk 27, assinatura, R8)
app/src/main/AndroidManifest.xml → permissões e registro como tela inicial
app/src/main/java/com/enzoemir/painel/
  MainActivity.kt             → tela inicial (relógio, Bluetooth, atalhos)
  AppDrawerActivity.kt        → gaveta de apps
  AppGridAdapter.kt           → preenche a grade da gaveta
  InstalledApps.kt            → lista os apps com ícone, em ordem alfabética
  AppLauncher.kt              → abre apps com segurança (aviso em vez de travar)
  FytShortcut.kt              → pacotes/classes dos apps da FYT
  BluetoothStatusMonitor.kt   → descobre o celular conectado
  ClockFormatter.kt           → hora 24h e data em pt-BR
  MockupScale.kt              → faz 1dp = 1px do rascunho em qualquer densidade
  MockupScaledActivity.kt     → base das telas (escala + abrir/fechar sem animação)
app/src/main/res/             → layouts, cores, textos, ícones (vetores) e fontes Inter
licencas/                     → licenças da fonte Inter e dos ícones Lucide
```

## 1. Configurar a chave de assinatura (uma vez só)

A chave fica em `~/painel-chave-assinatura/` (fora do projeto, de propósito).
**Faça backup dessa pasta.** Se perder a chave, dá pra gerar outra, mas aí é preciso desinstalar o app uma vez.

No GitHub: repositório → **Settings → Secrets and variables → Actions → New repository secret**. Crie dois:

| Nome do Secret | Conteúdo |
|---|---|
| `PAINEL_KEYSTORE_BASE64` | todo o conteúdo de `~/painel-chave-assinatura/SECRET_PAINEL_KEYSTORE_BASE64.txt` |
| `PAINEL_KEYSTORE_PASSWORD` | todo o conteúdo de `~/painel-chave-assinatura/SECRET_PAINEL_KEYSTORE_PASSWORD.txt` |

Para copiar o conteúdo sem abrir o arquivo num editor (Linux com Wayland, pacote `wl-clipboard`):
```bash
wl-copy < ~/painel-chave-assinatura/SECRET_PAINEL_KEYSTORE_BASE64.txt
```

## 2. Compilar

Todo `git push` dispara o build. Também dá pra disparar manualmente: aba **Actions → Compilar APK → Run workflow**.

## 3. Baixar o APK

1. Aba **Actions** → clique na execução mais recente (✅ verde).
2. Na seção **Artifacts**, no fim da página, clique em **painel-debug.apk**.
3. O arquivo fica disponível por **3 dias** e depois é apagado sozinho.

## 4. Instalar na central

```bash
adb connect <IP-da-central>:5555
adb install -r ~/Downloads/painel-debug.apk
```
`-r` = substituir a versão instalada mantendo os dados (funciona porque a chave é sempre a mesma).

Na primeira vez, aperte **Home** na central. O Android pergunta qual tela inicial usar: escolha **Painel** e depois **Sempre**.
Alternativa pelo PC:
```bash
adb shell cmd package set-home-activity com.enzoemir.painel/.MainActivity
```

### Voltar para o launcher original (reserva)
```bash
adb shell cmd package set-home-activity com.android.launcher24/.Launcher
```
Ou desinstale este app (`adb uninstall com.enzoemir.painel`) e o Android volta a perguntar.

## Verificação dos arquivos baixados

| Arquivo | Origem | SHA-256 | Conferido contra |
|---|---|---|---|
| `gradle/wrapper/gradle-wrapper.jar` | github.com/gradle/gradle (tag v8.11.1) | `2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046` | services.gradle.org (checksum oficial); revalidado em todo build pelo `setup-gradle` |
| `Inter-4.1.zip` (origem das fontes) | github.com/rsms/inter (release oficial v4.1) | `9883fdd4a49d4fb66bd8177ba6625ef9a64aa45899767dde3d36aa425756b11e` | Homebrew (cask `font-inter`) |
| `res/font/inter_light.ttf` | `extras/ttf/Inter-Light.ttf` do zip | `164414f0aacbe98a7e64addc43f7b3bfd2e32f7b90e101feeab227f14c371bda` | |
| `res/font/inter_regular.ttf` | `extras/ttf/Inter-Regular.ttf` do zip | `40d692fce188e4471e2b3cba937be967878f631ad3ebbbdcd587687c7ebe0c82` | |
| `res/font/inter_medium.ttf` | `extras/ttf/Inter-Medium.ttf` do zip | `97ad806f526e41546d46365bb3a393145f75b7b1568913db74549ad8b8dba872` | |
| `res/font/inter_semibold.ttf` | `extras/ttf/Inter-SemiBold.ttf` do zip | `78a843fade9d4612a5567302fb595b56976eb5fcebf4fea5a5912d638bafcde3` | |

A distribuição do Gradle baixada durante o build é verificada pelo `distributionSha256Sum` em `gradle/wrapper/gradle-wrapper.properties`.

## Licenças

- Código: [MIT](LICENSE).
- Fonte Inter: [SIL OFL 1.1](licencas/Inter-OFL-LICENSE.txt).
- Ícones de configurações e de voltar: [Lucide](licencas/Lucide-LICENSE.txt) (ISC; o de voltar vem do Feather, MIT).

Projeto pessoal, sem vínculo com Fitto, FYT, Carlink ou Google. As marcas citadas pertencem aos seus donos.
