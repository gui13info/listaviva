# Backend do ListaViva

API REST em Java 25 e Spring Boot 4.2.0. O Maven Wrapper 3.3.4 fixa o Maven em 3.10.2 e verifica o SHA-256 da distribuição. A primeira execução precisa de acesso ao Maven Central para baixar o Maven e as dependências.

## Listas e itens

Envie JSON com `Content-Type: application/json`. A API gera os UUIDs. Nomes podem se repetir. Selecione uma lista pelo `id` retornado ao criá-la ou consultá-la.

| Método e caminho | Corpo da requisição | Resposta de sucesso |
| --- | --- | --- |
| `GET /api/lists` | — | 200 com um array de listas |
| `POST /api/lists` | `{"name":"Mercado"}` | 201 com a lista criada |
| `GET /api/lists/{id}/items` | — | 200 com um array de itens daquela lista |
| `POST /api/lists/{id}/items` | `{"name":"Café","quantity":1.125,"unit":"kg"}` | 201 com o item criado |
| `PUT /api/lists/{listId}/items/{itemId}` | `{"name":"Arroz","quantity":2.5,"unit":"g"}` | 200 com o item atualizado, mantendo o ID e a posição |
| `DELETE /api/lists/{listId}/items/{itemId}` | — | 204 sem corpo |

Exemplos de lista e item retornados pelos POSTs e presentes nos arrays dos GETs

```json
{"id":"839f04ab-647e-4296-80ca-a5b2d28dce9a","name":"Mercado"}
```

```json
{"id":"e241b86e-cc05-467d-a4d0-7e09a68d9fa2","name":"Café","quantity":1.125,"unit":"kg"}
```

As consultas retornam os registros na ordem de criação, do mais antigo ao mais recente. Uma coleção vazia retorna `[]`. O banco atribui uma posição sequencial a cada registro para manter a ordem estável.

Todos os campos indicados nos corpos são obrigatórios. Após remover espaços nas extremidades, nomes devem ter de 1 a 120 caracteres e a unidade livre deve ter de 1 a 20. A quantidade é um número JSON positivo até 999999999.999, com no máximo três casas decimais. Entrada inválida, inclusive UUID malformado, retorna 400. As rotas de itens retornam 404 para lista inexistente. O PUT substitui os três campos do item. Tanto o PUT quanto o DELETE retornam 404 se o item não existir, já tiver sido excluído ou pertencer a outra lista.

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

A migração `src/main/resources/db/migration/V1__create_lists_and_items.sql` cria as tabelas de listas e itens tanto nos testes quanto na aplicação. O esquema `listaviva` é provisionado antes pelo bootstrap do banco. Cada migração concede à aplicação apenas o acesso necessário aos objetos criados. Depois de aplicada em um ambiente compartilhado, uma migração deve ser preservada e a próxima alteração deve usar uma nova versão.

## Configuração

Os padrões compartilhados ficam em `src/main/resources/application.properties`. Defina a variável de ambiente `SERVER_PORT` para trocar a porta HTTP quando necessário. A configuração do Actuator expõe apenas o endpoint de saúde via HTTP e oculta os detalhes dos componentes.

Consulte o [guia de desenvolvimento](../docs/desenvolvimento.md) para a arquitetura, a direção das dependências e as convenções do monorepo.
