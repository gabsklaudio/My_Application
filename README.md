# Biblioteca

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

## Observações

O aplicativo utiliza armazenamento local e não depende de conexão com a internet ou de serviços externos para realizar suas funcionalidades principais.

Os dados cadastrados ficam armazenados no próprio dispositivo. Ao desinstalar o aplicativo ou limpar seus dados, as informações armazenadas localmente podem ser perdidas.

Para esta avaliação final, não foi utilizado chaves de API e senhas de banco de dados