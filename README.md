# ListaViva

ListaViva é uma aplicação web para gerenciamento de listas de compras de supermercado.

O objetivo do projeto é facilitar a criação e a organização dessas listas em um único lugar.

## Stack tecnológica

- **Frontend:** Angular e TypeScript.
- **Backend:** Java e Spring Boot.
- **Banco de dados planejado:** PostgreSQL.
- **Ambiente de desenvolvimento planejado:** Docker e Docker Compose.

O uso de inteligência artificial é restrito ao apoio ao desenvolvimento do projeto.

## Estrutura atual

- `frontend/` contém o workspace Angular. Consulte o [README do frontend](frontend/README.md) para executar e validar a aplicação.
- `backend/` contém a fundação da API Spring Boot. Consulte o [README do backend](backend/README.md) para iniciar a aplicação e verificar o endpoint de saúde.
- `docs/` reúne a documentação do projeto. Consulte o [guia de desenvolvimento](docs/desenvolvimento.md) para conhecer as convenções e o fluxo de revisão.

## Diretórios planejados

```text
listaviva/
├── database/        # Scripts e migrations do PostgreSQL
├── infrastructure/  # Docker Compose e configurações de infraestrutura
└── .agents/         # Agentes, skills e workflows de desenvolvimento
```

Os diretórios serão adicionados conforme o projeto evoluir.
