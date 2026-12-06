# Escolha Certa · AHP-TOPSIS

**Sistema de Avaliação Comparativa Multicritério de Produtos**
Aplicativo Android em Kotlin, com arquitetura MVVM e Jetpack Compose, que ajuda o usuário a escolher o melhor produto combinando os métodos **AHP** (pesos dos critérios) e **TOPSIS** (ranqueamento das alternativas).

> FACOM32503 – Programação para Dispositivos Móveis · Prof. Cláudio C. Rodrigues · UFU · 2026-2

## Equipe

| Integrante | Papel |
|---|---|
| Eliézer Evangelista Silva | Líder do projeto e Designer/UX |
| Luiz Eduardo Rosa Sonoda | Engenheiro de PO (AHP, TOPSIS, sensibilidade e testes) |
| Kamylla Machado Rezende | Desenvolvedora Android (Compose, navegação e ViewModels) |
| Paulo Victor Matias Ferreira | Engenheiro de Dados (API JSON, Retrofit, Room e repositórios) |

## Status

| Fase | Entrega | Status |
|---|---|---|
| Fase 1 · Requisitos e modelagem | 10/11/2026 | ✅ Concluída |
| Fase 2 · Desenvolvimento e testes | 11/12/2026 | ✅ App funcional, 36/36 testes funcionais OK |

## Como funciona

1. O usuário escolhe uma das **4 categorias** do banco do enunciado e os produtos que quer comparar (no mínimo 2).
2. **AHP:** compara os 5 critérios dois a dois na escala de Saaty (1–9). O app calcula os pesos (normalização das colunas + média das linhas), λmax, IC e a **Razão de Consistência**; se **RC > 0,10**, o avanço é bloqueado.
3. O usuário confere ou edita os valores de cada produto e vê o resumo com a matriz de decisão.
4. **TOPSIS:** normalização vetorial, matriz ponderada, soluções ideal (A⁺) e anti-ideal (A⁻), distâncias d⁺ e d⁻ e coeficiente **CCi = d⁻ / (d⁺ + d⁻)**. O maior CCi vence.
5. A **análise detalhada** mostra o gráfico de CCi e as matrizes; a **análise de sensibilidade** simula outros pesos e pode aplicá-los ao ranking.
6. A avaliação pode ser **salva no histórico** (no aparelho) e **compartilhada** em texto.

Em todas as telas, o botão **?** explica os termos daquela tela e o botão **⌂** volta ao Início.

## Categorias

| Categoria | Produtos | Critérios (B = benefício, C = custo) |
|---|---|---|
| Notebooks Corporativos | MacBook Pro 14 M5, ThinkPad X1 Carbon G13, Dell Inspiron 14 5440, ThinkPad T14 G6 | Desempenho (B), Preço (C), Bateria (B), Peso (C), Qualidade (B) |
| Smartphones Premium | Galaxy S26 Ultra, iPhone 17 Pro, Galaxy A56, Moto G86 Power | Desempenho (B), Preço (C), Câmeras (B), Bateria (B), Armazenamento (B) |
| Veículos Elétricos | BYD Dolphin Mini, BYD Dolphin, BYD Song Pro DM-i (híbrido), GWM Ora 03 | Autonomia (B), Preço (C), Tempo de recarga (C), Seguro (C), Segurança ADAS (B) |
| Provedores de Nuvem | AWS EC2, Azure VM, Google Compute Engine, OCI Compute | Custo/hora (C), SLA (B), Latência (C), Ecossistema (B), IOPS (B) |

Origem de cada valor: [`api/FONTES.md`](api/FONTES.md).

## Arquitetura

MVVM em quatro camadas:

- **UI** – Jetpack Compose + Material 3, Navigation Compose (`navigation/AppNavigation.kt`)
- **ViewModel** – `DecisionViewModel`, `HistoricoViewModel`, `AjustesViewModel`, estado em `StateFlow`
- **Domínio** – `AhpEngine`, `TopsisEngine`, `SensitivityAnalyzer` (Kotlin puro, com testes unitários)
- **Dados** – `RemoteProductRepository` (Retrofit + Gson), `RoomEvaluationRepository` (histórico), `SettingsRepository` (DataStore)

As implementações reais são ligadas em um único lugar: `data/AppContainer.kt`.

![Arquitetura](docs/diagramas/arquitetura.png)

## Base remota

O catálogo é um arquivo JSON público neste repositório, lido pelo app com Retrofit:

`https://raw.githubusercontent.com/eliezersilva1994-eng/ahp-topsis-app/main/api/dados-categorias-ahp-topsis.json`

- Para incluir um produto ou uma categoria, basta editar o JSON e fazer commit na `main`; o app mostra a mudança na próxima leitura, sem nova versão.
- As imagens ficam em `api/img/`.
- No Logcat do Android Studio, filtre por **`EscolhaCerta-API`** para ver a requisição, o código HTTP, o tempo e a resposta.
- Sem internet, o app mostra uma mensagem de erro com o botão **Tentar de novo**.

## Como rodar

1. Android Studio com suporte ao Android Gradle Plugin 9.4 (JDK 17 ou superior).
2. **File → Open** → pasta do projeto → aguardar o Gradle Sync.
3. Rodar no emulador ou em um celular com **Depuração USB** ligada (em celulares Xiaomi, ligar também **Instalar via USB**).
4. Testes unitários: botão direito em `app/src/test` → **Run 'Tests in ...'** (motores AHP/TOPSIS e leitura do catálogo).

## Testes

- **Unitários:** `DecisionEnginesTest` (AHP, TOPSIS e sensibilidade com os exemplos do relatório) e `CatalogoJsonTest` (estrutura do catálogo e gravação no Room).
- **Funcionais:** roteiro com 36 casos cobrindo todos os requisitos, executado em 06/12/2026 em um Xiaomi 24117RN76L: **36/36 OK**.
- **Usabilidade:** sessões com usuários que não conheciam o app (tarefas + questionário de 5 afirmações).

## Documentação

- 📄 [Relatório da Fase 1](docs/Relatorio-Fase1-Escolha-Certa.pdf) · 📊 [Slides da Fase 1](docs/Slides-Fase1-Escolha-Certa.pdf)
- 🧭 [Diagramas](docs/diagramas) · 📱 [Telas do protótipo](docs/telas)
- 🎨 [Protótipo navegável no Figma](https://www.figma.com/proto/TieRZW5OSy6Juz26yCvBd5/AHP-TOPSIS-%E2%80%93-Prot%C3%B3tipos?node-id=18-1963&p=f&t=ecky9ucgF4jY4nY8-0&scaling=scale-down&content-scaling=fixed&page-id=1%3A2)
- 🎬 [Vídeo da Fase 1](https://youtu.be/Ry33kpns_JE)

## Fluxo de trabalho

- Uma **branch por frente** (`feat/dados-historico`, `feat/motores-testes`), integrada à `main` por pull request.
- Tarefas organizadas no quadro **AHP-TOPSIS – Cronograma** (GitHub Projects).
