---
name: listaviva-angular-validation
description: Verifica telas do ListaViva com TestBed, Vitest e os scripts do workspace Angular, cobrindo comportamento, acessibilidade e integração HTTP conforme o escopo.
---

# Validar a tela

- Converta os critérios de aceite em interações observáveis no DOM. Monte o componente standalone com TestBed, dispare o evento que um usuário produziria e aguarde `fixture.whenStable()` antes da asserção. Uma chamada a `detectChanges()` após cada evento pode mascarar uma atualização que falharia em modo Zoneless.
- Se houver navegação, exercite a rota real e confira o destino. Se houver serviço HTTP, use `provideHttpClient()` antes de `provideHttpClientTesting()` e valide método, URL e respostas acordadas com `HttpTestingController`. Diferencie teste com API simulada de execução com o backend real.
- Em `frontend/`, siga o [README do workspace](../../../frontend/README.md). Em checkout novo, instale com `npm ci --strict-peer-deps`. Execute `npm run format:check`, `npm run lint`, `npm test -- --watch=false` e `npm run build -- --configuration production`. Confira o diff para detectar alterações fora dos arquivos atribuídos.
- Para mudanças visuais, confira a tela em navegador em largura estreita e larga e percorra o fluxo pelo teclado. Registre quais comportamentos foram observados, quais foram cobertos apenas no DOM simulado e o que ficou pendente quando o navegador ou a API não estiver disponível.
