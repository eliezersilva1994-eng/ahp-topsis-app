
# Escolha Certa — AHP-TOPSIS

## 1. Sobre o projeto

Aplicativo Android desenvolvido para a disciplina de Desenvolvimento
Móvel do curso de Sistemas de Informação da Universidade Federal
de Uberlândia (UFU).

O aplicativo auxilia o usuário na tomada de decisões multicritério,
utilizando os métodos AHP e TOPSIS para comparar produtos e gerar
um ranking personalizado.

## 2. Tecnologias

- Kotlin
- Android Studio
- Jetpack Compose
- Material Design 3
- Navigation Compose
- Arquitetura MVVM
- ViewModel
- StateFlow
- Kotlin Coroutines
- Gradle Kotlin DSL
- Gson
- Retrofit (integração remota prevista)
- Room (persistência prevista)
- DataStore (preferências previstas)

## 3. Arquitetura

O projeto utiliza a arquitetura MVVM, organizada em quatro camadas:

- UI: telas e componentes desenvolvidos com Jetpack Compose.
- Apresentação: ViewModels e gerenciamento de estados.
- Domínio: motores AHP, TOPSIS e análise de sensibilidade.
- Dados: repositórios, catálogo, histórico e preferências.

A comunicação entre as camadas deve preservar a separação
de responsabilidades.

## 4. Estrutura de pastas

app/src/main/
assets/
catalogo-exemplo.json

    java/com/example/escolhacerta/
        model/
        data/
            fake/
        domain/
        viewmodel/
        navigation/
        ui/
            splash/
            categories/
            products/
            details/
            ahp/
            values/
            summary/
            ranking/
            help/
            theme/
        MainActivity.kt

    res/
        font/
        drawable/

## 5. Identidade visual

### Paleta de cores

| Elemento | Cor |
|---|---|
| Primary | #3D4A2A |
| Secondary | #B5651D |
| Winner | #C9A227 |
| Success | #4F7A3A |
| Error | #9E2A2B |
| Background | #E7E3D4 |
| Surface | #F7F5EC |
| TextPrimary | #22261A |

### Tipografia

- Poppins: títulos e destaques.
- Inter: textos, descrições e informações gerais.
- Material Symbols: referência para iconografia.

As telas devem seguir o protótipo desenvolvido no Figma.

## 6. Modelos de dados

- CriterionType
- Criterion
- Category
- Product
- AhpResult
- DecisionResult
- Evaluation

Os modelos são compartilhados entre os integrantes.

Alterações nos atributos e construtores devem ser comunicadas
ao grupo antes da integração.

## 7. Contratos de comunicação

### ProductRepository

```kotlin
interface ProductRepository {
    suspend fun getCategories(): List<Category>
}
```

### EvaluationRepository

```kotlin
interface EvaluationRepository {
    suspend fun save(e: Evaluation)
    fun getAll(): Flow<List<Evaluation>>
    suspend fun delete(id: Long)
}
```

### AhpEngine

```kotlin
fun calculate(
    matrix: Array<DoubleArray>
): AhpResult
```

### TopsisEngine

```kotlin
fun rank(
    products: List<Product>,
    criteria: List<Criterion>,
    weights: DoubleArray
): List<DecisionResult>
```

### SensitivityAnalyzer

```kotlin
fun simulate(
    products: List<Product>,
    criteria: List<Criterion>,
    weights: DoubleArray,
    criterionIndex: Int,
    newWeight: Double
): List<DecisionResult>
```

Os contratos definidos pelo grupo devem ser preservados.

## 8. Navegação

| Rota | Tela |
|---|---|
| splash | Abertura |
| categories | Categorias |
| products/{categoryId} | Produtos |
| product/{productId} | Detalhes do produto |
| ahp | Comparações AHP |
| values | Valores dos critérios |
| summary | Resumo da avaliação |
| ranking | Ranking TOPSIS |
| charts | Análise detalhada |
| sensitivity | Análise de sensibilidade |
| history | Histórico |
| settings | Configurações |
| help | Como funciona |

A navegação é centralizada no AppNavigation.kt.

## 9. Fluxo principal

1. Abrir o aplicativo.
2. Selecionar uma categoria.
3. Selecionar pelo menos dois produtos.
4. Comparar os critérios utilizando o AHP.
5. Verificar a razão de consistência.
6. Conferir ou editar os valores dos produtos.
7. Visualizar o resumo da avaliação.
8. Gerar o ranking TOPSIS.
9. Consultar análises complementares.
10. Salvar a avaliação no histórico.

