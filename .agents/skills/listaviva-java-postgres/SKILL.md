---
name: listaviva-java-postgres
description: Implementa e valida persistência PostgreSQL no ListaViva usando JDBC, migrações Flyway, permissões distintas e integração real com Testcontainers.
---

# Persistência e validação

- Confira as migrações na branch base e na ponta antes de escolher a próxima versão. O SQL compartilhado fica em `backend/src/main/resources/db/migration/`. Preserve versões já aplicadas. Na primeira migração de negócio, siga a transição da V1 exclusiva dos testes descrita no [README do backend](../../../backend/README.md).
- Modele somente os dados e relacionamentos do caso aprovado. Aplique no PostgreSQL as invariantes que precisam valer entre requisições concorrentes. Considere restrições, transações e chaves quando a integridade depender delas.
- O migrador é dono dos objetos no esquema `listaviva`. Conceda a `listaviva_app` os privilégios exigidos pelas consultas, inclusive de sequência quando aplicável. Confira o caminho de escrita e leitura usando a identidade da aplicação. Preserve as restrições sobre DDL e o histórico do Flyway.
- Use o bootstrap existente de `infrastructure/` e um banco descartável via Testcontainers. Para uma operação persistida, verifique o resultado por uma consulta independente após o HTTP. Inclua os caminhos de erro relevantes e confira se migrar novamente deixa o esquema na mesma versão. Preserve o isolamento do teste que encerra o contêiner.
- Em `backend/`, use `.\mvnw.cmd -B clean verify` no PowerShell ou `./mvnw -B clean verify` no Linux, com JDK 25 e Docker acessível. No Linux, o Wrapper requer `unzip`. Informe a plataforma e o resultado realmente observados e diferencie o teste do JAR de um teste que executa o Spring pelo Maven.
