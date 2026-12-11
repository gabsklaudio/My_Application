# Gabrielly Vitoria Claudio - 843644
Aplicativo de gerenciamento de biblioteca desenvolvido como projeto acadêmico para a disciplina de Programação para Mobile. O objetivo é facilitar o controle de livros, exemplares e empréstimos por meio de uma interface simples e fácil de utilizar.

## Sobre o projeto

O aplicativo permite cadastrar livros, consultar informações do catálogo e controlar os empréstimos realizados. Também é possível acompanhar a quantidade de exemplares disponíveis, registrar devoluções e consultar o histórico de empréstimos de cada livro.

Os dados são armazenados localmente no dispositivo, permitindo que as informações continuem disponíveis mesmo depois de fechar e abrir o aplicativo.

## Funcionalidades

- **Catálogo de livros:** visualização dos livros cadastrados, com título, autor, categoria e capa.
- **Cadastro de livros:** permite adicionar novos livros, informando título, autor, ano de publicação, categoria, descrição e quantidade de exemplares.
- **Detalhes do livro:** apresenta informações completas sobre cada título, incluindo a quantidade total, disponível e emprestada.
- **Empréstimos:** permite registrar o nome da pessoa que retirou o livro.
- **Devoluções:** registra a devolução e atualiza automaticamente a quantidade de exemplares disponíveis.
- **Histórico de empréstimos:** mantém os registros dos empréstimos realizados e das devoluções.
- **Exclusão de livros:** permite excluir livros do catálogo, impedindo a exclusão quando existem empréstimos pendentes.
- **Resumo da biblioteca:** apresenta a quantidade total de exemplares, os disponíveis e os emprestados.

## Tecnologias utilizadas

O projeto foi desenvolvido utilizando:

- **Kotlin:** linguagem utilizada no desenvolvimento do aplicativo.
- **Jetpack Compose:** criação das interfaces sem utilização de layouts XML.
- **Material 3:** componentes visuais da interface.
- **Navigation 3:** navegação entre as telas do aplicativo.
- **ViewModel:** gerenciamento dos estados e das ações da interface.
- **StateFlow:** atualização e observação dos dados apresentados nas telas.
- **Coroutines:** execução de operações assíncronas.
- **Kotlinx Serialization:** conversão dos dados para o formato JSON.
- **Android Studio:** ambiente de desenvolvimento.

## Organização do projeto

O código foi organizado em pastas para separar as responsabilidades de cada parte do aplicativo.

```text
com.example.myapplication
│
├── data
│   ├── Book.kt
│   ├── Loan.kt
│   └── BookRepository.kt
│
├── navigation
│   └── AppNavigation.kt
│
├── screens
│   ├── HomeScreen.kt
│   ├── DetailsScreen.kt
│   └── RegisterScreen.kt
│
├── viewmodel
│   └── LibraryViewModel.kt
│
└── MainActivity.kt
```

**Responsabilidade de cada pasta:**

- `data`: contém as classes que representam livros e empréstimos, além do repositório responsável pelo armazenamento e acesso aos dados.
- `navigation`: controla a navegação entre as telas.
- `screens`: contém as interfaces do catálogo, cadastro e detalhes dos livros.
- `viewmodel`: gerencia os dados apresentados na interface e as operações realizadas pelo usuário.
- `MainActivity.kt`: ponto de entrada do aplicativo.

## Armazenamento dos dados

Os dados são armazenados localmente em arquivos JSON, utilizando o armazenamento privado do aplicativo no Android.

São utilizados dois arquivos:

- `books.json`: armazena as informações dos livros e a quantidade de exemplares.
- `loans.json`: armazena os registros de empréstimos e devoluções.

A biblioteca utiliza Kotlinx Serialization para converter os objetos Kotlin em JSON e recuperar essas informações quando o aplicativo é iniciado.

O armazenamento é realizado por meio de operações assíncronas com coroutines, evitando que a leitura e a gravação dos arquivos bloqueiem a interface.

## Como executar o projeto

Para executar o aplicativo, é necessário ter o Android Studio instalado e um dispositivo Android ou emulador configurado.

1. Faça o download ou clone deste repositório.
2. Abra o Android Studio.
3. Selecione a opção **Open** e escolha a pasta do projeto.
4. Aguarde a sincronização do Gradle.
   5. Inicie um emulador Android ou conecte um dispositivo físico.
      Para o emulador, Acesse Tools → Device Manager depois clique em Add a new device ou Create Virtual Device. Escolha o modelo de emulador por exemplo "pixel 10 pro"
   selecione e finalize a configuração e inicie o emulador.
6. Clique em **Run** para executar o aplicativo.
7. Clique no botão power do emulador

### Configurações do projeto

- Linguagem: Kotlin
- Interface: Jetpack Compose
- SDK mínimo: Android 7.0 (API 24)
- Compile SDK: 37
- Target SDK: 37
- Versão do Java: 11
- Gradle 9.5.0

