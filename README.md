# ListaViva

ListaViva é uma aplicação web para gerenciamento de listas de compras de supermercado.

O objetivo do projeto é facilitar a criação e a organização dessas listas em um único lugar.

## Stack tecnológica

- **Frontend:** Angular e TypeScript.
- **Backend:** Java e Spring Boot.
- **Banco de dados local:** PostgreSQL 18.7.
- **Infraestrutura local:** Docker e Docker Compose.

O uso de inteligência artificial é restrito ao apoio ao desenvolvimento do projeto.

## Estrutura atual

- `frontend/` contém o workspace Angular. Consulte o [README do frontend](frontend/README.md) para executar e validar a aplicação.
- `backend/` contém a API Spring Boot de listas e itens. Consulte o [README do backend](backend/README.md) para o contrato HTTP e a execução local.
- `infrastructure/` contém o PostgreSQL para desenvolvimento local. Consulte o [guia de execução do banco](docs/desenvolvimento.md#postgresql-local).
- `docs/` reúne a documentação do projeto. Consulte o [guia de desenvolvimento](docs/desenvolvimento.md) para conhecer as convenções e o fluxo de revisão.
- `.codex/agents/` contém os agentes de desenvolvimento e revisão. As skills do frontend ficam em `.agents/skills/`.

## Banco de dados

As [migrações Flyway](backend/src/main/resources/db/migration/) são versionadas com a aplicação e executadas na inicialização.
