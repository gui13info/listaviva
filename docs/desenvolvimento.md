# Guia de desenvolvimento

## Organização do monorepo

- `frontend/` contém a aplicação Angular e TypeScript, com o código em `src/`, o manifesto npm e o lockfile. Consulte o [README do frontend](../frontend/README.md) para executar as verificações locais.
- `backend/` contém a fundação da API REST em Java e Spring Boot. Consulte o [README do backend](../backend/README.md) para executar a aplicação e os testes com Maven Wrapper.
- `infrastructure/` contém o Docker Compose, o exemplo de configuração local e o script de inicialização do PostgreSQL.
- `docs/` reúne os requisitos, as convenções e as decisões técnicas do projeto.
- As futuras migrações Flyway ficarão em `backend/src/main/resources/db/migration/`, junto da aplicação que depende do esquema.
- O agente [`listaviva_angular`](../.codex/agents/listaviva_angular.toml) usa as skills de [implementação de telas](../.agents/skills/listaviva-angular-ui/SKILL.md) e [validação do frontend](../.agents/skills/listaviva-angular-validation/SKILL.md).
- O agente [`listaviva_java`](../.codex/agents/listaviva_java.toml) usa as skills de [casos de uso e API REST](../.agents/skills/listaviva-java-api/SKILL.md) e [persistência e testes com PostgreSQL](../.agents/skills/listaviva-java-postgres/SKILL.md).
- O agente [`listaviva_reviewer`](../.codex/agents/listaviva_reviewer.toml) faz a revisão independente do diff do PR.

## Arquitetura do backend

O backend é um monólito organizado em camadas pragmáticas. A camada HTTP traduz requisições e respostas. A aplicação coordena os casos de uso, e o domínio concentra as regras de negócio.

O domínio não depende da infraestrutura. Quando um caso de uso precisar de persistência, defina o contrato necessário no núcleo da aplicação. A infraestrutura implementa esse contrato e o Spring conecta a implementação ao caso de uso. As dependências de código da camada HTTP e da infraestrutura apontam para o núcleo.

## PostgreSQL local

Use o Docker Desktop com contêineres Linux no Windows ou o Docker Engine com Compose no Linux. Entre em `infrastructure/` e copie `.env.example` para `.env` uma vez. Use `Copy-Item .env.example .env` no PowerShell ou `cp .env.example .env` no Linux. Preencha as três senhas com valores locais distintos. Use aspas simples no arquivo para preservar caracteres como `$` e `#`. O Git ignora o arquivo preenchido.

Execute os comandos abaixo nesse diretório. O primeiro valida a configuração sem imprimir os valores. O segundo aguarda até que o PostgreSQL aceite conexões TCP.

```sh
docker compose config --quiet
docker compose up -d --wait --wait-timeout 90 db
docker compose ps db
```

No DBeaver, conecte-se a `127.0.0.1`, porta `5432`, banco `listaviva`, usuário `listaviva_app` e senha de `APP_PASSWORD`. Se outra aplicação ocupar essa porta, altere `POSTGRES_PORT` no arquivo local e repita o comando `up`. A porta interna do contêiner continua sendo `5432`. Para conferir também pelo terminal, use o comando abaixo e informe a senha no prompt.

```sh
docker compose exec db psql -h 127.0.0.1 -U listaviva_app -d listaviva -W -c "SELECT current_user, current_database(), has_schema_privilege(current_user, 'listaviva', 'CREATE') AS can_create;"
```

O resultado esperado é `listaviva_app`, `listaviva` e `f`. O serviço inicia sob demanda com `up`. Para interromper e retomar, use `docker compose stop db` e `docker compose up -d --wait db`. O volume nomeado guarda os dados mesmo quando o contêiner é recriado. O Git versiona a configuração que permite reproduzir o ambiente. A opção `down -v` apaga o volume e os dados locais.

### Inicialização e permissões

A imagem oficial do PostgreSQL 18 monta os dados em `/var/lib/postgresql`. No primeiro uso de um volume vazio, ela cria o banco e executa `postgres/init/01-create-roles.sh`. O script configura os seguintes usuários em uma transação.

| Usuário | Uso |
| --- | --- |
| `postgres` | Administração local e inicialização do volume. Usa `POSTGRES_PASSWORD`. |
| `listaviva_migrator` | Dono do esquema `listaviva`, com permissão para criar os objetos das futuras migrações. Usa `MIGRATOR_PASSWORD`. |
| `listaviva_app` | Conexão da aplicação, com acesso ao esquema. Cada migração futura deverá conceder as permissões necessárias sobre seus objetos. Usa `APP_PASSWORD`. |

O PostgreSQL autentica as conexões TCP com SCRAM-SHA-256. O healthcheck confirma que o servidor aceita conexões. A consulta autenticada acima verifica também o usuário e suas permissões. Se o primeiro início falhar, consulte `docker compose logs db` localmente e verifique os usuários e o esquema antes de reutilizar o volume. A imagem só executa os scripts de inicialização em um diretório de dados vazio.

Alterar uma senha no `.env` não atualiza o catálogo de um volume existente. Para rotacioná-la, abra `docker compose exec db psql -U postgres -d listaviva`, use por exemplo `\password listaviva_app`, atualize o arquivo local e recrie o serviço com `docker compose up -d --wait db`. Evite publicar saídas de inspeção do contêiner ou do Compose que incluam as variáveis resolvidas. Em produção, as credenciais e o acesso administrativo devem ser provisionados separadamente.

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

O [fluxo de revisão por agente](../AGENTS.md) orienta quem prepara o PR. Para solicitar outra análise no Codex, peça: “Delegue a revisão do PR ao `listaviva_reviewer` e apresente os achados para minha decisão”. O parecer identifica o commit analisado para que você possa conferir se está revisando a mesma versão.