## Descrição sob os requisitos
### 1. Três ou mais telas conectadas, utilizando Jetpack Compose e sem layouts XML
Localização:

MainActivity.kt  
navigation/AppNavigation.kt  
screens/HomeScreen.kt  
screens/RegisterScreen.kt  
screens/DetailsScreen.kt    

O aplicativo possui três telas principais: a tela inicial, a tela de cadastro de livros e a tela de detalhes de um livro.  
As interfaces foram desenvolvidas utilizando Jetpack Compose, por meio de funções anotadas com @Composable, sem a utilização de layouts XML para construir as telas.  
A navegação entre as telas é realizada pelo arquivo AppNavigation.kt, enquanto o arquivo MainActivity.kt inicia a aplicação e carrega o conteúdo Compose.

### 2. Utilização de LazyColumn
Localização:  
screens/HomeScreen.kt  

Foi utilizado o componente LazyColumn na tela inicial para apresentar os livros cadastrados no catálogo.
Esse componente permite organizar os livros em uma lista vertical e carregar os elementos conforme a necessidade de exibição, evitando a composição de todos os itens de uma só vez.

### 3. Utilização de ViewModel
Localização:  
viewmodel/LibraryViewModel.kt  

A classe LibraryViewModel é responsável por gerenciar os dados e os estados da aplicação.  
Nela são realizadas operações como carregar o catálogo, cadastrar livros, excluir livros, registrar empréstimos e realizar devoluções.  
O estado da interface é disponibilizado por meio de StateFlow e MutableStateFlow, permitindo que as telas recebam as atualizações dos dados e reflitam as mudanças automaticamente.

### 4. Utilização de operações assíncronas com Coroutines
Localização:  
viewmodel/LibraryViewModel.kt  
data/BookRepository.kt  

Foram utilizadas Kotlin Coroutines para executar operações sem bloquear a interface do aplicativo.
No LibraryViewModel.kt, o viewModelScope.launch inicia as operações assíncronas.

No BookRepository.kt, as funções utilizam suspend e withContext(Dispatchers.IO) para realizar operações de leitura e gravação dos dados em arquivos sem executar esse trabalho na thread principal. Também foi utilizado Mutex para controlar o acesso simultâneo aos dados.

### 5. Implementação dos estados Loading, Error, Success e Empty List
Localização:  
viewmodel/LibraryViewModel.kt  
screens/HomeScreen.kt

Os estados de carregamento do catálogo foram definidos por meio do enum BooksStatus, localizado no LibraryViewModel.kt.  
Na tela inicial, o componente when verifica o estado atual e apresenta o conteúdo correspondente. No estado de erro, também existe a possibilidade de tentar carregar os dados novamente.

### 6. Utilização de Navigation 3 em uma única Activity
Localização:  
myapplication/MainActivity.kt  
navigation/AppNavigation.kt  
app/build.gradle.kts

O aplicativo utiliza Navigation 3 para controlar a navegação entre suas telas, mantendo uma única Activity principal, a MainActivity.

No arquivo AppNavigation.kt, foram definidas as rotas Home, Register e Details, que representam as telas do aplicativo.

O componente NavDisplay é responsável por exibir a tela correspondente à rota atual e controlar a navegação entre elas.  
As dependências necessárias do Navigation 3 estão declaradas no arquivo app/build.gradle.kts.

### 7.  Utilização de tipos nullable String? e Int?
Localização:  
myapplication/data/Book.kt

Na classe Book, foram utilizados tipos nullable para permitir que algumas informações do livro sejam opcionais.  

Exemplos encontrados no código:  
- author: String?  
- publicationYear: Int?  
- description: String?  
- category: String?  
- coverKey: String?

O ponto de interrogação "?" indica que essas propriedades podem receber um valor ou null, permitindo cadastrar livros mesmo quando algumas informações não são preenchidas.

### 8. Utilização de kotlinx.serialization
Localização:  
data/Book.kt  
data/Loan.kt  
data/BookRepository.kt  
app/build.gradle.kts  
gradle/libs.versions.toml  

Foi utilizada a biblioteca kotlinx.serialization para converter os objetos Kotlin em JSON e recuperar esses dados posteriormente.

As classes Book e Loan possuem a anotação @Serializable, permitindo a serialização dos seus objetos.

No arquivo BookRepository.kt, foram utilizados Json, encodeToString e decodeFromString para salvar e recuperar as informações dos livros e dos empréstimos.

Os dados são armazenados em arquivos JSON no armazenamento privado da aplicação, permitindo que os registros continuem disponíveis mesmo após fechar e abrir o aplicativo.


## Observações

O aplicativo utiliza armazenamento local e não depende de conexão com a internet ou de serviços externos para realizar suas funcionalidades principais.

Os dados cadastrados ficam armazenados no próprio dispositivo. Ao desinstalar o aplicativo ou limpar seus dados, as informações armazenadas localmente podem ser perdidas.

Para esta avaliação final, não foi utilizado chaves de API e senhas de banco de dados