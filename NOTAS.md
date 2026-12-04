30/11/2026

### Consideracoes Inicias Pre Projeto

* Esse é meu primeiro projeto mesmo, mal tive contato com codigo, sou 100%  um inciante, apesar de entender a teoria em partes, ainda existem MUITOS furos no meu raciocinio. Meu foco nao é terminar rapido esse projeto, apesar de valer minha nota, e sim apreder. Fiquei feliz por ter ido mal na apresentacao, isso so me mostra o quao despreparado estou e o quao leviano eu venho sendo, mesmo que eu seja bom apresentando, eu preciso dominar o assunto e más apresntacoes so iriam se repetir ao longo do curso caso eu mantivesse essa negligencia. 

### Consideracoes iniciais dia 1 do projeto - 30/11/2026
    
   * primerio realizei as preparacoes basicas para iniciar o projeto como intalar o jdk e a ide, verifiquei o jakarta tamebm e o lombok, faltou o docker mas quando for necessario eu instalo. Me guiei conforme a ia, apesar de passar mais tempo tirando duvidas do que realmente codado. Preciso primeiro entender os processos para depois usar a ia, afinal esse é meu primeiro projeto.

   * Em seguida realizei o processo de criacao da pasta model e as classes Pedido e StatusPedido

   StatusPedido: Restringe os valores possíveis: em vez de deixar o status de um pedido como uma String solta (onde alguém poderia digitar "pago", "PAGO ", "Pago" ou "canceldo" com erro de digitação), o enum define um conjunto fechado e explícito de estados (como PENDENTE, PAGO e CANCELADO).

    Melhora a legibilidade e a segurança em tempo de compilação: o compilador Java garante que você só atribua valores válidos de StatusPedido, evitando bugs bobos por texto mal escrito.

    Integra-se com a entidade Pedido: quando você adicionar o atributo status em Pedido.java (tipado como StatusPedido), o campo passa a carregar esse estado de forma clara e tipada.

- Pedido: Pacote e imports: a classe foi criada no pacote model e recebeu as importações do Jakarta Persistence (@Id, @GeneratedValue e GenerationType).

    Identificador (id): você declarou private Long id; anotado com @Id e @GeneratedValue(strategy = GenerationType.IDENTITY). Isso marca o id como chave primária, usa Long para aceitar null antes de persistir no banco e delega ao banco a geração automática do número sequencial ao inserir o registro.

    Atributo cliente: você adicionou private String cliente; com @Column(nullable = false) para garantir que o banco não aceite um pedido sem cliente (NULL).

* O Que Ainda Falta
  
    Anotação de entidade (@Entity): ainda falta marcar a classe como entidade JPA (e, se quiser, definir explicitamente o nome da tabela com @Table).

    Demais atributos: adicionar descricao, valorTotal, status (usando o enum StatusPedido) e dataCriacao.

  Comportamento e acesso: criar o construtor padrão exigido pelo JPA, o método com @PrePersist (para preencher dados automaticamente antes de salvar, como a data de criação ou status inicial) e os getters/setters.


### Dia 2 do projeto - 01/12/2026

- **Ambiente e compilação:** configurei a identidade do Git na máquina (`user.name` e `user.email`), vinculei o JDK 21 no IntelliJ e rodei `.\mvnw.cmd test`. O teste padrão `contextLoads` falhou com `Failed to determine a suitable driver class` porque o projeto já tem Spring Data JPA, mas ainda não integrei nenhum banco de dados (PostgreSQL entrará na etapa do Docker). Isso reforçou na prática por que testes unitários de Service não devem depender do banco real.

- **Conclusão da entidade `Pedido`:**
  - Adicionei `@Entity` e `@Table(name = "pedidos")` para mapear a classe à tabela no banco.
  - Completei os atributos além do `id`: `cliente`, `descricao`, `valorTotal` (usando `BigDecimal` com `precision = 20, scale = 2` no lugar de `double`/`float` para evitar imprecisão com valores monetários), `status` (com `@Enumerated(EnumType.STRING)` para salvar o nome do enum no banco em vez da posição numérica) e `dataCriacao` (`LocalDateTime` com `updatable = false`).
  - Implementei o método `@PrePersist` (`aoCriar()`) para preencher automaticamente `dataCriacao` e o status inicial `PENDENTE` antes de inserir um registro novo.
  - Adicionei `@Getter`, `@Setter` e `@NoArgsConstructor` do Lombok (evitando `@Data` em entidades JPA como boa prática).

