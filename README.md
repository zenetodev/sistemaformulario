## Sistema de Formulário

Projeto final da disciplina de Programação Orientada a Objetos. O projeto é desenvolvido em Java e tem como objetivo permitir que cada usuário, após fazer login, crie e configure seus próprios modelos de formulário. Cada formulário tem um título e pode conter um ou mais campos.

## Funcionalidades

- Autenticação por e-mail e senha.
- Criação de vários formulários por usuário.
- Configuração de campos e regras de validação.
- Validação de preenchimento obrigatório, tamanho mínimo e máximo, CPF, e-mail e confirmação de senha.
- Exibição de mensagens de erro associadas aos campos.

## Modelagem

A classe `Formulario` é composta por objetos `CampoFormulario`. Os validadores especializados herdam da classe abstrata `RegraValidacao` e aplicam critérios diferentes por meio da mesma operação de validação.

O projeto trabalha com modelos de formulário. Os valores digitados são utilizados durante a validação do preenchimento.
