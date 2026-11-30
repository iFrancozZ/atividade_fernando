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