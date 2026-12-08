---
name: novo-caso-de-uso
description: Implementa uma funcionalidade de ponta a ponta num serviço do finance-api seguindo a Arquitetura Hexagonal - entidade e value objects no domain, porta e caso de uso no application, controller/documento Mongo/adaptador no infra, bean em UseCaseConfig e testes de cada camada. Use para criar entidade, caso de uso, endpoint, repositório Mongo ou "o molde" de um serviço novo.
---

# Novo caso de uso (domain → application → infra)

Pacote base: `br.com.finance.<servico>` (`conta`, `transacao`, `orcamento`, `documento`, `assistenteia`, `notificacao`). Localização exata de cada arquivo: `docs/estrutura-de-pastas.md`, seções 3 e 4. Código em inglês, comentários em português.

Construa nesta ordem e rode `./mvnw -pl <servico> test` ao fim de cada camada.

## 1. domain (Java puro)

Em `domain/model/`, `domain/event/`, `domain/exception/`.

- Nada de Spring, Jackson, Mongo, Lombok ou HTTP.
- Entidade com construtor privado e fábricas que validam: `Account.create(...)` para criar (gera o `UUID` e recebe `Clock`) e `Account.restore(...)` para reconstruir do banco sem disparar regras de criação.
- IDs como `record AccountId(UUID value)`; dinheiro em `Amount` (`BigDecimal` + `Currency`, escala 2, `HALF_EVEN`, comparado com `compareTo`). Nunca `double`.
- Exceções de negócio estendem `BusinessException` (de `financas-commons`); são não checadas.
- Evento de domínio no passado (`AccountCreated`), implementando `DomainEvent`.

**Teste** `domain/.../*Test`: JUnit + AssertJ, sem mocks, sem Spring. Cubra cada invariante (`shouldRejectNegativeAmount`) com `@ParameterizedTest` para variações; datas com `Clock.fixed(...)`.

## 2. application (sem tecnologia)

- `port/in/<Acao><Entidade>UseCase` — interface com Javadoc.
- `port/out/<Coisa>Port` — o que o caso de uso precisa (repositório, cliente, publicador de eventos).
- `usecase/<Acao><Entidade>Service` — implementa o `UseCase`; recebe portas e `Clock` pelo construtor. **Sem anotações do Spring, sem `@Transactional`.**
- `dto/` — `record`s: `<Acao><Entidade>Command` de entrada e `<Entidade>Response` de saída.
- Orquestra: carrega pelas portas, delega a regra para o domínio, salva, publica o evento pela `EventPublisherPort` (que na infra grava na outbox).

**Teste** `application/usecase/*ServiceTest`: `@ExtendWith(MockitoExtension.class)`, mockando **só** as `*Port`. Verifique o que deve acontecer e o que não deve (`verifyNoInteractions(events)` quando a validação falha).

## 3. infra (só adapta e delega)

| O quê | Onde | Pontos de atenção |
|---|---|---|
| Bean do caso de uso | `infra/config/UseCaseConfig` | `@Bean` devolvendo `new <...>Service(...)`; transação com `TransactionTemplate`/decorator aqui, se precisar |
| `Clock` | `infra/config` | `@Bean Clock clock() { return Clock.systemUTC(); }` (uma vez por serviço) |
| Controller | `infra/web/` | `*Request`/`*HttpResponse` como `record`; Bean Validation só no request; `POST` → `201` + `Location`; erros via Problem Details; `userId` nunca no corpo |
| Documento Mongo | `infra/persistence/mongo/` | `<Entidade>Document` com `@Document("plural_snake_case")`, `Decimal128` para dinheiro, enum como `String`, `Instant`; mapper em `mapper/` |
| Repositório | `infra/persistence/mongo/` | interface Spring Data **package-private**, usada só pelo `<Entidade>RepositoryAdapter implements <...>RepositoryPort` |
| Índices | `infra/persistence/mongo/migration/` | changeset Mongock novo (nunca editar um aplicado); toda consulta filtra por `userId` |

`application.yml`: `spring.data.mongodb.uuid-representation: standard`, `spring.threads.virtual.enabled: true`, Actuator com `health` e `prometheus`. Só YAML.

**Testes de infra:**
- `infra/web/*ControllerIT` ou `@WebMvcTest` com o `UseCase` mockado: status, `Location`, Problem Details.
- `infra/persistence/mongo/*RepositoryAdapterIT`: Testcontainers via `support/ContainersConfig` (`@ServiceConnection`, imagem fixa igual à do compose, ex.: `mongo:8.0`). Confira UUID como binário subtipo 4 e `Decimal128`.
- `architecture/LayerRulesTest` (ArchUnit) — crie no primeiro uso do serviço, copiando o exemplo de `docs/etapas.md` (Etapa 8) e trocando o pacote.

## 4. Fechar

```bash
./mvnw -pl <servico> test
./mvnw -pl <servico> verify      # Testcontainers + JaCoCo (80% em domain e application)
```

- Métrica de negócio relevante via Micrometer (`finance.<agregado>.<acao>`).
- Atualize `docs/fluxos.md` se o fluxo é novo ou mudou.
- Siga para a skill `abrir-pr`.
