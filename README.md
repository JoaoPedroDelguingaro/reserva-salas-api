# 🏢 Reservas de Salas API

API REST para gerenciar **salas**, **usuários** e **reservas**, com regras de domínio que impedem conflitos de horário. Desenvolvida como desafio final do **Checkpoint Nível 1 de Java** da Alura.

## 🛠️ Tecnologias

- Java 25
- Spring Boot 4.2.0 (Web, Data JPA, Validation)
- Hibernate 7 e PostgreSQL 16
- Maven (com Maven Wrapper)
- JUnit 5 e Mockito
- Docker e Docker Compose

## 📐 Regras de domínio

### Sala
- A **capacidade** deve ser positiva (maior que zero).
- Uma sala **inativa** não aceita novas reservas.

### Usuário
- Identificado por `id` e `nome` (obrigatório).

### Reserva
- Pertence a **uma sala** e a **um usuário**.
- O **fim deve ser depois do início**.
- Só pode ser criada em uma **sala ativa**.

### Regra de não sobreposição

A mesma sala não pode ter reservas sobrepostas. O intervalo é **semiaberto**: o início conta, o fim não.

Duas reservas conflitam quando:

```
A.início < B.fim  E  B.início < A.fim
```

| Reserva existente | Nova reserva | Conflita? |
|---|---|---|
| 10h–12h | 11h–13h | ✅ Sim (sobreposição parcial) |
| 10h–12h | 09h–11h | ✅ Sim (sobreposição parcial) |
| 10h–12h | 10h30–11h30 | ✅ Sim (dentro da existente) |
| 10h–12h | 09h–13h | ✅ Sim (contém a existente) |
| 10h–12h | 10h–12h | ✅ Sim (intervalo idêntico) |
| 10h–12h | **12h–14h** | ❌ Não (começa quando a outra termina) |
| 10h–12h | **08h–10h** | ❌ Não (termina quando a outra começa) |
| 10h–12h (cancelada) | 11h–13h | ❌ Não (cancelada não bloqueia) |
| 10h–12h em outra sala | 11h–13h | ❌ Não (salas diferentes) |

A regra existe em dois lugares, e os dois usam as mesmas comparações estritas:

- `Reserva.conflitaCom(outra)`, no domínio, coberta por testes de unidade.
- A consulta `existeConflito`, no `ReservaRepository`, usada pelo service na hora de reservar.

### Estados da reserva

| Status | Significado |
|---|---|
| `ATIVA` | Reserva válida. Entra na checagem de conflito. |
| `CANCELADA` | Reserva cancelada. **Não** entra na checagem de conflito. |
| `ENCERRADA` | Reserva já concluída. |

Transição principal: `ATIVA → CANCELADA`. Apenas reservas `CANCELADA` são ignoradas na checagem de conflito.

<!-- TODO: se houver regra para ENCERRADA (quem encerra e quando), descrever aqui. Se o status não for usado, remover a linha da tabela. -->

## 🧭 Decisões de projeto

- **Inativar em vez de excluir:** uma sala já usada deve ser desativada, preservando o histórico das reservas. Desativar uma sala **não cancela** as reservas que já existiam; a regra vale apenas para novas reservas.
- **Remoção protegida:** sala ou usuário que possui reservas (de qualquer status) não pode ser removido, para não deixar reservas apontando para registros inexistentes.
- **Reservas canceladas** são mantidas no banco (histórico) e apenas deixam de bloquear o horário.
- **Validação em camadas:** o Bean Validation nos DTOs barra entradas inválidas na API, e as validações de domínio nas entidades garantem que nenhum objeto inválido seja criado.
- **Transações nos services:** métodos que alteram entidades são `@Transactional`, para o Hibernate gravar as mudanças. A criação de reserva lê o conflito e grava na mesma transação.
- **Paginação:** a listagem de reservas é paginada (`page`, `size` e `sort`).

<!-- TODO: descrever a decisão de lazy/eager nas associações de Reserva (sala e usuario) e o motivo. -->

## 🏗️ Arquitetura

```
controller → service → repository → banco
                ↓
              model (regras de domínio)
```

- **controller:** recebe e devolve HTTP, sem regra de negócio.
- **service:** regras de negócio e orquestração.
- **repository:** persistência com Spring Data JPA.
- **model:** entidades com as validações de domínio.
- **dto:** objetos de entrada e saída da API.
- **exception:** exceções próprias, convertidas em respostas HTTP por um `@RestControllerAdvice`.

## 🚀 Como executar

### Com Docker (API + banco)

1. Crie o arquivo de variáveis e defina a senha do banco:
   ```bash
   cp .env.example .env
   ```
2. Suba tudo:
   ```bash
   docker compose up --build
   ```
3. A API fica em `http://localhost:8080`. O PostgreSQL fica exposto na porta `5433` do seu computador.

Para parar: `docker compose down`. Para apagar também os dados do banco: `docker compose down -v`.

