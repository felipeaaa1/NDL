# Trilhas de estudo — NDL-Commerce

Três trilhas para **aprender fazendo**. Você escreve o código; o mentor
(`guanabara`) só orienta e revisa. Cada trilha tem `spec.md` (o quê e por quê)
e `issues.md` (issues pequenas, ordenadas, prontas para virar issues do GitHub).

| Trilha | Pasta | Issues | Tema |
|--------|-------|--------|------|
| 1 | `specs/hexagonal-archunit/` | 20 | Hexagonal + ArchUnit (migração concluída) |
| 2 | `specs/mongodb-saida/` | 13 | Segundo adapter de saída (MongoDB) |
| 3 | `specs/microservico-threads/` | 19 | Concorrência, resiliência e mensageria |

> Estes arquivos são documentos de planejamento. Nada aqui altera `src/` ou
> `pom.xml`: quem implementa é você, uma issue por vez.

## Ordem sugerida

1. **Pré-requisitos soltos**: fechar a issue #9 (baseline de
   performance no PostgreSQL, útil para comparar com o Mongo depois).
2. **Trilha 1** (inteira). É a base: sem portas limpas não há "segundo adapter".
3. **Trilha 3, fase A** (experimentos T3-01 a T3-10) pode ser intercalada com a
   trilha 1 como "descanso": não depende de refatoração; execute os
   experimentos na baseline Java 25 do projeto (as APIs de concorrência
   estudadas incluem recursos introduzidos no Java 21).
4. **Trilha 2** (após as issues bloqueantes da trilha 1, abaixo).
5. **Trilha 3, fase B** (T3-11 a T3-19: resiliência, Outbox, RabbitMQ e
   Azure Service Bus Queue), que reaproveita as issues #16, #17 e #19. T3-18
   é a retrospectiva final, depois do laboratório T3-19.

## Mapa de dependências

```
 #9 (baseline Postgres)
        |
        v
 +--------------------------+
 | T1 Hexagonal + ArchUnit  |  T1-01..T1-06  (ArchUnit + CI + freeze)
 |                          |  T1-07..T1-13  (Brand fatia vertical)
 |                          |  T1-14..T1-20  (demais features, regras finais)
 +-----------+--------------+
             |                         +-----------------------------+
             |  bloqueia               | T3 fase A (T3-01..T3-10)    |
             |  T1-09, T1-11,          | experimentos, sem bloqueio  |
             |  T1-12, T1-13           +--------------+--------------+
             v                                        |
 +--------------------------+                         |
 | T2 MongoDB (saída)       |                         |
 |  T2-01..T2-04 infra      |                         |
 |  T2-05..T2-09 Brand      |                         |
 |  T2-10..T2-13 resto      |                         |
 +-----------+--------------+                         |
             |                                        v
             |                   +-----------------------------+
             +------------------>| T3 fase B (T3-11..T3-19)    |
               T2 opcional       | resiliência, #16, #17, #19, |
                                 | RabbitMQ + Service Bus Queue|
                                 +-----------------------------+
```

Bloqueios detalhados da trilha 1 sobre a trilha 2:

| Issue T2 | Bloqueada por (T1) |
|----------|--------------------|
| T2-05 a T2-09 (Brand) | T1-09 (ports/DTOs), T1-11 (adapter JPA), T1-12 (wiring) |
| T2-05 (auditoria/usuário) | T1-10 (porta `CurrentUserProvider`) |
| T2-10 (Category) | T1-14 |
| T2-11, T2-12 (Product/SKU) | T1-16 |
| T2-13 (CI/relatório final) | T1-05 (ArchUnit no CI) |

Na fase B da T3, a sequência é T3-11 -> T3-13 -> T3-14 -> T3-15 -> T3-12 ->
T3-16 -> T3-17 -> T3-19 -> T3-18. T3-19 depende do laboratório RabbitMQ
T3-15, do contrato/consumer T3-16 e da correlação T3-17; T3-18 é a
retrospectiva final e depende de T3-19. T3-12 também depende de T3-11 e T3-13;
T3-16 depende de T3-15 e T3-12.

**Critério final da T3**: concluir as 19 etapas, com os experimentos medidos,
RabbitMQ preservado como laboratório próprio e teste isolado de Service Bus
Queue observando envio/correlação, `complete`/`abandon`/`dead-letter`, max
delivery/DLQ, reentrega/idempotência e a diferença entre retry de transporte e
de processamento; fechar com a retrospectiva T3-18.

## Relação com as issues abertas (#8 a #20) e PR #22 (fechado)

| Item | Situação | Decisão |
|------|----------|---------|
| #8 CORS | Independente | Fazer quando quiser; não bloqueia nada |
| #9 Medir/otimizar listagem Postgres | Útil | Fazer **antes** da trilha 2 (baseline) |
| PR #22 índice de SKU (migration) | Fechado | Nada a fazer |
| #10, #11, #12, #13, #14, #15 | Elasticsearch | **Adiar** (conflita com foco em Mongo) |
| #18 consumir eventos e sincronizar ES | Elasticsearch | **Adiar**; ver T3-16 (consumer genérico) |
| #20 recovery/versionamento do índice ES | Elasticsearch | **Adiar** |
| #16 Transactional Outbox | Reaproveitar | Vira o laboratório T3-14 (não duplicar) |
| #17 RabbitMQ + eventos da Outbox | Reaproveitar | Vira o laboratório RabbitMQ T3-15; T3-19 adiciona Service Bus sem substituí-lo |
| #19 Resiliência da sincronização | Reaproveitar | Reescopar: T3-12 (aplicar no consumer/HTTP) |

Sugestão: ao criar as issues das trilhas, adicione um comentário em #16, #17 e
#19 apontando para as issues T3 correspondentes, e rotule #10-#15, #18, #20
como `adiado`. Não é preciso fechá-las.

Se um dia retomar a busca: Elasticsearch seria **mais um adapter de saída**
(porta `ProductSearchGateway`), exatamente o exercício das trilhas 1 e 2.

## Convenções

- Pacotes: `com.ndlcommerce.{domain,application,adapters,config}` (alvo da T1).
- Código em inglês; documentação e commits em pt-BR conforme o repositório.
- Uma issue = um PR pequeno; `./mvnw verify` verde antes de abrir.
- Labels usadas: `trilha-1`, `trilha-2`, `trilha-3`, `arquitetura`, `archunit`,
  `refactor`, `mongodb`, `testes`, `concorrencia`, `resiliencia`, `mensageria`,
  `ci`, `docs`, `experimento`, `estudo`.
