---
name: abrir-pr
description: Confere a entrega, faz o commit e abre o pull request para a develop no padrão do finance-api (título Conventional Commits com o código da tarefa, corpo do template com checklist honesto) e acompanha o CI. Use quando o usuário pedir para commitar, abrir PR, subir a branch ou finalizar/entregar uma tarefa.
---

# Abrir o pull request

## 1. Conferir antes do commit

Rode e anote o resultado real (ele vai para o checklist):

```bash
git diff develop...HEAD --stat; git status
./mvnw -pl <servicos-alterados> test          # sempre que houver Java
./mvnw -pl <servicos-alterados> verify        # se tocou infra (exige Docker)
./mvnw verify                                 # se tocou pom.xml raiz ou shared/
```

- **Nomes em português no código:** procure termos do glossário de `.claude/rules/idioma-codigo.md` nos arquivos alterados (`Transacao`, `Conta`, `Orcamento`, `NegocioException`, `eventos_processados`...). Os únicos permitidos são módulos, pacotes base e `*ServiceApplication`.
- **Segredos:** nada de senha, token ou chave fora do `.env`; o `.env` nunca entra no commit. Variável nova → `deploy/.env.example` + `README.md`.
- **Docs:** mudou pasta, fluxo, comando ou decisão → arquivo de `docs/` ou `README.md` correspondente no mesmo PR. Itens concluídos da etapa → marque `- [x]` em `docs/etapas.md`.
- **Arquivos de texto novos:** `.sh`, `mvnw` e arquivos lidos por containers (ex.: `.env.example`) precisam de LF; confira se o `.gitattributes` cobre. Script novo precisa do bit executável no Git (`git update-index --chmod=+x <arquivo>`).
- **YAML:** valor com `: ` no meio (ex.: nome de job do GitHub Actions) vai entre aspas, senão o arquivo fica inválido.

## 2. Commit

- Formato `<tipo>: <descrição em inglês, minúscula, imperativo>`: `feat: add account domain`, `chore: add docker compose with MongoDB replica set and RabbitMQ`.
- Commits pequenos e coesos; um ajuste de formatação ou de line ending pode ser commit separado (`chore: keep deploy/.env.example with LF line endings`).
- O hook `test-before-commit.sh` roda `./mvnw test` nos módulos alterados; se ele bloquear, corrija o teste, nunca desative.
- Mensagem com corpo: use heredoc com `git commit -F - <<'EOF'` (o hook valida a primeira linha). Termine com a linha de co-autoria indicada pela sessão.

## 3. Push e PR

```bash
git push -u origin <branch>
gh pr create --base develop --title "<tipo>: <descrição> (E<n> · T<n>)" --body-file <arquivo-no-scratchpad>
```

- **Base sempre `develop`.**
- **Título:** mesmo formato do commit + código da tarefa entre parênteses com ` · `: `chore: add minimal CI with GitHub Actions (E0 · T5)`. O tipo do título é o de commit (`fix`, não `bugfix`).
- **Corpo:** siga `.github/pull_request_template.md`, em português, no estilo abaixo.

### Estilo do corpo (como nos PRs anteriores)

**## Tarefa** — `[E1 · T1 · Título do card](link do Notion)`. Correção: acrescente `(correção do PR #5)`.

**## O que mudou** — tópicos começando pelo arquivo ou grupo em negrito, dizendo o que e **por quê**:
- `- **\`deploy/docker-compose.yml\`** (...): ...`
- decisões não óbvias ganham um parágrafo `**Por quê ...:**` com a alternativa descartada;
- o último tópico é `**Docs:**`, listando o que foi atualizado.

**## Como testar** — comandos copiáveis a partir da raiz e o resultado esperado de cada um (`BUILD SUCCESS`, `healthy`, `Exited (0)`, check verde...). Se o comando difere entre bash e PowerShell, use uma tabela `| Terminal | Comando |` com as duas versões.

**## Checklist** — marque `[x]` **só o que foi verificado de fato**. Item que não se aplica fica `[ ]` com o motivo; item verificado diz como:
```markdown
- [ ] Camadas respeitadas (ArchUnit passando). Não se aplica: só infraestrutura local.
- [x] Testes escritos e `./mvnw -pl conta-service verify` passando: 14 testes, cobertura de 92% em domain.
```
Se não houve teste automatizado, descreva o teste manual feito (versões, comandos, o que foi observado).

**## Observações para revisão** — o que o revisor precisa saber: pendências que ficam para outra tarefa (com o código), configurações que só o dono do repositório faz no GitHub, limitações conhecidas e comportamentos estranhos já investigados.

Feche o corpo com a linha de atribuição indicada pela sessão.

## 4. CI

O PR roda dois checks: `Build e testes (./mvnw verify)` e `Título no padrão <tipo>: <descrição>`. Só considere pronto com os dois verdes. Se falhar, leia o log do job (`gh run view <id> --log-failed`) antes de mexer; se o próprio workflow não carregar ("workflow file issue"), o problema é o YAML.

Depois do merge, o fluxo volta para a `develop` (skill `iniciar-tarefa`).
