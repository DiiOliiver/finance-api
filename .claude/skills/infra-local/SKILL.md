---
name: infra-local
description: Adiciona ou altera um container do ambiente local do finance-api (deploy/docker-compose.yml - MongoDB, RabbitMQ, RustFS, OTel Collector, Jaeger, Prometheus, Grafana, Mailpit), com healthcheck, volumes, .env.example, docs e o roteiro de teste manual que vai no PR. Use para tarefas da Etapa 1 e qualquer mudança em deploy/.
---

# Ambiente local (`deploy/`)

Regras completas em `.claude/rules/docker.md`. Exemplo de referência: PR #7 (E1·T1, Mongo + RabbitMQ).

## 1. Padrões do compose

- Projeto `finance-api`, rede única `finance-net`, volume nomeado por serviço (`<servico>-data`).
- Imagem com versão fixa (`mongo:8.0`, `rabbitmq:4.1-management`, `curlimages/curl:8.11.1`); nunca `latest`. Mudou a versão → atualize também o `ContainersConfig` dos testes.
- Portas só em `127.0.0.1` (`127.0.0.1:27017:27017`).
- Todo serviço de longa duração tem `healthcheck`; dependências com `depends_on: condition: service_healthy`.
- `hostname` fixo quando o serviço guarda identidade do nó no volume (RabbitMQ).
- Credenciais só por `${VAR}` vindas do `deploy/.env`. Nada de segredo em YAML, JSON ou script versionado — por isso o `definitions.json` do RabbitMQ é importado por um container auxiliar via API, e não na subida.
- Tarefas de inicialização (criar bucket, importar definições) como serviço de execução única que termina `Exited (0)`.
- Arquivos de config em `deploy/<servico>/` (ex.: `deploy/mongo/init-replica-set.js`, `deploy/rustfs/create-buckets.sh`).

## 2. Variáveis

- Toda variável nova entra em `deploy/.env.example` com valor de exemplo local e em `README.md`.
- O `.env` real nunca é editado pelo Claude (o hook `protect-env.sh` bloqueia) nem commitado. Para testar, o usuário copia: `cp deploy/.env.example deploy/.env`.
- `deploy/.env.example` e scripts `.sh` com LF (`.gitattributes`): um CRLF deixa `\r` no fim das senhas.

## 3. Testar de verdade antes do PR

```bash
docker info --format '{{.ServerVersion}}'    # engine no ar? senão, inicie o Docker Desktop e espere com Monitor
docker compose -f deploy/docker-compose.yml --env-file deploy/.env config -q
docker compose -f deploy/docker-compose.yml --env-file deploy/.env up -d
deploy/scripts/smoke-test.sh --persistence   # espera os healthchecks e testa tudo, uma linha OK/FAIL por item
```

- **O teste é o `deploy/scripts/smoke-test.sh`.** Ele já cobre: containers `healthy` sem reinícios e tarefas únicas `Exited (0)`; painéis respondendo; replica set `rs0` primário e transação multi-documento no Mongo; exchanges do RabbitMQ; bucket e upload no RustFS; SMTP → painel no Mailpit; e, com `--persistence`, `down` + `up` mantendo os dados. Os dados de teste são apagados no fim.
- **Serviço novo → nova verificação no script**, no mesmo padrão (`check "<nome>" <comando>`, uma operação real e não só a porta). Confira também que ele falha: rode uma vez com um valor errado (ex.: `--env-file` extra com um bucket inexistente) e veja o `FAIL`.
- **Variável nova que o `deploy/.env` do usuário ainda não tem:** não edite o `.env`. Gere um arquivo extra no scratchpad com as linhas novas do `.env.example` e passe os dois, no compose e no script: `--env-file deploy/.env --env-file <scratchpad>/extra.env`. Sem isso até `ps` e `down` falham por `${VAR:?}` ausente. No fim, avise o usuário para copiar as linhas.
- **Saídas curtas:** investigue com `logs --tail 30 <servico>` e `ps -a --format 'table {{.Service}}\t{{.Status}}'`, nunca logs inteiros. `config` sem `-q` só para conferir um trecho específico.
- **Não use `up --wait`**: o Compose trata o container de tarefa única encerrado como falha e retorna erro mesmo com tudo saudável.
- Desligar: `down` (mantém volumes) ou `down -v` (apaga).

No checklist do PR, cole a saída do smoke test e as versões (`docker version`, `docker compose version`), já que não há `./mvnw verify` cobrindo o compose.

## 4. Docs no mesmo PR

- `README.md`: como subir, URLs dos painéis, URIs de conexão (da IDE e de dentro da rede Docker) e avisos.
- `docs/estrutura-de-pastas.md`, seção 5: árvore do `deploy/` atualizada.
- `docs/etapas.md`: marque os itens da Etapa 1 concluídos.

No PR (skill `abrir-pr`), os itens de ArchUnit, circuit breaker e Outbox ficam `[ ]` com "Não se aplica: só infraestrutura local."
