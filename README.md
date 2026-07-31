# 🏢 API de Reservas de Coworking

API RESTful desenvolvida para gerenciar o agendamento de salas de reunião (individuais e coletivas) e auditórios, permitindo consultas de disponibilidade e prevenindo conflitos de horários.

## 🛠 Tecnologias Utilizadas

* **Linguagem:** Java 17
* **Framework:** Spring Boot (Web, Data JPA, Validation)
* **Banco de Dados:** H2 Database (em memória)
* **Build:** Maven Wrapper
* **Validação:** Jakarta Bean Validation

## ⚙️ Arquitetura e Decisões de Escopo

O projeto foi estruturado focando na separação de responsabilidades e na coesão do código:

* `domain`: Entidades JPA e enums (`Sala`, `Reserva`, `TipoSala`, `StatusReserva`).
* `repository`: Interfaces Spring Data JPA para abstração do acesso a dados.
* `dto`: Objetos de transferência (Request/Response) para isolamento da API.
* `service`: Regras de negócio e validações lógicas.
* `controller`: Endpoints REST e roteamento.
* `exception`: Exceções de domínio e tratamento global via `@RestControllerAdvice`.

**Decisões Técnicas Aplicadas:**

* **Exclusão Lógica:** o cancelamento de uma reserva apenas altera o `status` do registro para `CANCELADA`, preservando o histórico de operações no banco de dados.
* **Sem Autenticação/Autorização:** mantido fora do escopo para focar na lógica principal de agendamento.
* **Sem Paginação:** omitida nas listagens dado o volume de dados previsível para um coworking físico.
* **Migração de Dados:** utilização do `ddl-auto: update` no H2, dispensando scripts de migração externos para facilitar a avaliação local.
* **Mapeamento Direto:** a conversão de Entidade para DTO é feita nos próprios construtores dos DTOs de resposta, evitando dependências externas (como MapStruct) para manter a complexidade baixa.

## 📌 Regras de Negócio

* O cadastro de salas exige nomes únicos (não é possível cadastrar duas salas com o mesmo nome).
* Uma reserva só é aceita se a sala referenciada existir previamente.
* A hora de término de uma reserva deve ser obrigatoriamente posterior à hora de início.
* Reservas confirmadas para a mesma sala na mesma data não podem possuir sobreposição de horários.
* Uma reserva cancelada libera imediatamente o intervalo de tempo para novos agendamentos.
* A validação estrutural de campos obrigatórios ocorre de forma prioritária, bloqueando a requisição antes da execução das regras de negócio.

## 🚀 Como Executar

A aplicação utiliza o banco de dados H2 em memória. Todos os dados são redefinidos a cada inicialização.

1. Certifique-se de ter o Java 17 instalado em seu ambiente.
2. Navegue até o diretório raiz do projeto.
3. Execute o comando correspondente ao seu sistema operacional:

**Windows (PowerShell):**

```powershell
mvnw.cmd spring-boot:run
```

**Linux / macOS (Bash):**

```bash
./mvnw spring-boot:run
```

> **Nota:** não é necessário ter o Maven instalado globalmente. O Maven Wrapper baixará a versão correta de forma automática na primeira execução.

Aguarde a mensagem de inicialização (`Started ReservasApplication`) no terminal. A API estará operacional em `http://localhost:8080`.

Para executar os testes automatizados:

```bash
./mvnw test
```

### Console do H2 (Acesso ao Banco)

Com a API em execução, acesse o painel do banco de dados em `http://localhost:8080/h2-console` utilizando as credenciais abaixo:

* **JDBC URL:** `jdbc:h2:mem:coworkingdb`
* **User Name:** `sa`
* **Password:** (deixe em branco)

### Testando com Postman / Insomnia

Para facilitar os testes, importe o arquivo `coworking-api-collection.json` (localizado na raiz do repositório) em seu API Client favorito. A coleção contém todas as requisições organizadas, englobando cenários de sucesso e falha (conflitos, payloads inválidos).

## 🛣️ Endpoints Disponíveis

### Salas

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/salas` | Cadastra uma nova sala. |
| `GET` | `/api/salas` | Lista todas as salas cadastradas. |
| `GET` | `/api/salas/livres` | Lista salas disponíveis (sem conflito) em um dado intervalo. |

**Parâmetros de `/livres`:** requer `data`, `horaInicio`, `horaFim` como query parameters.

**Formatos aceitos em `tipo`:** `SALA_COLETIVA`, `SALA_INDIVIDUAL` ou `AUDITORIO`.

### Reservas

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/reservas` | Registra uma reserva com validação de conflito de horário. |
| `GET` | `/api/reservas/agenda` | Consulta a lista de reservas ativas de um dia específico. |
| `DELETE` | `/api/reservas/{id}` | Realiza o cancelamento lógico de uma reserva existente. |

**Parâmetro de `/agenda`:** requer `data` como query parameter.

## 💻 Exemplos de Uso e Comportamento do Sistema

Os exemplos abaixo utilizam o utilitário `curl`.

### 1. Cadastrar uma sala

