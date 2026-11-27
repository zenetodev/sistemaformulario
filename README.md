# Sistema de Formulários Chat

Projeto final da disciplina de Programação Orientada a Objetos. A aplicação Java de terminal permite que usuários criem contas, façam login, criem vários modelos de formulário com título e campos dinâmicos e registrem respostas. Os dados permanecem salvos em SQLite.

## Grupo
```text
José Ferreira Sousa Neto
Antonio Marcio da Silva Junior
João Dimas Ferreira Barbosa
Luiz Felipe Pereira Lopes
Pedro Lucas dos Santos Martins
```


## Funcionalidades

- Autenticação por e-mail e senha.
- Criação de vários formulários por usuário, cada um com pelo menos um campo.
- Campos de texto, e-mail ou CPF, com validações configuráveis de obrigatoriedade e tamanho.
- Validação de senha, confirmação, CPF, e-mail e tamanho.
- Respostas orientadas como uma conversa no terminal.
- Mensagens de erro associadas aos campos, sem encerrar o programa por entradas inválidas.

## Modelagem

`FormularioCadastro` mantém uma coleção dinâmica de `CampoFormulario`. As regras especializadas herdam de `RegraValidacao`; cada campo aplica suas regras e reúne erros em `ResultadoValidacao`.

## Requisitos

- Java 21
- Maven 3.9 ou superior

## Executar

Na raiz do projeto:

```text
mvn exec:java
```

Na primeira execução, escolha **Criar conta**. O e-mail cadastrado é usado como nome de usuário no login. Após autenticar, crie, liste ou preencha seus formulários.

O banco é criado em `data/sistema-formulario.sqlite`. As senhas são armazenadas com hash PBKDF2 e salt, e não são exibidas junto aos dados do usuário.

## Testes

Execute os testes unitários e de integração com:

```text
mvn test
```

Os testes de persistência usam bancos SQLite temporários e não alteram o banco usado pela aplicação.
