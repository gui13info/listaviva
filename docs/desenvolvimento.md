# Guia de desenvolvimento

## Organização do monorepo

- `frontend/` contém a aplicação Angular e TypeScript, com o código em `src/`, o manifesto npm e o lockfile. Consulte o [README do frontend](../frontend/README.md) para executar as verificações locais.
- `backend/` contém a fundação da API REST em Java e Spring Boot. Consulte o [README do backend](../backend/README.md) para executar a aplicação e os testes com Maven Wrapper.
- `infrastructure/` reunirá o Docker Compose e os exemplos de configuração para o ambiente de desenvolvimento.
- `docs/` reúne os requisitos, as convenções e as decisões técnicas do projeto.
- `database/` fica previsto caso scripts ou migrations precisem de um diretório próprio.
- `.agents/` fica previsto para agentes, skills e workflows de apoio ao desenvolvimento.

## Arquitetura do backend

O backend é um monólito organizado em camadas pragmáticas. A camada HTTP traduz requisições e respostas. A aplicação coordena os casos de uso, e o domínio concentra as regras de negócio.

O domínio não depende da infraestrutura. Quando um caso de uso precisar de persistência, defina o contrato necessário no núcleo da aplicação. A infraestrutura implementa esse contrato e o Spring conecta a implementação ao caso de uso. As dependências de código da camada HTTP e da infraestrutura apontam para o núcleo.

## Convenções

- Escreva a documentação em português e use nomes de classes, funções, variáveis e demais identificadores de código em inglês.
- Use UTF-8 e inclua uma nova linha no fim de cada arquivo. Siga o `.editorconfig` para a indentação e o tratamento de espaços finais.
- Use Conventional Commits nas mensagens de commit, como `chore: preparar a fundação do backend Spring Boot`.

## Branches e Pull Requests

1. Crie uma branch de trabalho a partir de `origin/main` para cada alteração. Toda alteração em `main` deve chegar por Pull Request.
2. Mantenha o PR pequeno e restrito ao escopo aprovado. Revise o diff, execute as verificações aplicáveis e descreva no PR o que mudou e o que foi verificado.
3. Abra o PR com `main` como base. Todo PR exige revisão humana antes do merge.
4. Agentes de IA podem implementar, verificar e abrir PRs dentro do escopo aprovado. Agentes de IA não podem dar a aprovação definitiva nem realizar merges em `main`.
5. Somente Guilherme, responsável pelo projeto, pode decidir e executar o merge em `main`.
