---
name: adaptador-externo
description: Cria no finance-api um adaptador para chamada externa (outro serviço via HTTP, RustFS/S3 ou API do Claude) com Resilience4j - porta no application, HTTP Interface ou SDK no infra, @CircuitBreaker com fallback padronizado, configuração YAML e teste WireMock de circuito aberto e fallback. Use sempre que um serviço precisar chamar algo fora dele.
---

# Adaptador externo com circuit breaker

Antes de criar: a resposta é indispensável **agora**? Se não, use evento (skill `novo-evento`). Evite cadeias A → B → C.

## 1. Porta (application)

`application/port/out/<Coisa>Port` — interface em termos do domínio (`Optional<AccountSummary> findById(AccountId id)`), sem HTTP nem exceções de tecnologia. DTOs de retorno em `application/dto/`.

## 2. Adaptador (infra)

| Destino | Pasta | Peças |
|---|---|---|
| Outro serviço | `infra/client/<destino>/` | `<Destino>HttpClient` (HTTP Interface `@GetExchange` sobre `RestClient`) + `<Destino>ClientAdapter implements <...>Port` |
| RustFS | `infra/storage/rustfs/` | `RustFsConfig` (AWS SDK v2, `pathStyleAccess(true)`), `RustFs<Coisa>Adapter`, URLs pré-assinadas |
| Claude | `infra/ai/claude/` (só no `assistente-ia-service`) | `ClaudeCategorizerAdapter` via Spring AI `ChatClient`, prompt em `src/main/resources/prompts/*.st` |

Regras do adaptador:

```java
// Nome do circuito = nome do destino (conta-service, rustfs, claude-api).
@CircuitBreaker(name = "conta-service", fallbackMethod = "findByIdFallback")
@Retry(name = "conta-service")
public Optional<AccountSummary> findById(AccountId id) { ... }

// Fallback: mesma assinatura + Throwable no fim. Exceção de negócio é relançada, não mascarada.
private Optional<AccountSummary> findByIdFallback(AccountId id, Throwable cause) {
    if (cause instanceof BusinessException business) throw business;
    throw new ServiceUnavailableException("conta-service unavailable", cause);
}
```

- 404 do destino vira `Optional.empty()` ou uma `BusinessException`, nunca falha do circuito.
- Fallbacks padronizados (não invente outro):
  - `conta-service` → `ServiceUnavailableException` (HTTP 503 + `Retry-After`)
  - `claude-api` → `Category.UNCLASSIFIED` e marcar para reprocessamento
  - `rustfs` → status `PENDING_UPLOAD` / 503 só na operação de arquivo
- Timeout de conexão e de leitura explícitos na configuração do cliente. URL base em `finance.clients.<servico>.url`.
- Nenhuma chamada externa dentro de transação Mongo. Nada de anotação de resiliência em `application` ou `domain`.
- Prompt para o Claude: saída JSON estruturada validada contra a lista fechada de categorias; nunca dados pessoais (nome, número de conta).

## 3. Configuração (`application.yml`)

Copie o bloco `resilience4j` de `docs/arquitetura.md` ("Configuração (YAML)"), que é a referência: `configs.default` com `record-exceptions` e `ignore-exceptions: BusinessException`, e cada instância com `base-config: default`, sobrescrevendo só o que o destino precisa:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      conta-service:
        base-config: default
  retry:
    instances:
      conta-service:
        max-attempts: 3
        wait-duration: 200ms
        enable-exponential-backoff: true
```

Use `timelimiter` quando a chamada pode demorar (obrigatório no `claude-api`, `timeout-duration: 10s`). Se o teste precisar de janela menor, sobrescreva em `application-test.yml`. Exponha `/actuator/circuitbreakers`. Variável nova (URL, chave) → `${VAR}` no YAML + `deploy/.env.example` + `README.md`.

## 4. Testes

- `infra/client/<destino>/<Destino>ClientAdapterIT` com **WireMock** (stubs em `src/test/resources/wiremock/`):
  - sucesso → mapeamento correto;
  - 404 → `Optional.empty()`/exceção de negócio **e circuito continua `CLOSED`**;
  - N respostas 500 → `CircuitBreakerRegistry.circuitBreaker("<destino>").getState()` = `OPEN`;
  - circuito aberto → fallback imediato (sem nova requisição no WireMock: `verify(exactly(n), ...)`).
- RustFS: `*IT` com `GenericContainer` do RustFS (imagem fixa).
- Claude: mock do `ChatModel`, nunca a API real; resposta com categoria inválida → `UNCLASSIFIED`.
- No caso de uso, a porta é mockada (Mockito) como qualquer outra.

## 5. Observabilidade

Circuito novo → avalie painel/alerta em `deploy/grafana/dashboards/circuit-breakers.json` (alerta: circuito aberto > 2 min).
