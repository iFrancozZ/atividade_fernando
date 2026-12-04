# Pedidos API

API REST desenvolvida com **Spring Boot** e **Java 21** para gerenciamento de pedidos, integrada ao **PostgreSQL**, validada com **testes unitários (JUnit 5 + Mockito)**, empacotada via **Maven**, containerizada com **Docker / Docker Compose** e monitorada com **Spring Boot Actuator**.

## Tecnologias e Pré-requisitos

- **Java 21** (`eclipse-temurin:21-jre-alpine` no contêiner)
- **Spring Boot** (Web, Data JPA, Actuator)
- **JUnit 5** e **Mockito** (testes unitários)
- **PostgreSQL 16** (`postgres:16-alpine`)
- **Docker** e **Docker Compose**
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)

## O que foi realizado

- Implementação e validação de **testes unitários** em `PedidoServiceTest` cobrindo listagem, criação com status padrão (`PENDENTE`), validação de valor inválido e busca por pedido inexistente (5 testes executados com 0 falhas).
- Configuração do `src/main/resources/application.properties` com variáveis de ambiente para conexão ao PostgreSQL, geração automática da tabela `pedidos` via Hibernate (`ddl-auto=update`) e exposição do endpoint `/actuator/health`.
- Criação do `Dockerfile` para empacotamento e execução do `.jar` da aplicação.
- Criação do `docker-compose.yml` orquestrando os serviços `pedidos-api` (porta `8080`) e `pedidos-postgres` (porta `5432`, com volume persistente e `healthcheck`).
- Build do artefato `.jar` via Maven Wrapper (`./mvnw clean package -DskipTests`).
- Validação dos contêineres ativos (`docker ps`), criação da tabela `pedidos` no PostgreSQL, saúde da aplicação (`/actuator/health`), endpoint REST (`GET /pedidos`) e execução isolada do `.jar` fora da IDE (`java -jar`).
- Documentação das etapas no `NOTAS.md`.

## Variáveis de Ambiente

| Variável | Padrão Local | Uso no Docker Compose |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/pedidos_db` | `jdbc:postgresql://postgres:5432/pedidos_db` |
| `DB_USER` | `pedidos_user` | `pedidos_user` |
| `DB_PASSWORD` | `pedidos_pass` | `pedidos_pass` |

## Como Executar

### 1. Rodar os testes unitários
```bash
./mvnw test

```

### 2. Gerar o `.jar`

```bash
./mvnw clean package -DskipTests

```

### 3. Subir com Docker Compose (API + PostgreSQL)

```bash
docker compose up --build -d
docker ps

```

Para encerrar os contêineres:

```bash
docker compose down

```

### 4. Executar o `.jar` fora da IDE
Com o PostgreSQL ativo na porta `5432`:
```bash
java -jar target/pedidos-api-0.0.1-SNAPSHOT.jar
```




## Endpoints de Validação

* **Healthcheck (Actuator):** `GET http://localhost:8080/actuator/health`
* **Listar pedidos:** `GET http://localhost:8080/pedidos`

---

## Evidências de Execução

### 1. Testes Unitários (`PedidoServiceTest`)

#### Suíte completa (5 testes — `BUILD SUCCESS`)
<img width="1024" height="481" alt="image" src="https://github.com/user-attachments/assets/8fdbb6bc-da50-4319-b6af-1df80c598df8" />


#### Testes de exceção (valor inválido e pedido inexistente)
<img width="1024" height="560" alt="image" src="https://github.com/user-attachments/assets/0870ba11-3bd7-4717-a0cc-7840fffc57a7" />

#### Teste de status padrão (`PENDENTE`)
<img width="1024" height="495" alt="image" src="https://github.com/user-attachments/assets/46ed8161-b292-46bf-95a6-03911d1caa61" />


### 2. Build do `.jar` (`BUILD SUCCESS`)
<img width="707" height="186" alt="image" src="https://github.com/user-attachments/assets/c9a57768-4f9a-4e11-8679-3e5388fac838" />


### 3. Docker Compose, Hibernate e Contêineres (`docker ps`)

#### Log de inicialização e criação da tabela `pedidos` no PostgreSQL
<img width="1024" height="566" alt="image" src="https://github.com/user-attachments/assets/73a779de-4284-44e3-ad5a-fe68f5b4966d" />


#### Contêineres em execução (`docker ps`)
<img width="715" height="152" alt="image" src="https://github.com/user-attachments/assets/deaebd18-79d9-48f9-8931-70757b24c10e" />


### 4. Actuator (`/actuator/health`) e API (`GET /pedidos`)
<img width="702" height="152" alt="image" src="https://github.com/user-attachments/assets/41905bb7-1655-4dc7-9afe-143af23fb884" />

<img width="705" height="162" alt="image" src="https://github.com/user-attachments/assets/7bce72a5-d54c-4217-bd60-481125901c73" />


### 5. Execução do `.jar` fora da IDE (`java -jar`)
<img width="716" height="522" alt="image" src="https://github.com/user-attachments/assets/9f080e55-79d8-42b0-b054-6bb4631aeaed" />

