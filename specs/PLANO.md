# Plano de ação — próximos passos do estudante

## Overview

Este plano organiza, em ordem, o que fazer a seguir nas três trilhas de
`specs/` (ver `specs/README.md`). Você escreve o código; o agente `guanabara`
só ensina e revisa. O ritmo é de aprendizado, não de velocidade.

## Quick Start

1. Pergunte ao `sdd-supervisor`: "Qual é a próxima etapa?"
2. Peça ao `guanabara`: "Me explique a T1-01".
3. Faça sozinho e peça revisão ao `guanabara`.

## Visão geral do fluxo

```
 [Preparação] --> [Trilha 1] --> [Trilha 2] --> [Trilha 3 fase B] --> [Revisão]
   Passo 0         Passo 1        Passo 3          Passo 4            final
                      |
                      +--- intercalada: [Trilha 3 fase A] (Passo 2)
                           T3-01..T3-10 na baseline Java 25, como "descanso"
                           entre issues da T1 (recursos introduzidos no Java 21)
```

Legenda: `-->` sequência obrigatória; `---` intercalação opcional.

## Ciclo por issue

Repita para cada issue (T1-xx, T2-xx, T3-xx):

1. [ ] **`sdd-supervisor`**: confirme que a issue é a próxima etapa.
2. [ ] **`guanabara` (entender)**: peça "me explique a T?-??" e leia a issue.
3. [ ] **`carla-qa` (prever testes)**: peça os cenários antes de codar.
4. [ ] **Você implementa**: uma issue = um PR pequeno.
5. [ ] **Revisão**: peça ao `guanabara` (e à `carla-qa`) para revisar.
6. [ ] **Fechar**: rode `.\mvnw.cmd clean verify` e registre o aprendizado
   no PR (modelo abaixo).

### Regra de ouro

Só peça "implemente" ao `guanabara` depois de **tentar e travar**, e apenas
para **uma task pequena**. Antes disso, peça dicas, não a solução.

## Passo 0 — Preparação

1. [x] ~~Mergear o PR #22 (índice de SKU)~~ (PR #22 já fechado).
2. [ ] Fazer a issue #9 (baseline de performance da listagem no PostgreSQL).
3. [ ] Rotular #10, #11, #12, #13, #14, #15, #18 e #20 como `adiado`.
4. [ ] Comentar em #16, #17 e #19 apontando para as issues T3 equivalentes:

   | Issue | Aponta para |
   |-------|-------------|
   | #16 Outbox | T3-14 |
   | #17 RabbitMQ | T3-15 |
   | #19 Resiliência | T3-12 |

**Critério de pronto**: #9 fechada com números anotados,
rótulos aplicados, três comentários feitos, `.\mvnw.cmd clean verify` verde.

## Passo 1 — Trilha 1 (Hexagonal + ArchUnit, 20 issues)

| Bloco | Issues | Tema |
|-------|--------|------|
| A | T1-01 a T1-06 | ADR, ArchUnit, regras-alvo, freeze, CI, `entity` -> `domain` |
| B | T1-07 a T1-13 | Brand como fatia vertical (ports, application, JPA, web) |
| C | T1-14 a T1-20 | Category, Customer, Product/SKU, User, `config`, freeze zero, docs |

Verificação em cada bloco:

1. [ ] `.\mvnw.cmd clean verify` verde.
2. [ ] Testes de arquitetura (ArchUnit) passam, sem freeze.
3. [ ] Sem mudança de comportamento (testes de Brand/features intactos).

**Critério de pronto**: T1-20 concluída, freeze zerado (T1-19), regras
estritas ativas no CI (T1-05) e retrospectiva escrita.

## Passo 2 — Trilha 3, fase A (experimentos)

Issues T3-01 a T3-10 (laboratório, threads, race condition, executors,
`CompletableFuture`, virtual threads, `@Async`, check-then-act). Os experimentos
rodam na baseline Java 25 / Spring Boot 3.5.6; virtual threads e as APIs
estudadas que foram introduzidas no Java 21 usam esse release como referência.
Não dependem da refatoração: use entre
issues da Trilha 1 como descanso.

