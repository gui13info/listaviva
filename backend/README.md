# Backend do ListaViva

Fundação da API REST em Java 25 e Spring Boot 4.2.0. O Maven Wrapper 3.3.4 fixa o Maven em 3.10.2 e verifica o SHA-256 da distribuição. A primeira execução precisa de acesso ao Maven Central para baixar o Maven e as dependências.

## Validar o build

Abra um terminal em `backend/` com um JDK 25. No Windows, use PowerShell:

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -B clean verify
```

No Linux, tenha `unzip` disponível para o Wrapper extrair o ZIP da distribuição Maven e validar seu checksum. Use `./mvnw --version` e `./mvnw -B clean verify`. Execute o build a partir do módulo dentro do monorepo. Os testes precisam de um Docker acessível, com contêineres Linux. Testcontainers inicia um PostgreSQL descartável, copia o script de inicialização de `infrastructure/` e usa uma porta livre e credenciais temporárias. O banco de desenvolvimento pode estar desligado.

## Executar com PostgreSQL

Inicie o banco pelo [guia de desenvolvimento](../docs/desenvolvimento.md#postgresql-local). Configure as variáveis abaixo no ambiente do processo Java, por exemplo na configuração de execução local do IntelliJ. O Compose lê seu próprio `.env`. O processo Java iniciado fora do Compose recebe as variáveis do terminal ou da IDE.

| Variável | Valor para o ambiente local |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://127.0.0.1:5432/listaviva?currentSchema=listaviva`. Ajuste a porta se tiver alterado `POSTGRES_PORT`. |
| `SPRING_DATASOURCE_USERNAME` | O padrão é `listaviva_app`. |
| `SPRING_DATASOURCE_PASSWORD` | Mesmo valor de `APP_PASSWORD` do banco local. |
| `SPRING_FLYWAY_URL` | Por padrão, usa a URL da aplicação. |
| `SPRING_FLYWAY_USER` | O padrão é `listaviva_migrator`. |
| `SPRING_FLYWAY_PASSWORD` | Mesmo valor de `MIGRATOR_PASSWORD` do banco local. |

Após o build, execute `java -jar target/listaviva-backend-0.0.1-SNAPSHOT.jar` no diretório `backend/`. Consulte `http://localhost:8080/actuator/health`. HTTP 200 com `status` igual a `UP` indica que o backend consegue obter uma conexão do pool da aplicação. Se o banco parar, o endpoint passa a responder HTTP 503. O endpoint `/actuator/env` permanece indisponível.

### Migrações

Ao iniciar, o Flyway usa a conta de migração para validar as versões aplicadas e registrar as novas em `listaviva.flyway_schema_history`. Um banco inacessível ou uma falha de migração interrompe a inicialização. Se o Flyway conectar e a saúde do backend indicar falha, confira também a senha da aplicação. Mantenha ambas as senhas fora do Git e dos logs.

A migração `V1__verify_flyway.sql` é exclusiva dos testes e fica fora do JAR. A primeira migração de negócio deverá substituí-la nos testes e ficar em `src/main/resources/db/migration/`. O esquema `listaviva` é provisionado antes pelo bootstrap do banco. Cada migração concede à aplicação apenas o acesso necessário aos objetos criados. Depois de aplicada em um ambiente compartilhado, uma migração deve ser preservada e a próxima alteração deve usar uma nova versão.

## Configuração

Os padrões compartilhados ficam em `src/main/resources/application.properties`. Defina a variável de ambiente `SERVER_PORT` para trocar a porta HTTP quando necessário. A configuração do Actuator expõe apenas o endpoint de saúde via HTTP e oculta os detalhes dos componentes.

Consulte o [guia de desenvolvimento](../docs/desenvolvimento.md) para a arquitetura, a direção das dependências e as convenções do monorepo.
