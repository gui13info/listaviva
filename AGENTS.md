# Revisão de Pull Requests

Siga o [guia de desenvolvimento](docs/desenvolvimento.md) e trabalhe em branch própria a partir de `origin/main`.

Ao coordenar o desenvolvimento paralelo de uma tela aprovada, delegue o frontend ao `listaviva_angular`. Informe o fluxo, os critérios de aceite, os arquivos atribuídos e a versão do contrato HTTP, se houver. Para branches simultâneas, use worktrees distintos. Se dois agentes precisarem editar o mesmo arquivo, atribua a integração a um deles.

Delegue a implementação do backend Java ao `listaviva_java`. Para um caso de uso que atravesse as duas camadas, forneça aos agentes o mesmo contrato HTTP e os mesmos exemplos de aceite. Atribua as migrações ao backend e confira a integração entre as duas pontas antes da entrega.

Antes de entregar um PR a Guilherme, delegue a revisão do diff ao subagente `listaviva_reviewer`. Forneça o escopo autorizado, os critérios de aceite, os SHAs atuais da base e da ponta do PR e os resultados das verificações. Se o cliente não carregar o agente por nome, delegue a uma sessão independente com as [instruções do revisor](.codex/agents/listaviva_reviewer.toml). Se a delegação estiver indisponível, sinalize que a revisão independente está pendente.

Apresente a Guilherme o parecer, o SHA revisado e os achados em aberto. Se houver alterações na ponta ou na base antes da entrega, atualize as referências e solicite nova análise. Somente Guilherme aprova e realiza o merge.
