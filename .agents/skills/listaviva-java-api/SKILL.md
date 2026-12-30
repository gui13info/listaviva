---
name: listaviva-java-api
description: Implementa casos de uso e endpoints REST no backend Java e Spring MVC do ListaViva a partir de um fluxo aprovado com o frontend.
---

# Do contrato HTTP ao caso de uso

- Registre com o agente Angular o método, o caminho, um exemplo de JSON de entrada e saída e os códigos de resposta observáveis. Esclareça quem fornece identificadores, como tratar campos ausentes e como a tela reconhecerá um erro. Faça essas escolhas a partir dos critérios de aceite.
- Mapeie os dados HTTP na borda. A aplicação coordena a operação e o domínio verifica as regras que também valeriam fora da API. Mantenha Spring, JDBC e tipos HTTP fora do domínio. Coloque um contrato de persistência no ponto em que o caso de uso precisa dele e implemente-o na infraestrutura.
- Antes de criar uma dependência ou abstração, consulte o POM e os caminhos de execução existentes. Use consultas parametrizadas com o suporte JDBC disponível. Quando várias gravações precisarem ter sucesso juntas, trate a transação na operação completa.
- Teste regras de domínio com JUnit sem subir o Spring. No teste HTTP, percorra a rota real com os dados acordados e verifique o resultado perceptível para o cliente. Em entradas recusadas, confira também que não houve gravação parcial. Preserve dados sensíveis e detalhes internos de exceções fora das respostas.
