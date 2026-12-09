---
name: executar-tarefa
description: Executa de ponta a ponta a próxima tarefa pendente do quadro do Notion no finance-api - escolhe o card, move para "Em andamento", lê a tarefa, cria a branch, desenvolve, revisa contra o card, commita, faz push e abre o PR. Use só quando o usuário chamar /executar-tarefa.
argument-hint: "[E<n> T<n>] (opcional: força uma tarefa específica)"
disable-model-invocation: true
---

# Executar a próxima tarefa do quadro

Orquestra o ciclo inteiro de uma tarefa. Cada etapa reaproveita as skills do projeto (`iniciar-tarefa`, `novo-caso-de-uso`, `adaptador-externo`, `novo-evento`, `infra-local`, `abrir-pr`): leia a skill quando chegar na etapa dela e siga o que ela diz. Este roteiro só define a ordem, o que vem do Notion e os pontos de parada.

Argumento recebido: `$ARGUMENTS` (vazio = pegar a próxima pendente).

## Quadro no Notion

| Item | Valor |
|---|---|
| Banco | **Tarefas** (Gerenciador de finanças / Tarefas) |
| Data source | `collection://400e5cdf-651f-8028-b28a-000bd974e480` |
| `Status` (status) | `Backlog` → `Pendentes` → `Em andamento` → `Concluídas` |
| `Tipo de tarefa` (select) | `Tarefa`, `Bug`, `Melhoria`, `Pesquisa`, `História` (a História é a etapa, ex.: "ETAPA 1 · Ambiente local") |
| `Nome` (title) | `E<etapa> · T<tarefa> · <título>` |
| Outros | `Descrição`, `Prioridade`, `Nível de esforço`, `História` (relação com a etapa) |

Ferramentas: `notion-query-data-sources` (modo `rows`), `notion-fetch`, `notion-update-page` (`update_properties`). Se o Notion não estiver conectado, pare e peça ao usuário o código ou o link da tarefa.

## Pontos de parada

Pare e pergunte ao usuário, sem seguir adiante, quando:
- a árvore do Git não estiver limpa ou já houver uma tarefa `Em andamento` com branch ou PR aberto (ver etapa 1);
- o card for ambíguo, contradizer `docs/etapas.md` ou exigir uma decisão de arquitetura que os `docs/` não cobrem;
- os testes falharem e a causa não estiver no código desta tarefa (ambiente, Docker, outra tarefa);
- a revisão da etapa 6 apontar escopo faltando que não dá para fazer sem decisão do usuário.

Fora disso, siga até o PR sem pedir confirmação: chamar `/executar-tarefa` já autoriza mover o card, commitar na branch da tarefa, fazer o push e abrir o PR.

## 1. Escolher a tarefa pendente

1. Confira o estado: `git status` (precisa estar limpo) e `gh pr list --state open`.
2. Consulte o quadro com `Status` em `Pendentes` ou `Em andamento`, e `Tipo de tarefa` diferente de `História`, pedindo só `url`, `Nome`, `Status`, `Tipo de tarefa` e `Prioridade`. Uma consulta à data source, sem `notion-search` nem `notion-fetch` no banco.
3. Se houver tarefa `Em andamento`:
   - com PR aberto ou branch com trabalho não mergeado: pare e avise (não comece duas tarefas ao mesmo tempo);
   - com PR já mergeado na `develop` (`gh pr list --state merged --search "E<n> · T<n>"`): avise o usuário que o card ficou para trás e pergunte se deve movê-lo para `Concluídas` antes de seguir.
4. Escolha a tarefa:
   - com argumento (`E2 T1`, `e2-t1`, link do Notion): essa tarefa, desde que esteja em `Pendentes` ou `Backlog`;
   - sem argumento: entre as `Pendentes`, a de **menor código** (etapa, depois tarefa: `E1 · T2` antes de `E1 · T3` antes de `E2 · T1`), já que as tarefas seguem a ordem de `docs/etapas.md`. A `Prioridade` só desempata quando os códigos não definem a ordem (ex.: `Bug` sem código).
   - nenhuma pendente: informe e encerre.
