---
name: iniciar-tarefa
description: Começa uma tarefa do quadro (código E<n>·T<n>) no finance-api - atualiza a develop, cria a branch no padrão, lê a etapa e os docs certos e monta o plano. Use quando o usuário pedir para começar, pegar ou implementar uma tarefa como "E2 T1", "e2-t1" ou um link do Notion de tarefa.
---

# Iniciar uma tarefa

Toda tarefa segue **develop → branch → pull request → develop**. Esta skill cobre o começo: branch certa, contexto lido e plano antes de qualquer código.

## 1. Identificar a tarefa

- Código no formato `E<etapa> · T<tarefa>` (ex.: `E2 · T1`). Na branch vira `e2-t1`.
- Se o usuário deu só o código, ache o card no Notion para ter o título e o link (o link vai na seção "Tarefa" do PR). Não use `notion-search`: consulte direto o quadro com `notion-query-data-sources` na data source `collection://400e5cdf-651f-8028-b28a-000bd974e480`, filtrando `Nome` pelo prefixo `E<n> · T<n>` e pedindo só `url`, `Nome` e `Status` (colunas e status na skill `executar-tarefa`, seção "Quadro no Notion"). Depois, um único `notion-fetch` no card. Sem Notion, peça o link ou deixe marcado para preencher no PR.
- Leia só a seção da etapa em `docs/etapas.md` (ache a linha com Grep e leia com `offset`/`limit`): os itens `- [ ]` dizem o escopo e o "**Pronto quando:**" diz o critério de aceite.
- Correção de algo já mergeado usa o **mesmo código da tarefa original** (ex.: o PR #6 corrigiu o #5, ambos `E0 · T5`).

## 2. Criar a branch

```bash
git status            # árvore limpa? senão, pergunte o que fazer com as mudanças
git switch develop
git pull --ff-only
git switch -c <tipo>/e<n>-t<n>-<descricao-em-ingles>
```

| Trabalho | Tipo da branch | Tipo dos commits |
|---|---|---|
| Código de negócio novo | `feature` | `feat` |
| Infra local, build, CI, configuração, setup | `chore` | `chore` |
| Correção | `bugfix` (ou `hotfix` em produção) | `fix` |
| Reorganização sem mudar comportamento | `refactor` | `refactor` |
| Só documentação | `chore` | `docs` |

- Descrição em **inglês**, kebab-case minúsculo, curta: `feature/e2-t1-account-domain`, `chore/e1-t1-compose-mongo-rabbitmq`.
- O hook `conventional-commits.sh` bloqueia nomes fora do padrão; o `protect-branches.sh` bloqueia commit em `main`, `develop` e `homol`.
- Se já existe uma branch da mesma tarefa (local ou `origin/`), continue nela em vez de criar outra.

## 3. Ler o contexto certo

Antes de planejar, leia só o que a tarefa toca:

| A tarefa envolve | Leia |
|---|---|
| Qualquer código Java | `docs/estrutura-de-pastas.md` (seções 3, 4, 6 e 7) e `.claude/rules/java-estilo.md` |
| Um fluxo de negócio | o fluxo correspondente em `docs/fluxos.md` |
| Decisão técnica nova | `docs/arquitetura.md` |
| Endpoint REST | `.claude/rules/api-rest.md` |
| Mongo / RabbitMQ / Spring / testes | a rule de mesmo nome em `.claude/rules/` |
| `deploy/` ou Dockerfile | `.claude/rules/docker.md` e a skill `infra-local` |

Confira também o que as tarefas anteriores deixaram anotado como pendente nos PRs, lendo só a seção "Observações para revisão" e não o PR inteiro:

```bash
gh pr list --state merged --limit 5 --json number,title -q '.[] | "\(.number) \(.title)"'
gh pr view <n> --json body -q .body | sed -n '/## Observações para revisão/,$p'
```

Em docs longos (`README.md`, `docs/*.md`), localize o trecho com Grep e leia só ele com `offset`/`limit`. Depois que o usuário aprovar o plano, sugira um `/compact` antes de implementar: a leitura de contexto não precisa ficar na conversa.

## 4. Montar o plano

- Liste os itens da etapa que esta tarefa cobre e o que fica para outra (cite o código, ex.: "filas e DLQs ficam na E4·T2").
- Para código, siga a ordem **domain → application → infra**, cada camada com seu teste (skill `novo-caso-de-uso`).
- Chamada externa nova → skill `adaptador-externo`. Evento novo → skill `novo-evento`.
- Inclua no plano a atualização de `docs/`, `README.md` e dos checkboxes de `docs/etapas.md` que a tarefa concluir.
- Termine com a validação (`./mvnw -pl <servico> test`, e `verify` se tocou `infra`) e a abertura do PR (skill `abrir-pr`).
