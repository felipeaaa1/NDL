# NDL-Commerce — instruções para agentes (SDD)

Leia `AGENTS.md` na raiz: arquitetura, pacotes e papel de mentor. Este repositório é de estudo e a
prioridade é **aprender fazendo**.

## Fluxo SDD

```
Ideia → Spec → Plano → Tasks → Implementação → Verificação
```

Artefatos por feature em `specs/{feature}/`: `spec.md`, `plan.md`, `tasks.md`.
A spec é a fonte da verdade; código e testes devem rastrear os critérios de aceite.

## Agentes (`.github/agents/`)

| Agente | Papel |
|--------|-------|
| `NDL_SUPERVISOR` | Indica a próxima etapa e o agente certo |
| `NDL_MARIA_ANALYST` | Elicita e escreve a spec |
| `NDL_WILSON_ARCHITECT` | Plano (Arquitetura Hexagonal) e tasks |
| `NDL_GUANABARA` | Desenvolvedor mentor: ensina; só implementa se solicitado |
| `NDL_CARLA_QA` | Cenários, revisão e verificação |

Trilhas de estudo (migração Hexagonal + ArchUnit, MongoDB, threads): `specs/README.md`, com
`spec.md` e `issues.md` em `specs/{trilha}/`. Arquitetura: Hexagonal (concluída na T1);
`domain`, `application` e `adapters`, protegidos por ArchUnit sem freeze.

## Regras gerais

- Responder em português (pt-BR); código em inglês.
- Não criar, editar ou excluir arquivos sem pedido explícito do estudante.
- Não fazer commit/push sem pedido específico.
- Diagramas em ASCII (máx. 80 colunas).
