---
name: novo-evento
description: Cria um evento entre serviços no finance-api do contrato ao consumidor - record versionado em shared/financas-eventos, publicação via Outbox, topologia RabbitMQ (código e definitions.json), listener idempotente com processed_events e DLQ, mais os testes. Use para publicar, consumir ou versionar um evento (TransactionRegistered, BudgetExceeded...).
---

# Novo evento (contrato → outbox → fila → consumidor)

Leia antes `.claude/rules/rabbitmq.md` e o fluxo envolvido em `docs/fluxos.md`.

## 1. Nomes (decida primeiro)

| Item | Padrão | Exemplo |
|---|---|---|
| Evento de domínio | passado, no serviço produtor | `TransactionRegistered` |
| Contrato | `<Evento>V<n>` em `shared/financas-eventos/.../<modulo>/` | `eventos/transacao/TransactionRegisteredV1` |
| `type` no envelope | `<agregado>.<evento>` | `transaction.registered` |
| Routing key | igual ao `type` | `transaction.registered` |
| Fila | `<modulo-consumidor-sem-service>.<evento-kebab>` | `orcamento.transaction-registered` |
| DLQ | fila + `.dlq`, ligada à `finance.dlx` | `orcamento.transaction-registered.dlq` |

## 2. Contrato (`shared/financas-eventos`)

- `record` sem lógica e sem Spring. Valores monetários como `BigDecimal` + código da moeda; datas como `Instant`; IDs como `UUID`.
- Vai dentro do `EventEnvelope` (`eventId`, `type`, `version`, `occurredAt`, `traceparent`, `payload`).
- Só dados necessários aos consumidores; nada de dado pessoal sem necessidade.
- **Mudança incompatível (remover campo, mudar tipo) → crie `V2`**, mantendo a `V1` até os consumidores migrarem. Campo opcional novo pode entrar na versão atual.
- JSON de exemplo em `src/test/resources/events/<type>.v1.json` e teste de serialização contra ele.

## 3. Produtor (serviço dono do agregado)

- O domínio registra o evento; o caso de uso chama `EventPublisherPort.publish(...)`.
- `infra/messaging/rabbit/outbox/OutboxEventPublisher` grava em `outbox` **na mesma transação Mongo** do agregado. Nunca publique direto no RabbitMQ a partir do caso de uso.
- `OutboxRelay` (`@Scheduled`, reserva atômica com `findAndModify` para várias instâncias) publica com publisher confirms e só marca como enviado após o confirm. Propaga o `traceparent` no header.
- Changeset Mongock: índice de busca da outbox pendente + TTL para enviados.
- Métrica Micrometer quando relevante (`finance.transactions.registered`).

## 4. Topologia (dois lugares, sempre iguais)

- `infra/messaging/rabbit/RabbitTopologyConfig` do consumidor: fila `quorum`, durável, `x-dead-letter-exchange: finance.dlx`, binding em `finance.events` pela routing key; DLQ ligada à `finance.dlx`.
- `deploy/rabbitmq/definitions.json`: as mesmas filas, DLQs e bindings (as exchanges `finance.events` e `finance.dlx` já existem). Valide com `docker compose ... up -d` e confira no painel `http://localhost:15672` (o serviço `rabbitmq-definitions` deve terminar `Exited (0)`).

## 5. Consumidor

`infra/messaging/rabbit/listener/<Evento>Listener`:

1. desserializa pelo `type`/`version` do envelope (ignora campos desconhecidos);
2. versão desconhecida ou JSON inválido → `AmqpRejectAndDontRequeueException` (direto para a DLQ);
3. idempotência: `eventId` em `processed_events` (índice **único**, TTL ~30 dias) gravado na mesma transação do efeito; duplicado → ack sem efeito;
4. chama **um caso de uso** (nenhuma regra no listener); ack só após sucesso.

Config: `prefetch: 10`, retry com backoff exponencial, máximo 5 tentativas, depois DLQ. Não assuma ordem de entrega.

## 6. Testes

- Contrato: serialização ↔ JSON de exemplo.
- Produtor: `*ServiceTest` verifica `publish(...)`; `OutboxRelayIT` (Testcontainers Mongo + RabbitMQ, Awaitility, nunca `Thread.sleep`) confirma que a mensagem chega e a outbox fica enviada.
- Consumidor `*ListenerIT`: mesma mensagem 2× → um único efeito; mensagem inválida → DLQ.

## 7. Docs

Atualize `docs/arquitetura.md` (tabela de eventos/filas) e `docs/fluxos.md`. Fila importante → avaliar painel/alerta em `deploy/grafana/dashboards/rabbitmq.json` (alerta: DLQ > 0).