### Sem Docker para a API

**Opção 1: só o banco no Docker** (usa a porta `5433` do compose, que é o padrão do projeto):

```bash
docker compose up db
./mvnw spring-boot:run
```

**Opção 2: PostgreSQL instalado na máquina.** Crie o banco `reservas` e aponte a URL para a porta do seu PostgreSQL (geralmente `5432`):

```bash
DB_URL=jdbc:postgresql://localhost:5432/reservas
```

Em ambas, defina `DB_PASSWORD` como variável de ambiente.
### Variáveis de ambiente

| Variável | Descrição | Padrão |
|---|---|---|
| `DB_URL` | URL JDBC do banco | `jdbc:postgresql://localhost:5432/reservas` |
| `DB_USER` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | *(obrigatória)* |

> O arquivo `.env` **não é versionado**. Use o `.env.example` como modelo.

### Perfis

| Perfil | Uso | Banco |
|---|---|---|
| `dev` (padrão) | Execução local e Docker | PostgreSQL |
| `test` | Testes que sobem o Spring | H2 em memória |

## 📡 Endpoints

Todas as rotas têm o prefixo `/api/v1`.

### Salas

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| `POST` | `/salas` | Criar sala | 201 |
| `GET` | `/salas` | Listar salas | 200 |
| `GET` | `/salas/{id}` | Buscar por id | 200 |
| `PATCH` | `/salas/{id}/desativar` | Desativar sala | 200 |
| `PATCH` | `/salas/{id}/reativar` | Reativar sala | 200 |
| `DELETE` | `/salas/{id}` | Remover sala | 200 |

Corpo do `POST /salas`:

```json
{ "capacidade": 10 }
```

### Usuários

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| `POST` | `/usuarios` | Criar usuário | 201 |
| `GET` | `/usuarios` | Listar usuários | 200 |
| `GET` | `/usuarios/{id}` | Buscar por id | 200 |
| `PATCH` | `/usuarios/{id}/atualizar` | Atualizar usuário | 200 |
| `DELETE` | `/usuarios/{id}` | Remover usuário | 200 |

Corpo do `POST /usuarios` e do `PATCH /usuarios/{id}/atualizar`:

```json
{ "nome": "Maria Souza" }
```

### Reservas

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| `POST` | `/reservas` | Reservar uma sala | 201 |
| `GET` | `/reservas` | Listar reservas (paginado) | 200 |
| `GET` | `/reservas/{id}` | Buscar por id | 200 |
| `PATCH` | `/reservas/{id}/cancelar` | Cancelar reserva | 200 |

Corpo do `POST /reservas`:

```json
{
  "usuarioId": 1,
  "salaId": 1,
  "inicio": "2026-12-22T10:00:00",
  "fim": "2026-12-22T12:00:00"
}
```

Listagem paginada: `GET /reservas?page=0&size=10&sort=id,desc`. O padrão é página `0`, tamanho `10`, ordenada por `id`.

### Formato dos erros

```json
{
  "timestamp": "2026-12-21T10:15:30",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "A capacidade deve ser maior que 0",
  "caminho": "/api/v1/salas",
  "campo": "capacidade"
}
```

| Status | Quando acontece |
|---|---|
| `400` | Entrada inválida ou regra de negócio violada (capacidade inválida, fim antes do início, sala inativa, conflito de horário) |
| `404` | Sala, usuário ou reserva não encontrados |

O campo `campo` só aparece quando o erro está ligado a um campo específico.

<!-- TODO: se o conflito de horário ou a remoção com reservas devolverem 409, acrescentar a linha na tabela acima. -->

## 📬 Testando com Postman

A coleção está em [`reservas.postman_collection.json`](reservas.postman_collection.json).

1. Suba a API (`docker compose up --build`).
2. No Postman, clique em **Import** e selecione o arquivo.
3. A URL base é a variável `baseUrl` (`http://localhost:8080`).
4. Execute as pastas em ordem: **1 - Salas**, **2 - Usuários** e **3 - Reservas**. As reservas usam a sala e o usuário criados antes.

## 🧪 Testes

```bash
./mvnw test
```

No Windows: `.\mvnw.cmd test`.

Os testes de unidade cobrem:

- A **regra de conflito**: sobreposição, bordas (início e fim) e reservas canceladas.
- As **validações de domínio**: capacidade, datas e sala inativa.
- Os **services**, com Mockito simulando os repositórios, incluindo os casos de recurso não encontrado.

## 📁 Estrutura do projeto

```
.
├── src/main/java/com/jptech/reservas
│   ├── controller
│   ├── service
│   ├── repository
│   ├── model
│   ├── dto
│   └── exception
├── src/test
├── postman
│   └── reservas.postman_collection.json
├── Dockerfile
├── docker-compose.yml
└── .env.example
```

## 📄 Licença

Projeto de estudo, sem fins comerciais.