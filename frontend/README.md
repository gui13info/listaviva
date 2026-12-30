# Frontend do ListaViva

Aplicação Angular standalone com TypeScript. O workspace e o lockfile ficam em `frontend/`.

## Ambiente local

Use Node.js 26.13.1 e npm 11.20.0. Execute os comandos abaixo a partir de `frontend/`. Os scripts npm usam o CLI instalado no workspace.

```powershell
npm ci --strict-peer-deps
npm start
```

A aplicação fica disponível em `http://localhost:4200/`.

## Integração das listas

Inicie a [API local](../backend/README.md) em `http://localhost:8080`. O `ng serve` usa `proxy.conf.json` para encaminhar `/api/**` sem remover o prefixo. Em produção, configure o servidor da aplicação para encaminhar esse mesmo caminho à API.

Na página inicial, crie uma lista ou escolha uma existente. Informe o item, a quantidade (por exemplo, `1,25`) e a unidade livre. Confirme com Enter ou pelo botão. A tela usa GET e POST em `/api/lists` e `/api/lists/{id}/items`. A API deve devolver as coleções em ordem de criação crescente com desempate estável e os objetos criados com ID. Os testes simulam o HTTP e dispensam o backend.

Em cada item, **Editar** abre os dados atuais para alteração. Salve ou cancele. **Excluir** exige confirmação e remove apenas o item escolhido. Enquanto a janela estiver aberta, a lista permanece selecionada. Falhas mantêm os dados para uma nova tentativa.

As duas operações usam `/api/lists/{listId}/items/{itemId}`. O PUT envia `{name, quantity, unit}` com as mesmas regras do cadastro e recebe o item atualizado com HTTP 200, mantendo o ID e a posição. O DELETE não envia corpo e espera HTTP 204 sem corpo. A API responde com 400 para dados ou IDs inválidos e 404 para lista ou item inexistente ou sem vínculo entre si.

## Exceção temporária para o binding WASI do OXC

O `@angular/build@22.3.0` inclui o binding WASI opcional `@oxc-parser/binding-wasm32-wasi@0.158.0`. Esse binding declara `@emnapi/core` e `@emnapi/runtime` em `2.0.0-alpha.6`, versão fora da faixa aceita pelo `@napi-rs/wasm-runtime@1.2.7`. O conflito impede a resolução com `--strict-peer-deps`.

O `overrides` do `package.json` fixa os dois pacotes `@emnapi` em `2.0.0-beta.3` apenas para esse binding. A instalação continua com verificação estrita de dependências. A exceção se aplica ao fallback WASI da ferramenta de build.

Reavalie o override ao atualizar o Angular Build ou quando houver uma correção publicada para o binding. Remova a exceção quando for possível regenerar o lockfile e validar a instalação limpa e o build com a resolução estrita no Windows e no Linux.

## Verificações

| Comando                                       | Finalidade                                             |
| --------------------------------------------- | ------------------------------------------------------ |
| `npm run format`                              | Aplica a formatação com Prettier.                      |
| `npm run format:check`                        | Verifica a formatação sem gravar arquivos.             |
| `npm run lint`                                | Verifica TypeScript e templates com ESLint.            |
| `npm test -- --watch=false`                   | Executa os testes com Vitest uma vez.                  |
| `npm run build -- --configuration production` | Gera o build de produção em `dist/listaviva/browser/`. |

## Detecção de mudanças Zoneless

A aplicação usa o modo Zoneless do Angular. O Angular agenda a atualização da tela a partir de notificações, como alterações em signals lidos pelo template, eventos do template e emissões consumidas pelo `AsyncPipe`.

Para estado assíncrono exibido na interface, use signals ou `AsyncPipe`. Em integrações que atualizam propriedades comuns, use `ChangeDetectorRef.markForCheck()` quando for preciso sinalizar a mudança ao Angular. Em testes de componentes, use `fixture.whenStable()` para aguardar a atualização programada.

Consulte o [guia de desenvolvimento do monorepo](../docs/desenvolvimento.md) para as convenções e o fluxo de revisão.