## 10. Regras de negócio

- Selecionar pelo menos dois produtos.
- Utilizar cinco critérios por categoria.
- Diferenciar critérios de benefício e custo.
- Utilizar a escala de Saaty nas comparações AHP.
- Preservar a reciprocidade da matriz.
- Permitir o avanço quando RC for menor ou igual a 0,10.
- Permitir a edição dos valores dos produtos.
- Suportar quantidades variáveis de produtos.
- Ordenar o ranking TOPSIS pela classificação calculada.
- Permitir salvar e consultar avaliações.

## 11. Implementações simuladas

Durante o desenvolvimento, o aplicativo utiliza:

- FakeProductRepository
- FakeEvaluationRepository
- FakeAhpEngine
- FakeTopsisEngine
- FakeSensitivityAnalyzer

O FakeProductRepository utiliza o arquivo catalogo-exemplo.json.

O catálogo possui inicialmente:

- Notebooks Corporativos: quatro produtos.
- Smartphones Premium: quatro produtos.

Os dados são fictícios e destinados aos testes.

Os motores simulados não realizam os cálculos matemáticos
definitivos. O histórico simulado utiliza armazenamento em memória.

A substituição das implementações simuladas pelas definitivas
deve ser centralizada no AppContainer.kt.

## 12. Responsabilidades

### Kamylla

- Estrutura inicial do projeto.
- Tema e navegação.
- Modelos e contratos compartilhados.
- Implementações simuladas.
- Tela de abertura.
- Tela de categorias.
- Tela de produtos.
- Tela de detalhes.
- DecisionViewModel.
- Tela de comparações AHP.
- Tela de valores.
- Tela de resumo.
- Tela de ranking.
- Tela de ajuda.

### Paulo

- Repositórios definitivos.
- Integração com a base remota.
- Persistência com Room.
- Histórico de avaliações.
- Preferências e configurações.

### Luiz

- Motor AHP definitivo.
- Motor TOPSIS definitivo.
- Análise de sensibilidade.
- Gráficos e análises detalhadas.
- Testes dos motores matemáticos.

### Eliézer

- Coordenação e acompanhamento do projeto.
- Alinhamento das entregas e integração do grupo.

## 13. Regras de desenvolvimento

- Respeitar a arquitetura MVVM.
- Evitar regras de negócio diretamente nas telas.
- Utilizar StateFlow para gerenciamento de estados.
- Preservar os contratos compartilhados.
- Evitar alterações nos arquivos de outros integrantes.
- Comunicar mudanças nos modelos, interfaces, AppContainer
  e AppNavigation.
- Manter a identidade visual do protótipo.
- Não inserir credenciais ou informações sensíveis no GitHub.
- Compilar e testar antes de integrar alterações.

## 14. Organização do Git

Branch principal:

- main

Branches de funcionalidades sugeridas:

- feat/telas-avaliacao
- feat/dados-historico
- feat/motores-testes

Antes de integrar:

1. Atualizar a branch com as alterações da main.
2. Resolver possíveis conflitos.
3. Compilar o projeto.
4. Executar e testar o aplicativo.
5. Realizar o commit.
6. Enviar as alterações ao GitHub.
7. Integrar por meio de Pull Request.

## 15. Comandos úteis

Compilar no Windows:

```bash
gradlew.bat assembleDebug
```

Verificar alterações:

```bash
git status
```

Consultar branches:

```bash
git branch
```

## 16. Estado atual do projeto

- Estrutura inicial implementada.
- Modelos revisados.
- Contratos revisados.
- Tema configurado.
- Rotas cadastradas.
- Catálogo JSON local disponível.
- Motores simulados disponíveis.
- Fluxo principal de avaliação implementado.
- DecisionViewModel implementado.
- Compilação realizada com sucesso.

Pendências:

- Executar e testar o aplicativo.
- Conferir as telas com o protótipo do Figma.
- Alinhar os construtores dos modelos compartilhados.
- Integrar os motores matemáticos definitivos.
- Integrar os repositórios definitivos.
- Implementar a persistência definitiva.
- Finalizar as telas complementares.
- Validar o fluxo completo após a integração.
- Publicar as alterações no GitHub.
