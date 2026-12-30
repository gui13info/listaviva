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
- `backend/` contém a fundação da API Spring Boot. Consulte o [README do backend](backend/README.md) para iniciar a aplicação e verificar o endpoint de saúde.
- `infrastructure/` contém o PostgreSQL para desenvolvimento local. Consulte o [guia de execução do banco](docs/desenvolvimento.md#postgresql-local).
- `docs/` reúne a documentação do projeto. Consulte o [guia de desenvolvimento](docs/desenvolvimento.md) para conhecer as convenções e o fluxo de revisão.
- `.codex/agents/` contém os agentes de desenvolvimento e revisão. As skills do frontend e do backend ficam em `.agents/skills/`.

## Organização futura

As migrações de esquema serão versionadas com o backend.