- **Camada `repository` (`PedidoRepository`):** criei a interface estendendo `JpaRepository<Pedido, Long>`, que entrega os métodos básicos de CRUD sem precisar escrever SQL manual. Aprendi na prática que a estrutura de pastas precisa bater exatamente com a declaração do `package` e ficar dentro de `com.example.pedidos.pedidosapi` para o Spring fazer o scan automático.

- **Exceção personalizada (`PedidoNaoEncontradoException`):** criei a exceção estendendo `RuntimeException` no pacote `exception` para sinalizar buscas/alterações em IDs inexistentes. Reforcei que o nome da classe `public` em Java precisa ser idêntico ao nome do arquivo `.java`.

- **Camada `service` (`PedidoService`):**
  - Recebi o `PedidoRepository` via construtor (injeção de dependência), o que vai permitir simular o repositório com `@Mock` nos testes unitários.
  - Implementei as operações de CRUD (`criar`, `listarTodos`, `buscarPorId`, `atualizar` e `deletar`), usando `Optional.orElseThrow(...)` para lançar `PedidoNaoEncontradoException`.
  - Adicionei validação de regra de negócio (`validarValorTotal`) usando `BigDecimal.compareTo` para barrar valores nulos ou menores/iguais a zero (`IllegalArgumentException`).
  - Adicionei logs simples com SLF4J (`org.slf4j.Logger`, tomando cuidado para não importar `java.util.logging.Logger`) registrando eventos e IDs sem expor dados sensíveis.

- **Próximos passos:**
  - Criar `PedidoController` (endpoints REST do CRUD) e `GlobalExceptionHandler` (retornar HTTP 404 e 400).
  - Implementar os testes unitários do `PedidoService` com JUnit 5 e Mockito (Aula 10).

## Dia 3 do Projeto — 03/12/2026: Camada Web, Exceções e Testes Unitários (Aula 10)

### O que foi implementado
- **`PedidoController`:** endpoints REST do CRUD de pedidos.
- **`GlobalExceptionHandler`:** intercepta exceções globalmente com `@RestControllerAdvice`, retornando JSON padronizado via `record ErroResposta` e `@ResponseStatus` (`404` para `PedidoNaoEncontradoException` e `400` para `IllegalArgumentException`).
- **`PedidoServiceTest`:** suíte com 5 testes unitários no padrão AAA (*Arrange, Act, Assert*):
  - **Sucesso (3):** criação de pedido definindo status `PENDENTE`, busca por ID existente e listagem de todos os pedidos.
  - **Erro (2):** rejeição de pedido com valor inválido (`IllegalArgumentException` + `verify(..., never())`) e busca por ID inexistente (`PedidoNaoEncontradoException`).

### Diferença entre JUnit 5 e Mockito
- **JUnit 5:** framework que estrutura, executa e valida os testes (`@Test`, `assertEquals`, `assertNotNull`, `assertThrows`).
- **Mockito:** biblioteca que simula as dependências da classe testada, permitindo definir respostas controladas (`when(...).thenReturn(...)`, `thenAnswer(...)`) e auditar chamadas (`verify(...)`, `never()`).

### Função dos Mocks (`@Mock` e `@InjectMocks`)
- **`@Mock`:** cria um `PedidoRepository` simulado em memória, substituindo o acesso real ao banco de dados.
- **`@InjectMocks`:** instancia o `PedidoService` real e injeta automaticamente o repositório simulado pelo construtor.

### Por que testes unitários de Service não devem depender do PostgreSQL
- **Isolamento:** uma falha no teste deve indicar um erro na regra de negócio, e não indisponibilidade do banco, rede ou credenciais incorretas.
- **Velocidade:** com `@ExtendWith(MockitoExtension.class)`, os testes rodam em memória em cerca de 1 segundo, sem carregar o contexto do Spring Boot nem abrir conexões JDBC.
- **Determinismo:** o resultado não depende de dados previamente gravados no banco, garantindo o mesmo comportamento em qualquer máquina.


## Aula 11 — Build, Docker, PostgreSQL e Actuator

- Configurado `application.properties` com variáveis de ambiente para PostgreSQL e exposição do Spring Boot Actuator (`/actuator/health`).
- Criados `Dockerfile` (imagem `eclipse-temurin:21-jre-alpine`) e `docker-compose.yml` orquestrando `pedidos-api` (porta 8080) e `pedidos-postgres` (`postgres:16-alpine`, porta 5432, com healthcheck).
- Validados: build do `.jar` (`./mvnw clean package -DskipTests`), execução via Docker Compose (`docker ps`), healthcheck com PostgreSQL (`UP`), endpoint `GET /pedidos` (`200 OK`) e execução isolada via `java -jar`.