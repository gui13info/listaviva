# Backend do ListaViva

Fundação da API REST em Java 25 e Spring Boot 4.2.0. O Maven Wrapper 3.3.4 fixa o Maven em 3.10.2 e verifica o SHA-256 da distribuição. A primeira execução precisa de acesso ao Maven Central para baixar o Maven e as dependências.

## Executar e testar

Abra um terminal em `backend/` com um JDK 25. No Windows, use PowerShell:

```powershell
.\mvnw.cmd --version
.\mvnw.cmd -B clean verify
java -jar .\target\listaviva-backend-0.0.1-SNAPSHOT.jar
```

No Linux, tenha `unzip` disponível para o Wrapper extrair o ZIP da distribuição Maven e validar seu checksum. Use `./mvnw --version` e `./mvnw -B clean verify`. O build executa os testes de integração e gera o JAR executável em `target/`.

Com a aplicação em execução, consulte `http://localhost:8080/actuator/health`. A resposta esperada é HTTP 200 com o campo `status` igual a `UP`. O diagnóstico se refere à aplicação. A verificação de PostgreSQL será acrescentada com a persistência.

## Configuração

Os padrões compartilhados ficam em `src/main/resources/application.properties`. Defina a variável de ambiente `SERVER_PORT` para trocar a porta HTTP quando necessário. A configuração do Actuator expõe apenas o endpoint de saúde via HTTP e oculta os detalhes dos componentes.

Consulte o [guia de desenvolvimento](../docs/desenvolvimento.md) para a arquitetura, a direção das dependências e as convenções do monorepo.