5. Diga ao usuário em uma linha qual tarefa foi escolhida e por quê.

## 2. Mover para "Em andamento"

- `notion-update-page` com `command: update_properties` e `properties: {"Status": "Em andamento"}` no card.
- Se a `História` (etapa) do card estiver em `Pendentes` ou `Backlog`, mova-a também para `Em andamento`.

## 3. Ler a tarefa

- `notion-fetch` no card: título, `Descrição`, corpo da página (checklists, critérios, links) e a página da etapa relacionada. Confira `truncated`; se veio cortado, busque o restante.
- Leia a seção da etapa em `docs/etapas.md`: os itens `- [ ]` que esta tarefa cobre e o "**Pronto quando:**".
- Monte a **lista de critérios de aceite** (o que o card pede + o que a etapa exige desta tarefa). Ela guia o desenvolvimento e é a base da revisão da etapa 6. Registre-a no task list da sessão.

## 4. Criar a branch

Siga a skill `iniciar-tarefa` (seções 2, 3 e 4): `develop` atualizada, branch `<tipo>/e<n>-t<n>-<descricao-em-ingles>`, leitura dos docs e rules que a tarefa toca e o plano. Se já existe branch desta tarefa, continue nela.

## 5. Desenvolver

- Execute o plano usando a skill específica de cada parte:

  | A tarefa envolve | Skill |
  |---|---|
  | Entidade, caso de uso, endpoint, repositório Mongo | `novo-caso-de-uso` |
  | Chamada a outro serviço, RustFS ou Claude | `adaptador-externo` |
  | Evento entre serviços | `novo-evento` |
  | `deploy/`, containers, `.env.example` | `infra-local` |

- Respeite o `CLAUDE.md`: camadas, código em inglês e comentários em português, testes em cada camada, nada de segredo versionado.
- Valide durante o caminho: `./mvnw -pl <servico> test` sempre que houver Java; `./mvnw -pl <servico> verify` se tocou `infra` (exige Docker). Se o Docker não estiver de pé, suba com o comando do `CLAUDE.md` ou registre que não foi possível.
- Atualize `docs/`, `README.md` e marque `- [x]` em `docs/etapas.md` no que a tarefa concluiu.
- Faça commits pequenos ao fim de cada parte coesa (formato e hooks na skill `abrir-pr`, seção 2).

## 6. Revisar contra a tarefa

Antes do push, revise o que foi feito em três frentes e corrija o que aparecer:

1. **Aderência ao card:** para cada critério da lista da etapa 3, aponte a evidência (arquivo, teste ou comando com o resultado). Critério sem evidência = falta implementar ou falta testar. Também procure o contrário: algo entregue que o card não pede (escopo de outra tarefa) — remova ou justifique em "Observações para revisão".
2. **Regras do projeto:** checklist "Antes de concluir uma tarefa" do `CLAUDE.md` e a seção 1 da skill `abrir-pr` (nomes em português, segredos, docs, line endings, YAML).
3. **Bugs:** rode a skill `code-review` no nível `medium` sobre o diff da branch (`git diff develop...HEAD`). Corrija os achados confirmados; descarte com motivo os que não procedem.

Depois das correções, rode de novo os testes da etapa 5. Guarde o resultado da revisão: ele alimenta o checklist e as "Observações para revisão" do PR.

## 7 e 8. Commit, push e PR

Siga a skill `abrir-pr` (seções 1 a 4): commit final, `git push -u origin <branch>`, `gh pr create --base develop` com título `<tipo>: <descrição> (E<n> · T<n>)` e corpo do template, com o link do card do Notion em "Tarefa" e o checklist marcado só com o que foi verificado. Acompanhe o CI até os dois checks ficarem verdes; se falhar, leia o log antes de mexer.

O card continua em `Em andamento` até o merge; ele vai para `Concluídas` depois que o PR for mergeado.

## Relatório final

Encerre com: tarefa (código e link do card), branch, link do PR, estado do CI, o que a revisão encontrou e corrigiu, e o que ficou pendente ou não pôde ser verificado.
