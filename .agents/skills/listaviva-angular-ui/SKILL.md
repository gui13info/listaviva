---
name: listaviva-angular-ui
description: Implementa telas e interações no frontend Angular standalone e Zoneless do ListaViva, inclusive enquanto a API está em desenvolvimento.
---

# Implementar a tela

- Parta da ação e do resultado esperados pelo usuário. Examine a rota, os componentes próximos e seus testes em `frontend/src/app/`. O shell contém o `RouterOutlet`; adicione uma rota apenas quando a tela precisar de navegação própria.
- Mantenha o estado local no componente quando só ele o consome. Use signals para estado mutável lido pelo template e `computed` para valores derivados. Um Observable existente pode ser consumido com `AsyncPipe`. Esses caminhos notificam o Angular em modo Zoneless.
- Prefira elementos HTML nativos para ações e campos. Associe rótulos aos controles e mensagens de erro aos campos. Preserve foco visível, ordem de teclado e leitura em larguras de celular. Mostre estados de carregamento, vazio ou falha quando o fluxo especificado puder produzi-los.
- Com um contrato HTTP acordado, concentre a chamada em um serviço tipado e traduza a resposta para o estado da tela. Se o endpoint estiver pendente, exercite o componente com dados de exemplo no teste. Mantenha dados fictícios fora da aplicação distribuída. Leve ao coordenador divergências de campos, nulabilidade ou respostas de erro.
- Use os identificadores em inglês, os textos de interface em português e os estilos locais da aplicação. Consulte `frontend/package.json` antes de escolher uma API que exija pacote adicional.