```bash
curl -X POST http://localhost:8080/api/salas \
  -H "Content-Type: application/json" \
  -d '{"nome": "Sala Coletiva", "tipo": "SALA_COLETIVA", "capacidade": 10}'
```

Resposta HTTP 201 (Created):

```json
{
  "id": 1,
  "nome": "Sala Coletiva",
  "tipo": "SALA_COLETIVA",
  "capacidade": 10
}
```

**Por dentro da API:** o método `SalaController.create()` intercepta a entrada via `SalaRequest` (protegendo a entidade) e aciona o Jakarta Bean Validation através da anotação `@Valid`. Payloads nulos ou incompletos são rejeitados imediatamente. Na camada de serviço, o método `findByNomeIgnoreCase` garante a unicidade do nome antes da persistência. O retorno encapsula os dados na classe `SalaResponse`.

### 2. Listar todas as salas

```bash
curl http://localhost:8080/api/salas
```

**Por dentro da API:** endpoint sem parâmetros obrigatórios que invoca o `findAll()` do repositório através do `SalaService`. A lista resultante é formatada por uma Stream e convertida em objetos `SalaResponse`, padronizando o formato de saída da API.

### 3. Criar uma reserva

```bash
curl -X POST http://localhost:8080/api/reservas \
  -H "Content-Type: application/json" \
  -d '{"salaId": 1, "data": "2026-08-10", "horaInicio": "09:00:00", "horaFim": "10:00:00", "responsavel": "Ana Carolina"}'
```

Resposta HTTP 201 (Created):

```json
{
  "id": 1,
  "nomeSala": "Sala Coletiva",
  "data": "2026-08-10",
  "horaInicio": "09:00:00",
  "horaFim": "10:00:00",
  "responsavel": "Ana Carolina",
  "status": "CONFIRMADA"
}
```

**Por dentro da API:** a lógica aplica validações ordenadas. Primeiro, certifica-se de que a `horaFim` é maior que `horaInicio`. Em seguida, valida a existência da sala (retornando erro `404` caso não exista). Por fim, o banco de dados é consultado para atestar a ausência de conflitos. O agendamento é salvo, e a entidade recebe automaticamente o status `CONFIRMADA` através do construtor.

### 4. Conflito de Horário (Regra de Negócio)

```bash
curl -i -X POST http://localhost:8080/api/reservas \
  -H "Content-Type: application/json" \
  -d '{"salaId": 1, "data": "2026-08-10", "horaInicio": "09:30:00", "horaFim": "10:30:00", "responsavel": "Carlos Dias"}'
```

Resposta HTTP 409 (Conflict):

```json
{
  "erro": "Ja existe uma reserva para a sala 'Sala Coletiva' no horário informado"
}
```

**Por dentro da API:** a query `buscarConflitos` mapeia interseções parciais utilizando a lógica de sobreposição (`horaInicio < :horaFim AND horaFim > :horaInicio`). A falha dispara a exceção personalizada `ConflitoHorarioException`, interceptada pelo handler global que a formata no código HTTP apropriado.

### 5. Payload Inválido (Validação Estrutural)

```bash
curl -i -X POST http://localhost:8080/api/reservas \
  -H "Content-Type: application/json" \
  -d '{"salaId": 1, "data": "2026-08-10", "horaInicio": "13:00:00", "horaFim": "14:00:00"}'
```

Resposta HTTP 400 (Bad Request):

```json
{
  "responsavel": "O responsável é obrigatório"
}
```

**Por dentro da API:** a ausência de uma chave bloqueia a execução da API no nível de roteamento via `MethodArgumentNotValidException`. O `ApiExceptionHandler` captura o erro e itera sobre os campos problemáticos, entregando um mapeamento claro das correções necessárias diretamente ao cliente.

### 6. Consultar salas livres

```bash
curl "http://localhost:8080/api/salas/livres?data=2026-08-10&horaInicio=09:00:00&horaFim=10:00:00"
```

**Por dentro da API:** este `GET` aplica a reutilização do método de busca de conflitos. A rotina itera sobre a lista de salas e filtra dinamicamente aquelas que retornam vazio ao confrontar o horário fornecido, evitando duplicação de lógicas de negócio.

### 7. Consultar a agenda do dia

```bash
curl "http://localhost:8080/api/reservas/agenda?data=2026-08-10"
```

**Por dentro da API:** recurso otimizado através da query semântica `findByDataAndStatusOrderByHoraInicioAsc`. A ordenação cronológica e o filtro pelo status restritivo (`CONFIRMADA`) ocorrem diretamente no processamento relacional do banco, entregando a carga pronta e poupando recursos operacionais da aplicação.

### 8. Cancelar uma reserva

```bash
curl -i -X DELETE http://localhost:8080/api/reservas/1
```

Resposta HTTP 204 (No Content)

**Por dentro da API:** embora o mapeamento exija o verbo HTTP `DELETE`, a instrução em `ReservaService.cancelar()` executa uma exclusão lógica, redefinindo o status e persistindo a alteração. O Spring devolve o status `204` sinalizando sucesso na execução, sem sobrecarga de resposta no corpo da requisição.