**Critério de pronto**: relatório de cada experimento (modelo da T3-01)
com números medidos e conclusão em suas palavras.

## Passo 3 — Trilha 2 (MongoDB como segundo adapter)

Bloqueios da Trilha 1 sobre a Trilha 2 (conforme `specs/README.md`):

| Issue T2 | Bloqueada por (T1) |
|----------|--------------------|
| T2-05 a T2-09 (Brand) | T1-09, T1-11, T1-12 |
| T2-05 (auditoria/usuário) | T1-10 |
| T2-10 (Category) | T1-14 |
| T2-11, T2-12 (Product/SKU) | T1-16 |
| T2-13 (CI/relatório final) | T1-05 |

Sequência: T2-01..T2-04 (infra) -> T2-05..T2-09 (Brand) -> T2-10..T2-13.

**Critério de pronto**: `app.persistence.provider` troca JPA/Mongo sem alterar
o domínio; testes de contrato passam nos dois adapters; CI verde.

## Passo 4 — Trilha 3, fase B (#16, #17, #19 e Service Bus Queue)

Issues T3-11 a T3-19: timeouts, Resilience4j (T3-12, #19), idempotência,
Outbox (T3-14, #16), RabbitMQ (T3-15, #17), consumer idempotente (T3-16),
correlation id (T3-17), Azure Service Bus Queue (T3-19) e retrospectiva
(T3-18, atividade final após o novo laboratório).

Sequência: T3-11 -> T3-13 -> T3-14 -> T3-15 -> T3-12 -> T3-16 -> T3-17 ->
T3-19 -> T3-18. T3-12 também depende de T3-11 e T3-13; T3-16 depende de
T3-15 e T3-12. Preserve RabbitMQ como laboratório próprio: T3-19 reutiliza o
contrato/evento e, se apropriado, a arquitetura de portas/adapters e o consumer,
mas compara as semânticas distintas dos brokers. Kafka fica fora do escopo de
implementação desta T3; para esta comparação contextual, Service Bus cobre
ponto a ponto e Kafka representa pub/sub/eventos, sem generalizar a diretriz.

Execute T3-19 somente em emulador/local validado ou namespace não produtivo,
com credenciais externas; nunca use recursos de produção nem versiona segredos.
Se a compatibilidade do emulador não estiver validada no repositório, registre
a escolha entre validar um emulador ou usar namespace não produtivo como
premissa/decisão de implementação da issue.

**Critério de pronto**: Outbox publica no RabbitMQ sem perda nem duplicidade
visível; T3-19 comprova, por teste observável e isolado, envio/correlação,
`complete`/`abandon`/`dead-letter`, max delivery/DLQ, reentrega/idempotência e
a distinção entre retry do SDK e retry de processamento; falhas simuladas
tratadas; T3-18 escrita por último.

## Critério para avançar de fase

Avance somente se:

1. [ ] Todas as issues da fase fechadas, com `.\mvnw.cmd clean verify` verde.
2. [ ] Registro de aprendizado preenchido em cada PR.
3. [ ] Você consegue explicar a fase sem consultar o código.
4. [ ] Revisão final do `guanabara` e da `carla-qa` sem pendências.

## Registro de aprendizado (cole no PR)

```
## Registro de aprendizado
- Issue: T?-??
- O que aprendi:
- O que errei:
- O que ainda não entendi:
```

## Troubleshooting

| Sintoma | Causa provável | O que fazer |
|---------|----------------|-------------|
| `verify` falha no ArchUnit | Violação de dependência | Corrija a dependência; não há freeze nem exceção |
| Conflito no PR da T1 | Branch desatualizada em relação à main | Atualize a branch com a main (git fetch && git merge origin/main) |
| T2 bloqueada | Issue T1 exigida pendente | Consulte a tabela de bloqueios |
| Testcontainers não sobe | Docker parado | Inicie o Docker e rode de novo |
| Travou numa task | Conceito não entendido | Peça dica ao `guanabara`; só depois "implemente" |
| Não sabe a próxima etapa | Perdeu o fio | Pergunte ao `sdd-supervisor` |
